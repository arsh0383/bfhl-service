package com.bfhl.service;

import com.bfhl.dto.BfhlRequest;
import com.bfhl.dto.BfhlResponse;

/**
 * Service interface defining the business logic contract for BFHL operations.
 */
public interface BfhlService {

    /**
     * Processes the incoming data list and classifies each item:
     * <ul>
     *   <li>Numbers → split into {@code odd_numbers} and {@code even_numbers}</li>
     *   <li>Single alphabetic characters → {@code alphabets} (uppercased) and {@code concat_string}</li>
     *   <li>Everything else → {@code special_characters}</li>
     * </ul>
     * Also computes the arithmetic {@code sum} of all numbers.
     *
     * @param request the incoming request containing a mixed list of data items
     * @return a fully populated {@link BfhlResponse}
     */
    BfhlResponse processData(BfhlRequest request);

    /**
     * Returns the operation code used by the health-check endpoint.
     *
     * @return integer operation code
     */
    int getOperationCode();
}
