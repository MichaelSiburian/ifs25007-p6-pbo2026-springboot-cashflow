package org.delcom.ifs25007springbootcashflow.adapter;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.delcom.ifs25007springbootcashflow.adapter.repository.JdbcSupport;
import org.delcom.ifs25007springbootcashflow.adapter.repository.JdbcTransactionRepository;
import org.delcom.ifs25007springbootcashflow.adapter.repository.JdbcUserRepository;
import org.delcom.ifs25007springbootcashflow.adapter.repository.SchemaInitializer;
import org.delcom.ifs25007springbootcashflow.domain.entity.Role;
import org.delcom.ifs25007springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25007springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25007springbootcashflow.domain.entity.User;
import java.lang.reflect.Proxy;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import javax.sql.DataSource;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JdbcRepositoryTest {

    private static final LocalDateTime T0 = LocalDateTime.of(2026, 1, 1, 8, 0);

    private DataSource dataSource;
    private JdbcUserRepository users;
    private JdbcTransactionRepository transactions;

    @BeforeEach
    void setUp() {
        JdbcDataSource ds = new JdbcDataSource();
        ds.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1");
        dataSource = ds;
        SchemaInitializer.initialize(dataSource);
        users = new JdbcUserRepository(dataSource);
        transactions = new JdbcTransactionRepository(dataSource);
    }

    private User newUser(String username) {
        return users.save(new User(0, username, "hash", "Nama " + username, Role.USER, null));
    }

    @Test
    void schemaInitializationIsIdempotent() {
        assertDoesNotThrow(() -> SchemaInitializer.initialize(dataSource));
    }

    @Test
    void userInsertUpdateFindDelete() {
        User budi = newUser("budi");
        assertEquals(1, budi.id());
        User updated = users.save(budi.withPhoto("p.png").withProfile("Budi Baru", "h2"));
        assertEquals("p.png", updated.photoPath());
        User found = users.findById(budi.id()).orElseThrow();
        assertEquals("Budi Baru", found.fullName());
        assertEquals("h2", found.passwordHash());
        assertEquals(Role.USER, found.role());
        assertEquals("p.png", found.photoPath());
        assertTrue(users.findById(99).isEmpty());
        assertEquals("budi", users.findByUsername("budi").orElseThrow().username());
        assertTrue(users.findByUsername("zzz").isEmpty());
        newUser("ani");
        assertEquals(2, users.findAll().size());
        assertTrue(users.deleteById(budi.id()));
        assertFalse(users.deleteById(budi.id()));
    }

    @Test
    void transactionInsertUpdateFindDelete() {
        User owner = newUser("budi");
        Transaction saved = transactions.save(
                new Transaction(0, owner.id(), "Gaji", 5_000_000, TransactionType.INCOME, null, T0));
        assertEquals(1, saved.id());
        Transaction updated = transactions.save(saved.withProofPath("bukti.png"));
        assertEquals("bukti.png", updated.proofPath());
        Transaction found = transactions.findById(saved.id()).orElseThrow();
        assertEquals("Gaji", found.description());
        assertEquals(5_000_000L, found.amount());
        assertEquals(TransactionType.INCOME, found.type());
        assertEquals("bukti.png", found.proofPath());
        assertEquals(T0, found.createdAt());
        assertEquals(owner.id(), found.userId());
        assertTrue(transactions.findById(99).isEmpty());
        assertEquals(1, transactions.findAll().size());
        assertTrue(transactions.deleteById(saved.id()));
        assertFalse(transactions.deleteById(saved.id()));
    }

    @Test
    void nullProofPathIsStoredAsNull() {
        User owner = newUser("budi");
        Transaction saved = transactions.save(
                new Transaction(0, owner.id(), "Kopi", 10, TransactionType.EXPENSE, null, T0));
        assertNull(transactions.findById(saved.id()).orElseThrow().proofPath());
    }

    @Test
    void findByUserIdOrdersNewestFirst() {
        User budi = newUser("budi");
        User ani = newUser("ani");
        transactions.save(new Transaction(0, budi.id(), "lama", 1, TransactionType.INCOME, null, T0));
        transactions.save(new Transaction(0, budi.id(), "baru", 1, TransactionType.INCOME, null, T0.plusDays(1)));
        transactions.save(new Transaction(0, budi.id(), "baru-sama", 1, TransactionType.INCOME, null, T0.plusDays(1)));
        transactions.save(new Transaction(0, ani.id(), "ani", 1, TransactionType.INCOME, null, T0));
        List<String> names = transactions.findByUserId(budi.id()).stream().map(Transaction::description).toList();
        assertEquals(List.of("baru-sama", "baru", "lama"), names);
    }

    @Test
    void sqlFailureIsWrappedInIllegalStateException() {
        DataSource broken = (DataSource) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] {DataSource.class}, (proxy, method, args) -> {
                    throw new SQLException("tidak bisa konek");
                });
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> new JdbcUserRepository(broken).findAll());
        assertTrue(ex.getMessage().contains("tidak bisa konek"));
        assertThrows(IllegalStateException.class, () -> JdbcSupport.execute(broken, c -> 1));
    }
}
