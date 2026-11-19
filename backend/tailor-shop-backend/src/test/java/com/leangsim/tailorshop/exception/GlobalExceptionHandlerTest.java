package com.leangsim.tailorshop.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void resourceNotFound_shouldReturnNotFound() {
        ResponseEntity<com.leangsim.tailorshop.dto.common.ApiResponse<Object>> response =
                handler.handleResourceNotFound(new ResourceNotFoundException("Not found"));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertEquals("Not found", response.getBody().getMessage());
    }

    @Test
    void badRequest_shouldReturnBadRequest() {
        ResponseEntity<com.leangsim.tailorshop.dto.common.ApiResponse<Object>> response =
                handler.handleBadRequest(new BadRequestException("Bad request"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}
