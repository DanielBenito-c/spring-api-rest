package es.upm.app.services.exceptions;

import es.upm.app.data.model.exceptions.InvalidAttributeException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class ServiceExceptionsTest {
    @Test
    void apiExceptionsExposeDetailsAndCauses() {
        IllegalStateException cause = new IllegalStateException("database unavailable");
        BadRequestException badRequest = new BadRequestException("invalid request", cause);
        ConflictException conflict = new ConflictException("duplicate value", cause);
        NotFoundException notFound = new NotFoundException("user missing", cause);

        assertEquals("invalid request", badRequest.getDetail());
        assertEquals("IllegalStateException: database unavailable", badRequest.getCauseDetail());
        assertSame(cause, badRequest.getCause());
        assertEquals("Bad Request Exception. invalid request", badRequest.getMessage());
        assertEquals("duplicate value", conflict.getDetail());
        assertEquals("IllegalStateException: database unavailable", conflict.getCauseDetail());
        assertEquals("user missing", notFound.getDetail());
        assertEquals("IllegalStateException: database unavailable", notFound.getCauseDetail());
    }

    @Test
    void clientBusinessExceptionPreservesUserMessage() {
        ClientBusinessException exception = new ClientBusinessException("operation unavailable");

        assertEquals("operation unavailable", exception.getMessage());
    }

    @Test
    void invalidAttributeExceptionIncludesDetail() {
        InvalidAttributeException exception = new InvalidAttributeException("height must be positive");

        assertEquals("Invalid Attribute Exception. The attribute value is out of range.. height must be positive",
                exception.getMessage());
    }
}
