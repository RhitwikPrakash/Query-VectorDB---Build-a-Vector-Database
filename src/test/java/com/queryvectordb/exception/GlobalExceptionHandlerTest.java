package com.queryvectordb.exception;

import com.queryvectordb.dto.ApiErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler =
            new GlobalExceptionHandler();

    @Test
    void returnsBadRequestForInvalidInput() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/vectors/search");

        ResponseEntity<ApiErrorResponse> response =
                handler.handleBadRequest(
                        new IllegalArgumentException("Invalid algorithm"),
                        request
                );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getStatus());
        assertEquals("Invalid algorithm", response.getBody().getMessage());
        assertEquals("/api/vectors/search", response.getBody().getPath());
    }

    @Test
    void hidesDetailsOfUnexpectedErrors() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/index/stats");

        ResponseEntity<ApiErrorResponse> response =
                handler.handleUnexpectedError(
                        new RuntimeException("Database password leaked"),
                        request
                );

        assertEquals(
                HttpStatus.INTERNAL_SERVER_ERROR,
                response.getStatusCode()
        );
        assertNotNull(response.getBody());
        assertEquals(
                "An unexpected error occurred",
                response.getBody().getMessage()
        );
    }
}
