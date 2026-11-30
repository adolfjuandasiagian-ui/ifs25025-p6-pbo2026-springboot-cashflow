package org.delcom.ifs25025springbootcashflow.domain.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class TransactionTypeFilterTest {

    private final Transaction pemasukan = transaksi(TransactionType.INCOME);
    private final Transaction pengeluaran = transaksi(TransactionType.EXPENSE);

    private static Transaction transaksi(TransactionType type) {
        return new Transaction(
                1, 1, "Tes", 1000, type, null, LocalDateTime.of(2026, 1, 1, 10, 0));
    }

    @Test
    void allCocokDenganSemuaTipe() {
        assertTrue(TransactionTypeFilter.ALL.matches(pemasukan));
        assertTrue(TransactionTypeFilter.ALL.matches(pengeluaran));
    }

    @Test
    void incomeHanyaCocokDenganPemasukan() {
        assertTrue(TransactionTypeFilter.INCOME.matches(pemasukan));
        assertFalse(TransactionTypeFilter.INCOME.matches(pengeluaran));
    }

    @Test
    void expenseHanyaCocokDenganPengeluaran() {
        assertTrue(TransactionTypeFilter.EXPENSE.matches(pengeluaran));
        assertFalse(TransactionTypeFilter.EXPENSE.matches(pemasukan));
    }

    @Test
    void memilikiTigaNilai() {
        assertEquals(3, TransactionTypeFilter.values().length);
        assertEquals(TransactionTypeFilter.ALL, TransactionTypeFilter.valueOf("ALL"));
    }
}