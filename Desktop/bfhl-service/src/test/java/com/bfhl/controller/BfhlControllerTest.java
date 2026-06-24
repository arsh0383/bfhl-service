package com.bfhl.controller;

import com.bfhl.dto.BfhlRequest;
import com.bfhl.dto.BfhlResponse;
import com.bfhl.service.BfhlService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Web-layer slice test for {@link BfhlController}.
 */
@WebMvcTest(BfhlController.class)
class BfhlControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BfhlService bfhlService;

    // ---------------------------------------------------------------
    //  POST /bfhl – happy path (spec example)
    // ---------------------------------------------------------------

    @Test
    @DisplayName("POST /bfhl – should return 200 with all new response fields")
    void postBfhl_shouldReturn200WithResponse() throws Exception {
        BfhlRequest request = BfhlRequest.builder()
                .data(List.of("a", "1", "334", "4", "R", "$"))
                .build();

        BfhlResponse response = BfhlResponse.builder()
                .isSuccess(true)
                .userId("arsh_beri_ddmmyyyy")
                .email("YOUR_EMAIL")
                .rollNumber("YOUR_ROLL")
                .oddNumbers(List.of("1"))
                .evenNumbers(List.of("334", "4"))
                .alphabets(List.of("A", "R"))
                .specialCharacters(List.of("$"))
                .sum("339")
                .concatString("Ra")
                .build();

        Mockito.when(bfhlService.processData(any(BfhlRequest.class))).thenReturn(response);

        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.is_success").value(true))
                .andExpect(jsonPath("$.odd_numbers[0]").value("1"))
                .andExpect(jsonPath("$.even_numbers[0]").value("334"))
                .andExpect(jsonPath("$.even_numbers[1]").value("4"))
                .andExpect(jsonPath("$.alphabets[0]").value("A"))
                .andExpect(jsonPath("$.alphabets[1]").value("R"))
                .andExpect(jsonPath("$.special_characters[0]").value("$"))
                .andExpect(jsonPath("$.sum").value("339"))
                .andExpect(jsonPath("$.concat_string").value("Ra"));
    }

    // ---------------------------------------------------------------
    //  POST /bfhl – validation errors
    // ---------------------------------------------------------------

    @Test
    @DisplayName("POST /bfhl – should return 400 when data is null")
    void postBfhl_shouldReturn400WhenDataIsNull() throws Exception {
        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"data\": null}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /bfhl – should return 400 when body is missing")
    void postBfhl_shouldReturn400WhenBodyIsMissing() throws Exception {
        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    // ---------------------------------------------------------------
    //  GET /health
    // ---------------------------------------------------------------

    @Test
    @DisplayName("GET /health – should return 200 with status UP and operation_code")
    void getHealth_shouldReturn200() throws Exception {
        Mockito.when(bfhlService.getOperationCode()).thenReturn(1);

        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.operation_code").value(1));
    }
}
