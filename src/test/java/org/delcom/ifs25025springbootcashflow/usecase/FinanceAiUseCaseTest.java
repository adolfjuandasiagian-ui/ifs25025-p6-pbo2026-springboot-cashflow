package org.delcom.ifs25025springbootcashflow.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.delcom.ifs25025springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25025springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25025springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25025springbootcashflow.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

class FinanceAiUseCaseTest {

    private static final AiGeneratedTransaction CONTOH =
            new AiGeneratedTransaction("Gaji bulanan", 5000L, TransactionType.INCOME);

    @Test
    void promptNullDitolak() {
        FinanceAiUseCase useCase = new FinanceAiUseCase(prompt -> List.of(CONTOH));

        ValidationException error = assertThrows(
                ValidationException.class, () -> useCase.generateTransactions(null));

        assertEquals("Prompt tidak boleh kosong", error.getMessage());
    }

    @Test
    void promptKosongDitolak() {
        FinanceAiUseCase useCase = new FinanceAiUseCase(prompt -> List.of(CONTOH));

        assertThrows(ValidationException.class, () -> useCase.generateTransactions("   "));
    }

    @Test
    void layananMengembalikanNullDitolak() {
        FinanceAiUseCase useCase = new FinanceAiUseCase(prompt -> null);

        DomainException error = assertThrows(
                DomainException.class, () -> useCase.generateTransactions("beli kopi"));

        assertEquals("AI tidak menghasilkan transaksi", error.getMessage());
    }

    @Test
    void layananMengembalikanDaftarKosongDitolak() {
        FinanceAiUseCase useCase = new FinanceAiUseCase(prompt -> List.of());

        assertThrows(DomainException.class, () -> useCase.generateTransactions("beli kopi"));
    }

    @Test
    void promptDipangkasSebelumDikirimKeLayanan() {
        List<String> diterima = new ArrayList<>();
        FinanceAiUseCase useCase = new FinanceAiUseCase(prompt -> {
            diterima.add(prompt);
            return List.of(CONTOH);
        });

        List<AiGeneratedTransaction> hasil = useCase.generateTransactions("  beli kopi  ");

        assertEquals(List.of("beli kopi"), diterima);
        assertEquals(1, hasil.size());
        assertEquals("Gaji bulanan", hasil.get(0).description());
    }

    @Test
    void hasilAdalahSalinanYangTidakBisaDiubah() {
        List<AiGeneratedTransaction> asli = new ArrayList<>(List.of(CONTOH));
        FinanceAiUseCase useCase = new FinanceAiUseCase(prompt -> asli);

        List<AiGeneratedTransaction> hasil = useCase.generateTransactions("gaji");

        assertThrows(UnsupportedOperationException.class, () -> hasil.add(CONTOH));
        asli.clear();
        assertEquals(1, hasil.size());
    }
}