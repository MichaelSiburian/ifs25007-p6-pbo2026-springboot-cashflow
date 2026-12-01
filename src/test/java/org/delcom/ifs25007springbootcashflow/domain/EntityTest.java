package org.delcom.ifs25007springbootcashflow.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.delcom.ifs25007springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25007springbootcashflow.domain.entity.Role;
import org.delcom.ifs25007springbootcashflow.domain.entity.SortOption;
import org.delcom.ifs25007springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25007springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25007springbootcashflow.domain.entity.TransactionTypeFilter;
import org.delcom.ifs25007springbootcashflow.domain.entity.User;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class EntityTest {

    private static final LocalDateTime T0 = LocalDateTime.of(2026, 1, 1, 10, 0);

    private static Transaction tx(int id, String desc, long amount, TransactionType type, int plusMinutes) {
        return new Transaction(id, 7, desc, amount, type, null, T0.plusMinutes(plusMinutes));
    }

    private static List<Integer> ids(SortOption option, Transaction... items) {
        return Arrays.stream(items).sorted(option.comparator()).map(Transaction::id).toList();
    }

    @Test
    void transactionAccessorsAndCopies() {
        Transaction t = new Transaction(0, 7, "Gaji", 100, TransactionType.INCOME, null, T0);
        assertEquals(0, t.id());
        assertEquals(7, t.userId());
        assertEquals("Gaji", t.description());
        assertEquals(100L, t.amount());
        assertEquals(TransactionType.INCOME, t.type());
        assertNull(t.proofPath());
        assertEquals(T0, t.createdAt());
        assertEquals(5, t.withId(5).id());
        assertEquals("a.png", t.withProofPath("a.png").proofPath());
        assertEquals(100L, t.signedAmount());
        assertEquals(-100L, tx(1, "x", 100, TransactionType.EXPENSE, 0).signedAmount());
    }

    @Test
    void userAccessorsAndCopies() {
        User u = new User(0, "budi", "hash", "Budi", Role.USER, null);
        assertEquals(0, u.id());
        assertEquals("budi", u.username());
        assertEquals("hash", u.passwordHash());
        assertEquals("Budi", u.fullName());
        assertEquals(Role.USER, u.role());
        assertNull(u.photoPath());
        assertEquals(3, u.withId(3).id());
        User p = u.withProfile("Budi S", "h2");
        assertEquals("Budi S", p.fullName());
        assertEquals("h2", p.passwordHash());
        assertEquals("p.png", u.withPhoto("p.png").photoPath());
        assertFalse(u.isAdmin());
        assertTrue(new User(1, "a", "h", "A", Role.ADMIN, null).isAdmin());
        assertEquals(2, Role.values().length);
    }

    @Test
    void aiRecordAndTypeLabels() {
        AiGeneratedTransaction ai = new AiGeneratedTransaction("Kopi", 15_000, TransactionType.EXPENSE);
        assertEquals("Kopi", ai.description());
        assertEquals(15_000L, ai.amount());
        assertEquals(TransactionType.EXPENSE, ai.type());
        assertEquals("Pemasukan", TransactionType.INCOME.label());
        assertEquals("Pengeluaran", TransactionType.EXPENSE.label());
    }

    @Test
    void sortOptionsOrderTransactions() {
        Transaction a = tx(1, "beta", 300, TransactionType.EXPENSE, 0);
        Transaction b = tx(2, "Alpha", 100, TransactionType.INCOME, 10);
        Transaction c = tx(3, "gamma", 300, TransactionType.INCOME, 10);
        assertEquals(List.of(3, 2, 1), ids(SortOption.NEWEST_FIRST, a, b, c));
        assertEquals(List.of(1, 2, 3), ids(SortOption.OLDEST_FIRST, a, b, c));
        assertEquals(List.of(1, 3, 2), ids(SortOption.AMOUNT_HIGH, a, b, c));
        assertEquals(List.of(2, 1, 3), ids(SortOption.AMOUNT_LOW, a, b, c));
        assertEquals(List.of(2, 1, 3), ids(SortOption.DESCRIPTION_AZ, a, b, c));
        assertEquals(List.of(2, 3, 1), ids(SortOption.TYPE, a, b, c));
        assertEquals("Terbaru di atas", SortOption.NEWEST_FIRST.label());
        assertEquals(6, SortOption.values().length);
    }

    @Test
    void typeFilterMatches() {
        Transaction in = tx(1, "a", 1, TransactionType.INCOME, 0);
        Transaction out = tx(2, "b", 1, TransactionType.EXPENSE, 0);
        assertTrue(TransactionTypeFilter.ALL.matches(in));
        assertTrue(TransactionTypeFilter.ALL.matches(out));
        assertTrue(TransactionTypeFilter.INCOME.matches(in));
        assertFalse(TransactionTypeFilter.INCOME.matches(out));
        assertTrue(TransactionTypeFilter.EXPENSE.matches(out));
        assertFalse(TransactionTypeFilter.EXPENSE.matches(in));
        assertEquals("Semua tipe", TransactionTypeFilter.ALL.label());
    }
}
