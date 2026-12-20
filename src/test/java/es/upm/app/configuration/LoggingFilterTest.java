package es.upm.app.configuration;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoggingFilterTest {
    private final LoggingFilter filter = new LoggingFilter();

    @Test
    void continuesFilterChainAndCopiesResponseBody() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/test");
        request.setCharacterEncoding(StandardCharsets.UTF_8.name());
        request.setContent("request body".getBytes(StandardCharsets.UTF_8));
        MockHttpServletResponse response = new MockHttpServletResponse();

        this.filter.doFilter(request, response, (wrappedRequest, wrappedResponse) -> {
            assertTrue(((HttpServletRequest) wrappedRequest).getRequestURI().endsWith("/test"));
            HttpServletResponse httpResponse = (HttpServletResponse) wrappedResponse;
            httpResponse.setContentType("text/plain");
            httpResponse.getWriter().write("response body");
        });

        assertEquals("response body", response.getContentAsString());
    }

    @Test
    void propagatesFilterChainFailure() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/test");
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertThrows(ServletException.class, () -> this.filter.doFilter(request, response,
                (wrappedRequest, wrappedResponse) -> {
                    throw new ServletException("filter chain failed");
                }));
    }
}
