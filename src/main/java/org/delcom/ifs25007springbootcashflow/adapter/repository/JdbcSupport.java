package org.delcom.ifs25007springbootcashflow.adapter.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

/** Helper JDBC kecil agar penanganan SQLException terpusat di satu tempat. */
public final class JdbcSupport {

    @FunctionalInterface
    public interface SqlFunction<T, R> {
        R apply(T value) throws SQLException;
    }

    @FunctionalInterface
    public interface SqlBinder {
        void bind(PreparedStatement statement) throws SQLException;
    }

    static final SqlBinder NO_PARAMS = statement -> {
    };

    private JdbcSupport() {
    }

    public static <R> R execute(DataSource dataSource, SqlFunction<Connection, R> work) {
        try (Connection connection = dataSource.getConnection()) {
            return work.apply(connection);
        } catch (SQLException e) {
            throw new IllegalStateException("Operasi database gagal: " + e.getMessage(), e);
        }
    }

    static <T> List<T> query(DataSource dataSource, String sql, SqlBinder binder, SqlFunction<ResultSet, T> mapper) {
        return execute(dataSource, connection -> {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                binder.bind(statement);
                try (ResultSet resultSet = statement.executeQuery()) {
                    List<T> rows = new ArrayList<>();
                    while (resultSet.next()) {
                        rows.add(mapper.apply(resultSet));
                    }
                    return rows;
                }
            }
        });
    }

    static int update(DataSource dataSource, String sql, SqlBinder binder) {
        return execute(dataSource, connection -> {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                binder.bind(statement);
                return statement.executeUpdate();
            }
        });
    }

    static int insert(DataSource dataSource, String sql, SqlBinder binder) {
        return execute(dataSource, connection -> {
            try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                binder.bind(statement);
                statement.executeUpdate();
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    keys.next();
                    return keys.getInt("id");
                }
            }
        });
    }
}
