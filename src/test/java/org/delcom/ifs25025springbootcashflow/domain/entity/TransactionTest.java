package org.delcom.ifs25025springbootcashflow.domain.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;

import org.delcom.ifs25025springbootcashflow.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class TransactionTest {

    private static final LocalDateTime WAKTU = LocalDateTime.of(2026, 3, 5, 8, 30);

    private static String pesan(Runnable aksi) {
        return assertThrows(ValidationException.class, aksi::run).getMessage();
    }

    @Test
    void membuatTransaksiValidDanMemangkasTeks() {
        Transaction transaction = new Transaction(
                7, 2, "  Gaji bulanan  ", 5_000_000,
                TransactionType.INCOME, "  bukti.png  ", WAKTU);

        assertEquals(7, transaction.getId());
        assertEquals(2, transaction.getUserId());
        assertEquals("Gaji bulanan", transaction.getDescription());
        assertEquals(5_000_000, transaction.getAmount());
        assertEquals(TransactionType.INCOME, transaction.getType());
        assertEquals("bukti.png", transaction.getProofPath());
        assertEquals(WAKTU, transaction.getCreatedAt());
    }

    @Test
    void idNolDiperbolehkanUntukTransaksiBaru() {
        Transaction transaction = new Transaction(
                0, 1, "Baru", 1000, TransactionType.EXPENSE, null, WAKTU);

        assertEquals(0, transaction.getId());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void proofPathKosongMenjadiNull(String proofPath) {
        Transaction transaction = new Transaction(
                1, 1, "Tes", 1000, TransactionType.EXPENSE, proofPath, WAKTU);

        assertNull(transaction.getProofPath());
    }

    @Test
    void menolakIdNegatif() {
        assertEquals("ID transaksi tidak valid", pesan(() -> new Transaction(
                -1, 1, "Tes", 1000, TransactionType.INCOME, null, WAKTU)));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void menolakUserIdNolAtauNegatif(int userId) {
        assertEquals("ID pengguna tidak valid", pesan(() -> new Transaction(
                1, userId, "Tes", 1000, TransactionType.INCOME, null, WAKTU)));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void menolakKeteranganKosong(String description) {
        assertEquals("Keterangan transaksi tidak boleh kosong",
                pesan(() -> new Transaction(
                        1, 1, description, 1000,
                        TransactionType.INCOME, null, WAKTU)));
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -100})
    void menolakJumlahNolAtauNegatif(long amount) {
        assertEquals("Jumlah transaksi harus lebih dari nol",
                pesan(() -> new Transaction(
                        1, 1, "Tes", amount, TransactionType.INCOME, null, WAKTU)));
    }

    @Test
    void menolakTipeNull() {
        assertEquals("Tipe transaksi harus dipilih", pesan(() -> new Transaction(
                1, 1, "Tes", 1000, null, null, WAKTU)));
    }

    @Test
    void menolakWaktuNull() {
        assertEquals("Waktu transaksi tidak boleh kosong",
                pesan(() -> new Transaction(
                        1, 1, "Tes", 1000, TransactionType.INCOME, null, null)));
    }
}