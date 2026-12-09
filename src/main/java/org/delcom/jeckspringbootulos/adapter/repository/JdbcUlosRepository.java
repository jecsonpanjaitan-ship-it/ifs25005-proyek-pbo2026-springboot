package org.delcom.jeckspringbootulos.adapter.repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.delcom.jeckspringbootulos.domain.entity.Ulos;
import org.delcom.jeckspringbootulos.domain.entity.UlosCondition;
import org.delcom.jeckspringbootulos.domain.exception.EntityNotFoundException;
import org.delcom.jeckspringbootulos.domain.repository.IUlosRepository;

public class JdbcUlosRepository extends JdbcSupport implements IUlosRepository {

    private static final String SELECT =
            "SELECT id, name, \"type\", ceremonial_use, origin, dominant_color, quantity, "
                    + "ulos_condition, acquired_year, image_path, updated_at FROM ulos";

    private static final String INSERT_SQL = """
            INSERT INTO ulos (name, "type", ceremonial_use, origin, dominant_color,
              quantity, ulos_condition, acquired_year, image_path, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String UPDATE_SQL = """
            UPDATE ulos
            SET name = ?, "type" = ?, ceremonial_use = ?, origin = ?, dominant_color = ?,
                quantity = ?, ulos_condition = ?, acquired_year = ?, image_path = ?, updated_at = ?
            WHERE id = ?
            """;

    public JdbcUlosRepository(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public Ulos save(Ulos entity) {
        if (entity.id() == null) {
            return insert(entity);
        }
        return update(entity);
    }

    private Ulos insert(Ulos entity) {
        return withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
                bindUlos(statement, entity);
                statement.executeUpdate();
                return entity.withId(generatedId(statement));
            }
        });
    }

    private Ulos update(Ulos entity) {
        return withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {
                bindUlos(statement, entity);
                statement.setInt(11, entity.id());
                int updated = statement.executeUpdate();
                if (updated == 0) {
                    throw new EntityNotFoundException("Ulos", entity.id());
                }
                return entity;
            }
        });
    }

    @Override
    public Optional<Ulos> findById(Integer id) {
        return withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE id = ?")) {
                statement.setInt(1, id);
                try (ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next() ? Optional.of(mapUlos(resultSet)) : Optional.empty();
                }
            }
        });
    }

    @Override
    public List<Ulos> findAll() {
        return search(null, null, null);
    }

    @Override
    public List<Ulos> search(String nameQuery, String type, UlosCondition condition) {
        return withConnection(connection -> {
            StringBuilder sql = new StringBuilder(SELECT + " WHERE 1=1");
            List<Object> params = new ArrayList<>();
            if (nameQuery != null && !nameQuery.isBlank()) {
                sql.append(" AND LOWER(name) LIKE ?");
                params.add("%" + nameQuery.toLowerCase() + "%");
            }
            if (type != null && !type.isBlank()) {
                sql.append(" AND \"type\" = ?");
                params.add(type);
            }
            if (condition != null) {
                sql.append(" AND ulos_condition = ?");
                params.add(condition.name());
            }
            sql.append(" ORDER BY updated_at DESC, id DESC");
            try (PreparedStatement statement = connection.prepareStatement(sql.toString())) {
                for (int i = 0; i < params.size(); i++) {
                    statement.setObject(i + 1, params.get(i));
                }
                try (ResultSet resultSet = statement.executeQuery()) {
                    List<Ulos> items = new ArrayList<>();
                    while (resultSet.next()) {
                        items.add(mapUlos(resultSet));
                    }
                    return items;
                }
            }
        });
    }

    @Override
    public void deleteById(Integer id) {
        withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement("DELETE FROM ulos WHERE id = ?")) {
                statement.setInt(1, id);
                statement.executeUpdate();
                return null;
            }
        });
    }

    private static void bindUlos(PreparedStatement statement, Ulos entity) throws SQLException {
        statement.setString(1, entity.name());
        statement.setString(2, entity.type());
        statement.setString(3, entity.ceremonialUse());
        statement.setString(4, entity.origin());
        statement.setString(5, entity.dominantColor());
        statement.setInt(6, entity.quantity());
        statement.setString(7, entity.condition().name());
        if (entity.acquiredYear() == null) {
            statement.setNull(8, Types.INTEGER);
        } else {
            statement.setInt(8, entity.acquiredYear());
        }
        statement.setString(9, entity.imagePath());
        statement.setTimestamp(10, Timestamp.valueOf(entity.updatedAt()));
    }

    static Ulos mapUlos(ResultSet resultSet) throws SQLException {
        int year = resultSet.getInt("acquired_year");
        Integer acquiredYear = resultSet.wasNull() ? null : year;
        return new Ulos(
                resultSet.getInt("id"),
                resultSet.getString("name"),
                resultSet.getString("type"),
                resultSet.getString("ceremonial_use"),
                resultSet.getString("origin"),
                resultSet.getString("dominant_color"),
                resultSet.getInt("quantity"),
                parseEnum(UlosCondition.class, resultSet.getString("ulos_condition")),
                acquiredYear,
                resultSet.getString("image_path"),
                resultSet.getTimestamp("updated_at").toLocalDateTime());
    }
}