package org.delcom.jeckspringbootulos.adapter.repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.delcom.jeckspringbootulos.domain.entity.Role;
import org.delcom.jeckspringbootulos.domain.entity.User;
import org.delcom.jeckspringbootulos.domain.exception.EntityNotFoundException;
import org.delcom.jeckspringbootulos.domain.repository.IUserRepository;

public class JdbcUserRepository extends JdbcSupport implements IUserRepository {

    private static final String SELECT = "SELECT id, username, password_hash, full_name, role, photo_path FROM users";

    private static final String INSERT_SQL = """
            INSERT INTO users (username, password_hash, full_name, role, photo_path)
            VALUES (?, ?, ?, ?, ?)
            """;

    private static final String UPDATE_SQL = """
            UPDATE users
            SET username = ?, password_hash = ?, full_name = ?, role = ?, photo_path = ?
            WHERE id = ?
            """;

    public JdbcUserRepository(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public User save(User entity) {
        if (entity.id() == null) {
            return insert(entity);
        }
        return update(entity);
    }

    private User insert(User entity) {
        return withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
                bindUser(statement, entity);
                statement.executeUpdate();
                return entity.withId(generatedId(statement));
            }
        });
    }

    private User update(User entity) {
        return withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {
                bindUser(statement, entity);
                statement.setInt(6, entity.id());
                int updated = statement.executeUpdate();
                if (updated == 0) {
                    throw new EntityNotFoundException("User", entity.id());
                }
                return entity;
            }
        });
    }

    @Override
    public Optional<User> findById(Integer id) {
        return withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE id = ?")) {
                statement.setInt(1, id);
                try (ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next() ? Optional.of(mapUser(resultSet)) : Optional.empty();
                }
            }
        });
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE username = ?")) {
                statement.setString(1, username);
                try (ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next() ? Optional.of(mapUser(resultSet)) : Optional.empty();
                }
            }
        });
    }

    @Override
    public List<User> findAll() {
        return withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(SELECT + " ORDER BY id DESC");
                 ResultSet resultSet = statement.executeQuery()) {
                List<User> users = new ArrayList<>();
                while (resultSet.next()) {
                    users.add(mapUser(resultSet));
                }
                return users;
            }
        });
    }

    @Override
    public void deleteById(Integer id) {
        withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement("DELETE FROM users WHERE id = ?")) {
                statement.setInt(1, id);
                statement.executeUpdate();
                return null;
            }
        });
    }

    private static void bindUser(PreparedStatement statement, User entity) throws SQLException {
        statement.setString(1, entity.username());
        statement.setString(2, entity.passwordHash());
        statement.setString(3, entity.fullName());
        statement.setString(4, entity.role().name());
        statement.setString(5, entity.photoPath());
    }

    static User mapUser(ResultSet resultSet) throws SQLException {
        return new User(
                resultSet.getInt("id"),
                resultSet.getString("username"),
                resultSet.getString("password_hash"),
                resultSet.getString("full_name"),
                parseEnum(Role.class, resultSet.getString("role")),
                resultSet.getString("photo_path"));
    }
}