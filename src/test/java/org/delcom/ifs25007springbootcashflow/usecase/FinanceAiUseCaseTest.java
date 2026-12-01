package org.delcom.ifs25007springbootcashflow.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.delcom.ifs25007springbootcashflow.adapter.ai.InMemoryFinanceAiService;
import org.delcom.ifs25007springbootcashflow.adapter.repository.TransactionRepository;
import org.delcom.ifs25007springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25007springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25007springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25007springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25007springbootcashflow.domain.exception.ValidationException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FinanceAiUseCaseTest {

    private InMemoryFinanceAiService ai;
    private FinanceUseCase finance;
    private FinanceAiUseCase useCase;

    @BeforeEach
    void setUp() {
        ai = new InMemoryFinanceAiService();
        finance = new FinanceUseCase(new TransactionRepository());
        useCase = new FinanceAiUseCase(ai, finance);
    }

    @Test
    void generateRejectsBlankPrompt() {
        assertThrows(ValidationException.class, () -> useCase.generateTransactions(null));
        assertThrows(ValidationException.class, () -> useCase.generateTransactions("   "));
    }

    @Test
    void generateTrimsPromptAndReturnsItems() throws DomainException {
        List<AiGeneratedTransaction> items = useCase.generateTransactions("  gaji 5 juta  ");
        assertEquals("gaji 5 juta", ai.lastPrompt());
        assertEquals(2, items.size());
    }

    @Test
    void generatePropagatesAiFailure() {
        ai.failWith(new DomainException("AI mati"));
        assertEquals("AI mati", assertThrows(DomainException.class, () -> useCase.generateTransactions("x")).getMessage());
    }

    @Test
    void saveGeneratedPersistsAllItems() throws DomainException {
        List<Transaction> saved = useCase.saveGeneratedTransactions(1, useCase.generateTransactions("x"));
        assertEquals(2, saved.size());
        assertEquals(4_975_000L, finance.getBalance(1));
    }

    @Test
    void saveGeneratedRejectsEmptyOrInvalid() {
        assertThrows(ValidationException.class, () -> useCase.saveGeneratedTransactions(1, null));
        assertThrows(ValidationException.class, () -> useCase.saveGeneratedTransactions(1, List.of()));
        List<AiGeneratedTransaction> bad = List.of(new AiGeneratedTransaction("x", 0, TransactionType.INCOME));
        assertThrows(ValidationException.class, () -> useCase.saveGeneratedTransactions(1, bad));
    }
}
