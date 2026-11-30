package org.delcom.ifs25025springbootcashflow.domain.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.delcom.ifs25025springbootcashflow.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class AiGeneratedTransactionTest {

    @Test
    void membuatTransaksiValidDanMemangkasKeterangan() {
        AiGeneratedTransaction result = new AiGeneratedTransaction(
                "  Makan siang  ", 25000, TransactionType.EXPENSE);

        assertEquals("Makan siang", result.description());
        assertEquals(25000, result.amount());
        assertEquals(TransactionType.EXPENSE, result.type());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void menolakKeteranganKosong(String description) {
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> new AiGeneratedTransaction(
                        description, 1000, TransactionType.INCOME));

        assertEquals("Keterangan transaksi tidak boleh kosong",
                exception.getMessage());
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -1, -5000})
    void menolakJumlahNolAtauNegatif(long amount) {
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> new AiGeneratedTransaction(
                        "Gaji", amount, TransactionType.INCOME));

        assertEquals("Jumlah transaksi harus lebih dari nol",
                exception.getMessage());
    }

    @Test
    void menolakTipeNull() {
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> new AiGeneratedTransaction("Gaji", 1000, null));

        assertEquals("Tipe transaksi harus dipilih", exception.getMessage());
    }
}