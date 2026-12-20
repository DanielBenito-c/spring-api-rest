package es.upm.app.resources.httperrors;

import es.upm.app.services.exceptions.NotFoundException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ErrorMessageTest {
    @Test
    void exposesApiExceptionDetailAndCause() {
        ErrorMessage message = new ErrorMessage(
                new NotFoundException("user missing", new IllegalArgumentException("bad id")));

        assertEquals("NotFoundException", message.getError());
        assertEquals("user missing", message.getMessage());
        assertEquals("IllegalArgumentException: bad id", message.getCause());
    }

    @Test
    void exposesRegularExceptionMessageWithoutCause() {
        ErrorMessage message = new ErrorMessage(new IllegalArgumentException("invalid input"));

        assertEquals("IllegalArgumentException", message.getError());
        assertEquals("invalid input", message.getMessage());
        assertEquals("", message.getCause());
    }
}
