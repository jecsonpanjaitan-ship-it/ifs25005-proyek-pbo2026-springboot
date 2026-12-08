package org.delcom.jeckspringbootulos.domain.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class ExceptionTest {

    @Test
    void domainExceptionKeepsCause() {
        RuntimeException cause = new RuntimeException("akar");
        DomainException ex = new DomainException("gagal", cause);
        assertEquals("gagal", ex.getMessage());
        assertSame(cause, ex.getCause());
        assertEquals("pesan", new DomainException("pesan").getMessage());
    }

    @Test
    void entityNotFoundIncludesId() {
        EntityNotFoundException ex = new EntityNotFoundException("Ulos", 7);
        assertEquals("Ulos tidak ditemukan: 7", ex.getMessage());
    }

    @Test
    void validationExceptionKeepsCause() {
        IllegalArgumentException cause = new IllegalArgumentException("x");
        ValidationException ex = new ValidationException("tidak valid", cause);
        assertEquals("tidak valid", ex.getMessage());
        assertSame(cause, ex.getCause());
        assertEquals("wajib", new ValidationException("wajib").getMessage());
    }
}
