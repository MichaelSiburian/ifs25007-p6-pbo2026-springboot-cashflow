package org.delcom.ifs25007springbootcashflow.adapter.repository;

import org.delcom.ifs25007springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25007springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25007springbootcashflow.domain.repository.ITransactionRepository;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;

/** Repository transaksi berbasis JDBC (ORDER BY created_at DESC, id DESC). */
public class JdbcTransactionRepository implements ITransactionRepository {

    private static final String COLUMNS = "id, user_id, description, amount, type, proof_path, created_at";

    private final DataSource dataSource;

    public JdbcTransactionRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Transaction save(Transaction transaction) {
        if (transaction.id() == 0) {
            int id = JdbcSupport.insert(dataSource,
                    "INSERT INTO transactions (description, amount, type, proof_path, user_id, created_at) "
                            + "VALUES (?, ?, ?, ?, ?, ?)",
                    statement -> {
                        bindFields(statement, transaction);
                        statement.setInt(5, transaction.userId());
                        statement.setTimestamp(6, Timestamp.valueOf(transaction.createdAt()));
                    });
            return transaction.withId(id);
        }
        JdbcSupport.update(dataSource,
                "UPDATE transactions SET description = ?, amount = ?, type = ?, proof_path = ? WHERE id = ?",
                statement -> {
                    bindFields(statement, transaction);
                    statement.setInt(5, transaction.id());
                });
        return transaction;
    }

    @Override
    public Optional<Transaction> findById(Integer id) {
        return JdbcSupport.query(dataSource, "SELECT " + COLUMNS + " FROM transactions WHERE id = ?",
                statement -> statement.setInt(1, id), JdbcTransactionRepository::map).stream().findFirst();
    }

    @Override
    public List<Transaction> findAll() {
        return JdbcSupport.query(dataSource, "SELECT " + COLUMNS + " FROM transactions ORDER BY id",
                JdbcSupport.NO_PARAMS, JdbcTransactionRepository::map);
    }

    @Override
    public List<Transaction> findByUserId(int userId) {
        return JdbcSupport.query(dataSource,
                "SELECT " + COLUMNS + " FROM transactions WHERE user_id = ? ORDER BY created_at DESC, id DESC",
                statement -> statement.setInt(1, userId), JdbcTransactionRepository::map);
    }

    @Override
    public boolean deleteById(Integer id) {
        return JdbcSupport.update(dataSource, "DELETE FROM transactions WHERE id = ?",
                statement -> statement.setInt(1, id)) > 0;
    }

    private static void bindFields(PreparedStatement statement, Transaction transaction) throws SQLException {
        statement.setString(1, transaction.description());
        statement.setLong(2, transaction.amount());
        statement.setString(3, transaction.type().name());
        statement.setString(4, transaction.proofPath());
    }

    private static Transaction map(ResultSet rs) throws SQLException {
        return new Transaction(rs.getInt("id"), rs.getInt("user_id"), rs.getString("description"),
                rs.getLong("amount"), TransactionType.valueOf(rs.getString("type")), rs.getString("proof_path"),
                rs.getTimestamp("created_at").toLocalDateTime());
    }
}
