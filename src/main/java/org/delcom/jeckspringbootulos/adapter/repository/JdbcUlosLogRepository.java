package org.delcom.jeckspringbootulos.adapter.repository;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.delcom.jeckspringbootulos.domain.entity.LogType;
import org.delcom.jeckspringbootulos.domain.entity.UlosLog;
import org.delcom.jeckspringbootulos.domain.exception.EntityNotFoundException;
import org.delcom.jeckspringbootulos.domain.repository.IUlosLogRepository;

public class JdbcUlosLogRepository extends JdbcSupport implements IUlosLogRepository {

    private static final String COLUMNS =
            "id, ulos_id, user_id, log_type, event_name, log_date, note, proof_path, created_at";
    private static final String SELECT = "SELECT " + COLUMNS + " FROM ulos_logs";
    private static final String ORDER = " ORDER BY created_at DESC, id DESC";

    private static final String INSERT_SQL = """
            INSERT INTO ulos_logs (ulos_id, user_id, log_type, event_name, log_date, note, proof_path, created_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String UPDATE_SQL = """
            UPDATE ulos_logs
            SET ulos_id = ?, user_id = ?, log_type = ?, event_name = ?, log_date = ?, note = ?, proof_path = ?, created_at = ?
            WHERE id = ?
            """;

    public JdbcUlosLogRepository(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public UlosLog save(UlosLog entity) {
        if (entity.id() == null) {
            return insert(entity);
        }
        return update(entity);
    }

    private UlosLog insert(UlosLog entity) {
        return withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
                bindLog(statement, entity);
                statement.executeUpdate();
                return entity.withId(generatedId(statement));
            }
        });
    }

    private UlosLog update(UlosLog entity) {
        return withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {
                bindLog(statement, entity);
                statement.setInt(9, entity.id());
                int updated = statement.executeUpdate();
                if (updated == 0) {
                    throw new EntityNotFoundException("UlosLog", entity.id());
                }
                return entity;
            }
        });
    }

    @Override
    public Optional<UlosLog> findById(Integer id) {
        return withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE id = ?")) {
                statement.setInt(1, id);
                try (ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next() ? Optional.of(mapLog(resultSet)) : Optional.empty();
                }
            }
        });
    }

    @Override
    public List<UlosLog> findAll() {
        return query(SELECT + ORDER);
    }

    @Override
    public List<UlosLog> findByUlosId(Integer ulosId) {
        return withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    SELECT + " WHERE ulos_id = ?" + ORDER)) {
                statement.setInt(1, ulosId);
                return readLogs(statement);
            }
        });
    }

    @Override
    public List<UlosLog> findByUserId(Integer userId) {
        return withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    SELECT + " WHERE user_id = ?" + ORDER)) {
                statement.setInt(1, userId);
                return readLogs(statement);
            }
        });
    }

    @Override
    public void deleteById(Integer id) {
        withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement("DELETE FROM ulos_logs WHERE id = ?")) {
                statement.setInt(1, id);
                statement.executeUpdate();
                return null;
            }
        });
    }

    private List<UlosLog> query(String sql) {
        return withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                return readLogs(statement);
            }
        });
    }

    private static List<UlosLog> readLogs(PreparedStatement statement) throws SQLException {
        try (ResultSet resultSet = statement.executeQuery()) {
            List<UlosLog> logs = new ArrayList<>();
            while (resultSet.next()) {
                logs.add(mapLog(resultSet));
            }
            return logs;
        }
    }

    private static void bindLog(PreparedStatement statement, UlosLog entity) throws SQLException {
        statement.setInt(1, entity.ulosId());
        statement.setInt(2, entity.userId());
        statement.setString(3, entity.logType().name());
        statement.setString(4, entity.eventName());
        statement.setDate(5, Date.valueOf(entity.logDate()));
        statement.setString(6, entity.note());
        statement.setString(7, entity.proofPath());
        statement.setTimestamp(8, Timestamp.valueOf(entity.createdAt()));
    }

    static UlosLog mapLog(ResultSet resultSet) throws SQLException {
        return new UlosLog(
                resultSet.getInt("id"),
                resultSet.getInt("ulos_id"),
                resultSet.getInt("user_id"),
                parseEnum(LogType.class, resultSet.getString("log_type")),
                resultSet.getString("event_name"),
                resultSet.getDate("log_date").toLocalDate(),
                resultSet.getString("note"),
                resultSet.getString("proof_path"),
                resultSet.getTimestamp("created_at").toLocalDateTime());
    }
}