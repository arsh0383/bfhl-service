package com.bfhl.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Request DTO for the POST /bfhl endpoint.
 * Accepts a list of data items to be processed and classified.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BfhlRequest {

    /**
     * Mixed list of data items (numbers and alphabets as strings).
     * Example: ["1", "2", "A", "z", "M", "5"]
     */
    @NotNull(message = "data must not be null")
    @JsonProperty("data")
    private List<String> data;
}
