package org.delcom.ifs25025springbootcashflow.domain.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import org.junit.jupiter.api.Test;

class DomainExceptionTest {

    @Test
    void domainExceptionMenyimpanPesan() {
        DomainException exception = new DomainException("Terjadi kesalahan");

        assertEquals("Terjadi kesalahan", exception.getMessage());
        assertInstanceOf(RuntimeException.class, exception);
    }

    @Test
    void entityNotFoundExceptionAdalahDomainException() {
        EntityNotFoundException exception =
                new EntityNotFoundException("Transaksi tidak ditemukan");

        assertEquals("Transaksi tidak ditemukan", exception.getMessage());
        assertInstanceOf(DomainException.class, exception);
    }

    @Test
    void validationExceptionAdalahDomainException() {
        ValidationException exception =
                new ValidationException("Data tidak valid");

        assertEquals("Data tidak valid", exception.getMessage());
        assertInstanceOf(DomainException.class, exception);
    }
}