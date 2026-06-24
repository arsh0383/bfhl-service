package com.bfhl.service.impl;

import com.bfhl.dto.BfhlRequest;
import com.bfhl.dto.BfhlResponse;
import com.bfhl.exception.BfhlException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link BfhlServiceImpl}.
 *
 * All three spec examples are verified as primary regression tests.
 */
class BfhlServiceImplTest {

    private BfhlServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new BfhlServiceImpl();
    }

    // ---------------------------------------------------------------
    //  SPEC EXAMPLE A  ["a","1","334","4","R","$"]
    // ---------------------------------------------------------------

    @Test
    @DisplayName("Spec Example A: mixed data with number, alpha, special")
    void specExampleA() {
        BfhlRequest request = BfhlRequest.builder()
                .data(List.of("a", "1", "334", "4", "R", "$"))
                .build();

        BfhlResponse r = service.processData(request);

        assertThat(r.isSuccess()).isTrue();
        assertThat(r.getOddNumbers()).containsExactly("1");
        assertThat(r.getEvenNumbers()).containsExactly("334", "4");
        assertThat(r.getAlphabets()).containsExactly("A", "R");
        assertThat(r.getSpecialCharacters()).containsExactly("$");
        assertThat(r.getSum()).isEqualTo("339");
        // [a,R] → concat "aR" → reverse "Ra" → alt-caps R(U)a(l) → "Ra"
        assertThat(r.getConcatString()).isEqualTo("Ra");
    }

    // ---------------------------------------------------------------
    //  SPEC EXAMPLE B  ["2","a","y","4","&","-","*","5","92","b"]
    // ---------------------------------------------------------------

    @Test
    @DisplayName("Spec Example B: multiple specials and alphabets")
    void specExampleB() {
        BfhlRequest request = BfhlRequest.builder()
                .data(List.of("2", "a", "y", "4", "&", "-", "*", "5", "92", "b"))
                .build();

        BfhlResponse r = service.processData(request);

        assertThat(r.isSuccess()).isTrue();
        assertThat(r.getOddNumbers()).containsExactly("5");
        assertThat(r.getEvenNumbers()).containsExactly("2", "4", "92");
        assertThat(r.getAlphabets()).containsExactly("A", "Y", "B");
        assertThat(r.getSpecialCharacters()).containsExactly("&", "-", "*");
        assertThat(r.getSum()).isEqualTo("103");
        // [a,y,b] → concat "ayb" → reverse "bya" → alt-caps B(U)y(l)A(U) → "ByA"
        assertThat(r.getConcatString()).isEqualTo("ByA");
    }

    // ---------------------------------------------------------------
    //  SPEC EXAMPLE C  ["A","ABCD","DOE"]  ← multi-char alpha strings
    // ---------------------------------------------------------------

    @Test
    @DisplayName("Spec Example C: multi-character alphabetic strings")
    void specExampleC() {
        BfhlRequest request = BfhlRequest.builder()
                .data(List.of("A", "ABCD", "DOE"))
                .build();

        BfhlResponse r = service.processData(request);

        assertThat(r.isSuccess()).isTrue();
        assertThat(r.getOddNumbers()).isEmpty();
        assertThat(r.getEvenNumbers()).isEmpty();
        // Multi-char all-alpha strings go to alphabets (uppercased)
        assertThat(r.getAlphabets()).containsExactly("A", "ABCD", "DOE");
        assertThat(r.getSpecialCharacters()).isEmpty();
        assertThat(r.getSum()).isEqualTo("0");
        // chars: A + A,B,C,D + D,O,E = A,A,B,C,D,D,O,E
        // concat "AABCDDOE" → reverse "EODDCBAA"
        // alt-caps: E(U)o(l)D(U)d(l)C(U)b(l)A(U)a(l) → "EoDdCbAa"
        assertThat(r.getConcatString()).isEqualTo("EoDdCbAa");
    }

    // ---------------------------------------------------------------
    //  Odd / Even classification
    // ---------------------------------------------------------------

    @Test
    @DisplayName("Should classify odd and even numbers correctly")
    void processData_oddEvenSeparation() {
        BfhlRequest request = BfhlRequest.builder()
                .data(List.of("1", "2", "3", "4", "5"))
                .build();

        BfhlResponse r = service.processData(request);

        assertThat(r.getOddNumbers()).containsExactly("1", "3", "5");
        assertThat(r.getEvenNumbers()).containsExactly("2", "4");
    }

    // ---------------------------------------------------------------
    //  Alphabets uppercased
    // ---------------------------------------------------------------

    @Test
    @DisplayName("Alphabets list must be UPPERCASE regardless of input case")
    void processData_alphabetsMustBeUppercase() {
        BfhlRequest request = BfhlRequest.builder()
                .data(List.of("a", "z", "M"))
                .build();

        assertThat(service.processData(request).getAlphabets()).containsExactly("A", "Z", "M");
    }

    // ---------------------------------------------------------------
    //  Special characters
    // ---------------------------------------------------------------

    @Test
    @DisplayName("Non-alphanumeric items are special characters")
    void processData_specialCharacters() {
        BfhlRequest request = BfhlRequest.builder()
                .data(List.of("$", "@", "#", "1", "a"))
                .build();

        assertThat(service.processData(request).getSpecialCharacters()).containsExactly("$", "@", "#");
    }

    // ---------------------------------------------------------------
    //  Sum
    // ---------------------------------------------------------------

    @Test
    @DisplayName("Sum is the arithmetic total of all numbers as a String")
    void processData_sum() {
        BfhlRequest request = BfhlRequest.builder()
                .data(List.of("1", "334", "4"))
                .build();

        assertThat(service.processData(request).getSum()).isEqualTo("339");
    }

    @Test
    @DisplayName("Sum should be '0' when no numbers present")
    void processData_sumZeroWhenNoNumbers() {
        assertThat(service.processData(
                BfhlRequest.builder().data(List.of("a", "$")).build()
        ).getSum()).isEqualTo("0");
    }

    // ---------------------------------------------------------------
    //  concat_string alternating-caps
    // ---------------------------------------------------------------

    @Test
    @DisplayName("concat_string: single char [z] → 'Z' (index 0 = uppercase)")
    void concatString_singleChar() {
        assertThat(service.processData(
                BfhlRequest.builder().data(List.of("z")).build()
        ).getConcatString()).isEqualTo("Z");
    }

    @Test
    @DisplayName("concat_string: empty when no alphabets")
    void concatString_emptyWhenNoAlphabets() {
        assertThat(service.processData(
                BfhlRequest.builder().data(List.of("1", "$")).build()
        ).getConcatString()).isEmpty();
    }

    // ---------------------------------------------------------------
    //  Empty data list
    // ---------------------------------------------------------------

    @Test
    @DisplayName("Should handle empty data list gracefully")
    void processData_emptyList() {
        BfhlResponse r = service.processData(
                BfhlRequest.builder().data(new ArrayList<>()).build());

        assertThat(r.isSuccess()).isTrue();
        assertThat(r.getOddNumbers()).isEmpty();
        assertThat(r.getEvenNumbers()).isEmpty();
        assertThat(r.getAlphabets()).isEmpty();
        assertThat(r.getSpecialCharacters()).isEmpty();
        assertThat(r.getSum()).isEqualTo("0");
        assertThat(r.getConcatString()).isEmpty();
    }

    // ---------------------------------------------------------------
    //  Exception handling
    // ---------------------------------------------------------------

    @Test
    @DisplayName("Should throw BfhlException when data field is null")
    void processData_throwsWhenDataIsNull() {
        assertThatThrownBy(() -> service.processData(
                BfhlRequest.builder().data(null).build()))
                .isInstanceOf(BfhlException.class)
                .hasMessageContaining("null");
    }

    @Test
    @DisplayName("Should throw BfhlException when request is null")
    void processData_throwsWhenRequestIsNull() {
        assertThatThrownBy(() -> service.processData(null))
                .isInstanceOf(BfhlException.class)
                .hasMessageContaining("null");
    }

    // ---------------------------------------------------------------
    //  getOperationCode
    // ---------------------------------------------------------------

    @Test
    @DisplayName("getOperationCode should return 1")
    void getOperationCode_returnsOne() {
        assertThat(service.getOperationCode()).isEqualTo(1);
    }
}
