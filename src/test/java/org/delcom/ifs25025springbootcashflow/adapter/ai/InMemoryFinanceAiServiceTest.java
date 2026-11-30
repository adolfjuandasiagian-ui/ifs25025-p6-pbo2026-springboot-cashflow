package org.delcom.ifs25025springbootcashflow.adapter.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.delcom.ifs25025springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25025springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25025springbootcashflow.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

class InMemoryFinanceAiServiceTest {

    private final InMemoryFinanceAiService service = new InMemoryFinanceAiService();

    @Test
    void promptNullDitolak() {
        ValidationException e = assertThrows(ValidationException.class,
                () -> service.generateTransactions(null));
        assertEquals("Prompt tidak boleh kosong", e.getMessage());
    }

    @Test
    void promptKosongDanSpasiDitolak() {
        ValidationException kosong = assertThrows(ValidationException.class,
                () -> service.generateTransactions(""));
        ValidationException spasi = assertThrows(ValidationException.class,
                () -> service.generateTransactions("   "));
        assertEquals("Prompt tidak boleh kosong", kosong.getMessage());
        assertEquals("Prompt tidak boleh kosong", spasi.getMessage());
    }

    @Test
    void promptValidMenghasilkanDuaTransaksiContoh() {
        List<AiGeneratedTransaction> hasil = service.generateTransactions("catat gaji");

        assertEquals(2, hasil.size());
        assertEquals("Contoh pemasukan", hasil.get(0).description());
        assertEquals(100_000L, hasil.get(0).amount());
        assertEquals(TransactionType.INCOME, hasil.get(0).type());
        assertEquals("Contoh pengeluaran", hasil.get(1).description());
        assertEquals(25_000L, hasil.get(1).amount());
        assertEquals(TransactionType.EXPENSE, hasil.get(1).type());
    }
}