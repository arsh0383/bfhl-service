package com.bfhl.service.impl;

import com.bfhl.dto.BfhlRequest;
import com.bfhl.dto.BfhlResponse;
import com.bfhl.exception.BfhlException;
import com.bfhl.service.BfhlService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Default implementation of {@link BfhlService}.
 *
 * <h3>Processing rules</h3>
 * <ol>
 * <li>A string matching {@code -?\d+} → number (odd or even).</li>
 * <li>A single-character alphabetic string → alphabet (stored UPPERCASE).</li>
 * <li>Everything else → special character.</li>
 * <li>{@code sum} = arithmetic sum of all numbers, returned as a String.</li>
 * <li>{@code concat_string}:
 * <ol>
 * <li>Collect all alphabetic characters in input order.</li>
 * <li>Concatenate them.</li>
 * <li>Reverse the concatenated string.</li>
 * <li>Apply alternating caps starting from index 0 (UPPER):
 * index 0 → uppercase, index 1 → lowercase, index 2 → uppercase, …</li>
 * </ol>
 * Example: input alphabets A,B,C,D,D,O,E
 * → concat "ABCDDOE" → reverse "EODDCBA"
 * → alternating caps → "EoDdCbA"
 * </li>
 * </ol>
 */
@Slf4j
@Service
public class BfhlServiceImpl implements BfhlService {

    // ---------------------------------------------------------------
    // User identity – update these to your actual details
    // ---------------------------------------------------------------
    private static final String USER_ID      = "arsh_beri_19092004";
    private static final String EMAIL        = "arsh0383.be23@chitkara.edu.in";
    private static final String ROLL_NUMBER  = "2310990383";
    private static final int OPERATION_CODE = 1;

    /** {@inheritDoc} */
    @Override
    public BfhlResponse processData(BfhlRequest request) {

        // ── Guard ──────────────────────────────────────────────────
        if (request == null) {
            throw new BfhlException("Request must not be null", HttpStatus.BAD_REQUEST);
        }
        if (request.getData() == null) {
            throw new BfhlException("'data' field must not be null", HttpStatus.BAD_REQUEST);
        }

        log.info("Processing {} item(s): {}", request.getData().size(), request.getData());

        List<String> oddNumbers = new ArrayList<>();
        List<String> evenNumbers = new ArrayList<>();
        List<String> alphabetsUpper = new ArrayList<>();
        List<String> specialChars = new ArrayList<>();
        List<Character> alphaChars = new ArrayList<>(); // original-case chars for concat
        long numericSum = 0;

        for (String item : request.getData()) {
            if (item == null || item.isBlank()) {
                log.warn("Skipping blank/null item in data list");
                continue;
            }

            try {
                if (isNumber(item)) {
                    long val = Long.parseLong(item);
                    numericSum += val;
                    if (Math.abs(val) % 2 == 0) {
                        evenNumbers.add(item);
                    } else {
                        oddNumbers.add(item);
                    }
                } else if (isAlphabeticString(item)) {
                    alphabetsUpper.add(item.toUpperCase());
                    // Expand every char of this string into the concat buffer
                    for (char c : item.toCharArray()) {
                        alphaChars.add(c);
                    }
                } else {
                    specialChars.add(item);
                }
            } catch (NumberFormatException e) {
                // Numeric regex matched but parse failed (e.g. overflow) → treat as special
                log.warn("NumberFormatException for item '{}': {}", item, e.getMessage());
                specialChars.add(item);
            }
        }

        String concatString = buildConcatString(alphaChars);

        log.info("odd={}, even={}, alpha={}, special={}, sum={}, concat={}",
                oddNumbers, evenNumbers, alphabetsUpper, specialChars, numericSum, concatString);

        return BfhlResponse.builder()
                .isSuccess(true)
                .userId(USER_ID)
                .email(EMAIL)
                .rollNumber(ROLL_NUMBER)
                .oddNumbers(oddNumbers)
                .evenNumbers(evenNumbers)
                .alphabets(alphabetsUpper)
                .specialCharacters(specialChars)
                .sum(String.valueOf(numericSum))
                .concatString(concatString)
                .build();
    }

    /** {@inheritDoc} */
    @Override
    public int getOperationCode() {
        return OPERATION_CODE;
    }

    // ---------------------------------------------------------------
    // Private helpers
    // ---------------------------------------------------------------

    /**
     * Builds the {@code concat_string} from the collected alphabetic characters:
     * <ol>
     * <li>Concatenate all alpha chars (original case).</li>
     * <li>Reverse the string.</li>
     * <li>Apply alternating caps: index 0 = UPPER, index 1 = lower, index 2 =
     * UPPER, …</li>
     * </ol>
     *
     * <pre>
     * Example:
     *   input chars : [A, B, C, D, D, O, E]
     *   concatenated: "ABCDDOE"
     *   reversed    : "EODDCBA"
     *   alternating : E(0=U) o(1=l) D(2=U) d(3=l) C(4=U) b(5=l) A(6=U)  → "EoDdCbA"
     * </pre>
     */
    private String buildConcatString(List<Character> alphaChars) {
        if (alphaChars.isEmpty()) {
            return "";
        }

        // Step 1 – concatenate
        StringBuilder sb = new StringBuilder(alphaChars.size());
        for (char c : alphaChars) {
            sb.append(c);
        }

        // Step 2 – reverse
        sb.reverse();

        // Step 3 – alternating caps (index 0 → UPPER, index 1 → lower, …)
        StringBuilder result = new StringBuilder(sb.length());
        for (int i = 0; i < sb.length(); i++) {
            char c = sb.charAt(i);
            result.append(i % 2 == 0 ? Character.toUpperCase(c) : Character.toLowerCase(c));
        }

        return result.toString();
    }

    /** Returns {@code true} when the entire string is a valid integer. */
    private boolean isNumber(String value) {
        return value.matches("-?\\d+");
    }

    /**
     * Returns {@code true} when the string is non-empty and every character is alphabetic.
     * Accepts both single-char ("a") and multi-char ("ABCD", "DOE") all-letter strings.
     */
    private boolean isAlphabeticString(String value) {
        if (value.isEmpty()) return false;
        for (char c : value.toCharArray()) {
            if (!Character.isLetter(c)) return false;
        }
        return true;
    }
}
