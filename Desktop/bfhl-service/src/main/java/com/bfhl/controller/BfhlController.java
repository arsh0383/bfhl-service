package com.bfhl.controller;

import com.bfhl.dto.BfhlRequest;
import com.bfhl.dto.BfhlResponse;
import com.bfhl.service.BfhlService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller exposing the BFHL endpoints.
 *
 * <ul>
 *   <li>{@code POST /bfhl} – processes a mixed data list</li>
 *   <li>{@code GET  /health} – health-check endpoint</li>
 * </ul>
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class BfhlController {

    private final BfhlService bfhlService;

    // ---------------------------------------------------------------
    //  POST /bfhl
    // ---------------------------------------------------------------

    /**
     * Accepts a JSON body with a {@code data} array, separates numbers
     * from alphabets, and returns the processed result along with user
     * metadata.
     *
     * @param request validated request body
     * @return {@code 200 OK} with a {@link BfhlResponse} payload
     */
    @PostMapping("/bfhl")
    public ResponseEntity<BfhlResponse> handlePost(@Valid @RequestBody BfhlRequest request) {
        log.info("POST /bfhl called with {} item(s)", request.getData().size());
        BfhlResponse response = bfhlService.processData(request);
        return ResponseEntity.ok(response);
    }

    // ---------------------------------------------------------------
    //  GET /health
    // ---------------------------------------------------------------

    /**
     * Simple health-check endpoint.
     * Returns the {@code operation_code} and a status message.
     *
     * @return {@code 200 OK} with the operation code
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        log.info("GET /health called");
        Map<String, Object> body = Map.of(
                "status",         "UP",
                "operation_code", bfhlService.getOperationCode()
        );
        return ResponseEntity.status(HttpStatus.OK).body(body);
    }
}
