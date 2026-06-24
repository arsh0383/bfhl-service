package com.bfhl.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response DTO for the POST /bfhl endpoint.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BfhlResponse {

    @JsonProperty("is_success")
    private boolean isSuccess;

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("email")
    private String email;

    @JsonProperty("roll_number")
    private String rollNumber;

    /** Odd numbers extracted from the input (as strings). */
    @JsonProperty("odd_numbers")
    private List<String> oddNumbers;

    /** Even numbers extracted from the input (as strings). */
    @JsonProperty("even_numbers")
    private List<String> evenNumbers;

    /** Alphabets extracted from the input, converted to UPPERCASE. */
    @JsonProperty("alphabets")
    private List<String> alphabets;

    /** Non-alphanumeric characters extracted from the input. */
    @JsonProperty("special_characters")
    private List<String> specialCharacters;

    /** Sum of all numeric values in the input, returned as a string. */
    @JsonProperty("sum")
    private String sum;

    /**
     * Alphabets in reverse order of their appearance in input,
     * preserving original case, concatenated into a single string.
     * Example: input ["a","R"] → concat_string = "Ra"
     */
    @JsonProperty("concat_string")
    private String concatString;
}
