package edu.sst.filmfestivalsubmissionportal;

import edu.sst.filmfestivalsubmissionportal.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {
    @Test
    void unexpectedExceptionReturnsGenericResponse() {
        var request = new MockHttpServletRequest("GET", "/api/profiles");
        var response = new GlobalExceptionHandler()
                .catchAll(new IllegalStateException("simulated failure"), request);
        assertEquals(500, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("Internal server error", response.getBody().message());
        assertEquals("/api/profiles", response.getBody().path());
        assertTrue(response.getBody().errors().isEmpty());
    }
}
