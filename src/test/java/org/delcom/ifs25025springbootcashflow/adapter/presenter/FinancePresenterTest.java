package org.delcom.ifs25025springbootcashflow.adapter.presenter;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import org.delcom.ifs25025springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25025springbootcashflow.domain.entity.TransactionType;
import org.junit.jupiter.api.Test;

class FinancePresenterTest {

    private final FinancePresenter presenter = new FinancePresenter();

    private Transaction buatTransaksi(int id, String deskripsi, long jumlah, TransactionType tipe) {
        return new Transaction(id, 1, deskripsi, jumlah, tipe, "bukti.png", LocalDateTime.now());
    }

    @Test
    void formatMoneyMemakaiPemisahRibuanDanDuaDesimal() {
        assertEquals("Rp 1,000,000.00", presenter.formatMoney(1_000_000L));
    }

    @Test
    void formatMoneyUntukNilaiKecil() {
        assertEquals("Rp 500.00", presenter.formatMoney(500L));
    }

    @Test
    void formatMoneyUntukNol() {
        assertEquals("Rp 0.00", presenter.formatMoney(0L));
    }

    @Test
    void formatMoneyUntukNilaiNegatif() {
        assertEquals("-Rp 500.00", presenter.formatMoney(-500L));
    }

    @Test
    void formatTransactionPemasukan() {
        Transaction transaksi = buatTransaksi(1, "Gaji", 5_000_000L, TransactionType.INCOME);

        assertEquals("[1] Gaji | Rp 5,000,000.00 | [Pemasukan]",
                presenter.formatTransaction(transaksi));
    }

    @Test
    void formatTransactionPengeluaran() {
        Transaction transaksi = buatTransaksi(2, "Makan siang", 25_000L, TransactionType.EXPENSE);

        assertEquals("[2] Makan siang | Rp 25,000.00 | [Pengeluaran]",
                presenter.formatTransaction(transaksi));
    }

    @Test
    void formatBalanceSaldoPositif() {
        assertEquals("Saldo: Rp 1,500,000.00", presenter.formatBalance(1_500_000L));
    }

    @Test
    void formatBalanceSaldoNegatif() {
        assertEquals("Saldo: -Rp 200,000.00", presenter.formatBalance(-200_000L));
    }
}