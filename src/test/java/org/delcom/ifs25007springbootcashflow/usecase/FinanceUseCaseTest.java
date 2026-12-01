package org.delcom.ifs25007springbootcashflow.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.delcom.ifs25007springbootcashflow.adapter.repository.TransactionRepository;
import org.delcom.ifs25007springbootcashflow.domain.entity.SortOption;
import org.delcom.ifs25007springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25007springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25007springbootcashflow.domain.entity.TransactionTypeFilter;
import org.delcom.ifs25007springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25007springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25007springbootcashflow.domain.exception.ValidationException;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FinanceUseCaseTest {

    private static final LocalDateTime T0 = LocalDateTime.of(2026, 1, 1, 8, 0);

    private TransactionRepository repo;
    private FinanceUseCase finance;

    @BeforeEach
    void setUp() {
        repo = new TransactionRepository();
        finance = new FinanceUseCase(repo);
    }

    private void seed() {
        repo.save(new Transaction(0, 1, "Gaji bulanan", 5_000_000, TransactionType.INCOME, null, T0));
        repo.save(new Transaction(0, 1, "Makan siang", 25_000, TransactionType.EXPENSE, null, T0.plusHours(1)));
        repo.save(new Transaction(0, 1, "Bonus", 500_000, TransactionType.INCOME, null, T0.plusHours(2)));
        repo.save(new Transaction(0, 2, "Milik orang lain", 1, TransactionType.INCOME, null, T0));
    }

    @Test
    void addTransactionFromText() throws DomainException {
        Transaction t = finance.addTransaction(1, "  Gaji ", " 1500000 ", TransactionType.INCOME, "bukti.png");
        assertEquals(1, t.id());
        assertEquals("Gaji", t.description());
        assertEquals(1_500_000L, t.amount());
        assertEquals("bukti.png", t.proofPath());
    }

    @Test
    void addTransactionRejectsNonNumericAmount() {
        assertThrows(ValidationException.class, () -> finance.addTransaction(1, "x", "abc", TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(1, "x", "", TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(1, "x", (String) null, TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(1, "x", "12.5", TransactionType.INCOME, null));
    }

    @Test
    void addTransactionValidatesFields() {
        assertThrows(ValidationException.class, () -> finance.addTransaction(0, "x", 10L, TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(1, null, 10L, TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(1, "   ", 10L, TransactionType.INCOME, null));
        String tooLong = "x".repeat(FinanceUseCase.MAX_DESCRIPTION + 1);
        assertThrows(ValidationException.class, () -> finance.addTransaction(1, tooLong, 10L, TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(1, "x", 0L, TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(1, "x", -5L, TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(1, "x", 10L, null, null));
    }

    @Test
    void addTransactionAcceptsMaxLengthDescription() throws DomainException {
        String max = "x".repeat(FinanceUseCase.MAX_DESCRIPTION);
        assertEquals(max, finance.addTransaction(1, max, 10L, TransactionType.EXPENSE, null).description());
    }

    @Test
    void getTransactionValidatesId() throws DomainException {
        seed();
        assertEquals("Gaji bulanan", finance.getTransaction(1).description());
        assertThrows(ValidationException.class, () -> finance.getTransaction(0));
        assertThrows(EntityNotFoundException.class, () -> finance.getTransaction(99));
    }

    @Test
    void deleteOnlyOwnTransaction() throws DomainException {
        seed();
        assertThrows(ValidationException.class, () -> finance.deleteTransaction(1, 4));
        finance.deleteTransaction(1, 2);
        assertThrows(EntityNotFoundException.class, () -> finance.getTransaction(2));
        assertThrows(EntityNotFoundException.class, () -> finance.deleteTransaction(1, 99));
    }

    @Test
    void updateProofOnlyOwnTransaction() throws DomainException {
        seed();
        assertEquals("b.png", finance.updateProof(1, 1, "b.png").proofPath());
        assertEquals("b.png", finance.getTransaction(1).proofPath());
        assertThrows(ValidationException.class, () -> finance.updateProof(2, 1, "c.png"));
    }

    @Test
    void listDefaultsToNewestFirst() {
        seed();
        List<Transaction> all = finance.listTransactions(1, null, null, null);
        assertEquals(List.of(3, 2, 1), all.stream().map(Transaction::id).toList());
    }

    @Test
    void listSupportsKeywordFilterAndSort() {
        seed();
        assertEquals(1, finance.listTransactions(1, "  MAKAN ", TransactionTypeFilter.ALL, SortOption.NEWEST_FIRST).size());
        assertEquals(2, finance.listTransactions(1, "", TransactionTypeFilter.INCOME, SortOption.NEWEST_FIRST).size());
        assertEquals(1, finance.listTransactions(1, "", TransactionTypeFilter.EXPENSE, null).size());
        assertEquals(1, finance.listTransactions(1, "", TransactionTypeFilter.ALL, SortOption.OLDEST_FIRST).get(0).id());
        assertTrue(finance.listTransactions(1, "tidak ada", null, null).isEmpty());
        assertTrue(finance.listTransactions(99, null, null, null).isEmpty());
    }

    @Test
    void summaryAndBalance() {
        seed();
        FinanceSummary summary = finance.getSummary(1);
        assertEquals(3, summary.count());
        assertEquals(5_500_000L, summary.income());
        assertEquals(25_000L, summary.expense());
        assertEquals(5_475_000L, summary.balance());
        assertEquals(5_475_000L, finance.getBalance(1));
        assertEquals(0L, finance.getBalance(99));
    }

    @Test
    void balanceReactsToAddAndDelete() throws DomainException {
        finance.addTransaction(1, "Masuk", 100L, TransactionType.INCOME, null);
        Transaction out = finance.addTransaction(1, "Keluar", 30L, TransactionType.EXPENSE, null);
        assertEquals(70L, finance.getBalance(1));
        finance.deleteTransaction(1, out.id());
        assertEquals(100L, finance.getBalance(1));
    }
}
