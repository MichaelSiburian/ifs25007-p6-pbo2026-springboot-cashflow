package org.delcom.ifs25007springbootcashflow.adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.delcom.ifs25007springbootcashflow.adapter.repository.TransactionRepository;
import org.delcom.ifs25007springbootcashflow.adapter.repository.UserRepository;
import org.delcom.ifs25007springbootcashflow.domain.entity.Role;
import org.delcom.ifs25007springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25007springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25007springbootcashflow.domain.entity.User;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class InMemoryRepositoryTest {

    private static final LocalDateTime T0 = LocalDateTime.of(2026, 1, 1, 8, 0);

    private static Transaction tx(int id, int userId, int plusMinutes) {
        return new Transaction(id, userId, "t" + id, 10, TransactionType.INCOME, null, T0.plusMinutes(plusMinutes));
    }

    @Test
    void saveAssignsIdsAndUpdatesExisting() {
        TransactionRepository repo = new TransactionRepository();
        Transaction first = repo.save(tx(0, 1, 0));
        Transaction second = repo.save(tx(0, 1, 1));
        assertEquals(1, first.id());
        assertEquals(2, second.id());
        repo.save(first.withProofPath("a.png"));
        assertEquals("a.png", repo.findById(1).orElseThrow().proofPath());
        assertEquals(2, repo.findAll().size());
    }

    @Test
    void findByIdAndDelete() {
        TransactionRepository repo = new TransactionRepository();
        repo.save(tx(0, 1, 0));
        assertTrue(repo.findById(1).isPresent());
        assertTrue(repo.findById(2).isEmpty());
        assertTrue(repo.deleteById(1));
        assertFalse(repo.deleteById(1));
    }

    @Test
    void findByDefaultFiltersWithPredicate() {
        TransactionRepository repo = new TransactionRepository();
        repo.save(tx(0, 1, 0));
        repo.save(tx(0, 2, 1));
        assertEquals(1, repo.findBy(t -> t.userId() == 2).size());
    }

    @Test
    void findByUserIdIsNewestFirst() {
        TransactionRepository repo = new TransactionRepository();
        repo.save(tx(0, 1, 0));
        repo.save(tx(0, 1, 5));
        repo.save(tx(0, 2, 9));
        List<Integer> ids = repo.findByUserId(1).stream().map(Transaction::id).toList();
        assertEquals(List.of(2, 1), ids);
    }

    @Test
    void userRepositoryFindsByUsername() {
        UserRepository repo = new UserRepository();
        repo.save(new User(0, "budi", "h", "Budi", Role.USER, null));
        assertTrue(repo.findByUsername("budi").isPresent());
        assertTrue(repo.findByUsername("ani").isEmpty());
    }
}
