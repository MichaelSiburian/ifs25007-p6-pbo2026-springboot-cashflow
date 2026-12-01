package org.delcom.ifs25007springbootcashflow.adapter.repository;

import org.delcom.ifs25007springbootcashflow.domain.entity.Role;
import org.delcom.ifs25007springbootcashflow.domain.entity.User;
import org.delcom.ifs25007springbootcashflow.domain.repository.IUserRepository;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;

/** Repository pengguna berbasis JDBC (runtime: PostgreSQL). */
public class JdbcUserRepository implements IUserRepository {

    private static final String COLUMNS = "id, username, password_hash, full_name, role, photo_path";

    private final DataSource dataSource;

    public JdbcUserRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public User save(User user) {
        if (user.id() == 0) {
            int id = JdbcSupport.insert(dataSource,
                    "INSERT INTO users (username, password_hash, full_name, role, photo_path) VALUES (?, ?, ?, ?, ?)",
                    statement -> bindFields(statement, user));
            return user.withId(id);
        }
        JdbcSupport.update(dataSource,
                "UPDATE users SET username = ?, password_hash = ?, full_name = ?, role = ?, photo_path = ? WHERE id = ?",
                statement -> {
                    bindFields(statement, user);
                    statement.setInt(6, user.id());
                });
        return user;
    }

    @Override
    public Optional<User> findById(Integer id) {
        return JdbcSupport.query(dataSource, "SELECT " + COLUMNS + " FROM users WHERE id = ?",
                statement -> statement.setInt(1, id), JdbcUserRepository::map).stream().findFirst();
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return JdbcSupport.query(dataSource, "SELECT " + COLUMNS + " FROM users WHERE username = ?",
                statement -> statement.setString(1, username), JdbcUserRepository::map).stream().findFirst();
    }

    @Override
    public List<User> findAll() {
        return JdbcSupport.query(dataSource, "SELECT " + COLUMNS + " FROM users ORDER BY id",
                JdbcSupport.NO_PARAMS, JdbcUserRepository::map);
    }

    @Override
    public boolean deleteById(Integer id) {
        return JdbcSupport.update(dataSource, "DELETE FROM users WHERE id = ?",
                statement -> statement.setInt(1, id)) > 0;
    }

    private static void bindFields(PreparedStatement statement, User user) throws SQLException {
        statement.setString(1, user.username());
        statement.setString(2, user.passwordHash());
        statement.setString(3, user.fullName());
        statement.setString(4, user.role().name());
        statement.setString(5, user.photoPath());
    }

    private static User map(ResultSet rs) throws SQLException {
        return new User(rs.getInt("id"), rs.getString("username"), rs.getString("password_hash"),
                rs.getString("full_name"), Role.valueOf(rs.getString("role")), rs.getString("photo_path"));
    }
}
