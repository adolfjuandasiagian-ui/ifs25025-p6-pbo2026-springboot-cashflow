package org.delcom.ifs25025springbootcashflow.domain.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

class SortOptionTest {

    private static final LocalDateTime HARI_1 = LocalDateTime.of(2026, 1, 1, 10, 0);
    private static final LocalDateTime HARI_2 = LocalDateTime.of(2026, 1, 2, 10, 0);

    private final Transaction a = transaksi(1, 300, HARI_1);
    private final Transaction b = transaksi(2, 100, HARI_2);
    private final Transaction c = transaksi(3, 200, HARI_2);

    private static Transaction transaksi(int id, long amount, LocalDateTime waktu) {
        return new Transaction(
                id, 1, "Tes", amount, TransactionType.INCOME, null, waktu);
    }

    private List<Integer> urutanId(SortOption option) {
        return List.of(a, b, c).stream()
                .sorted(option.comparator())
                .map(Transaction::getId)
                .toList();
    }

    @Test
    void memilikiEmpatOpsiDenganTerbaruSebagaiDefault() {
        assertEquals(4, SortOption.values().length);
        assertEquals(SortOption.NEWEST_FIRST, SortOption.values()[0]);
    }

    @Test
    void labelSesuai() {
        assertEquals("Terbaru", SortOption.NEWEST_FIRST.label());
        assertEquals("Terlama", SortOption.OLDEST_FIRST.label());
        assertEquals("Jumlah terkecil", SortOption.AMOUNT_ASCENDING.label());
        assertEquals("Jumlah terbesar", SortOption.AMOUNT_DESCENDING.label());
    }

    @Test
    void terbaruDahuluDenganIdSebagaiPenentuJikaWaktuSama() {
        assertEquals(List.of(3, 2, 1), urutanId(SortOption.NEWEST_FIRST));
    }

    @Test
    void terlamaDahulu() {
        assertEquals(List.of(1, 2, 3), urutanId(SortOption.OLDEST_FIRST));
    }

    @Test
    void jumlahTerkecilDahulu() {
        assertEquals(List.of(2, 3, 1), urutanId(SortOption.AMOUNT_ASCENDING));
    }

    @Test
    void jumlahTerbesarDahulu() {
        assertEquals(List.of(1, 3, 2), urutanId(SortOption.AMOUNT_DESCENDING));
    }
}