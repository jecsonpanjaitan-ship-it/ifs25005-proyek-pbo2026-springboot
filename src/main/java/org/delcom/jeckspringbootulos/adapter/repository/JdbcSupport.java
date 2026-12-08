package org.delcom.jeckspringbootulos.adapter.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;
import javax.sql.DataSource;
import org.delcom.jeckspringbootulos.domain.exception.DomainException;
import org.delcom.jeckspringbootulos.domain.exception.ValidationException;

public abstract class JdbcSupport {

    protected final DataSource dataSource;

    protected JdbcSupport(DataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource);
    }

    protected <T> T withConnection(SqlFunction<T> function) {
        try (Connection connection = dataSource.getConnection()) {
            return function.apply(connection);
        } catch (SQLException ex) {
            throw wrap(ex);
        }
    }

    protected DomainException wrap(SQLException ex) {
        if ("23505".equals(ex.getSQLState())) {
            return new ValidationException("Data duplikat", ex);
        }
        return new DomainException("Gagal mengakses data", ex);
    }

    protected int generatedId(PreparedStatement statement) throws SQLException {
        try (ResultSet keys = statement.getGeneratedKeys()) {
            if (!keys.next()) {
                throw new DomainException("Gagal mengambil id baru");
            }
            return keys.getInt(1);
        }
    }

    protected static <E extends Enum<E>> E parseEnum(Class<E> type, String value) {
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException | NullPointerException ex) {
            throw new DomainException("Nilai tidak valid: " + value, ex);
        }
    }

    @FunctionalInterface
    protected interface SqlFunction<T> {
        T apply(Connection connection) throws SQLException;
    }
}
