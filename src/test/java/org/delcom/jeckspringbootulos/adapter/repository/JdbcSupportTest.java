package org.delcom.jeckspringbootulos.adapter.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.delcom.jeckspringbootulos.domain.entity.Role;
import org.delcom.jeckspringbootulos.domain.exception.DomainException;
import org.delcom.jeckspringbootulos.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

class JdbcSupportTest {

    static final class VisibleSupport extends JdbcSupport {
        VisibleSupport(DataSource dataSource) {
            super(dataSource);
        }
    }

    @Test
    void constructorRejectsNull() {
        assertThrows(NullPointerException.class, () -> new VisibleSupport(null));
    }

    @Test
    void wrapDuplicateAsValidation() {
        VisibleSupport support = new VisibleSupport(mock(DataSource.class));
        SQLException duplicate = new SQLException("dup", "23505");
        assertInstanceOf(ValidationException.class, support.wrap(duplicate));
        SQLException other = new SQLException("fail", "08000");
        DomainException wrapped = support.wrap(other);
        assertEquals("Gagal mengakses data", wrapped.getMessage());
    }

    @Test
    void withConnectionWrapsSqlException() throws Exception {
        DataSource dataSource = mock(DataSource.class);
        when(dataSource.getConnection()).thenThrow(new SQLException("down", "08000"));
        VisibleSupport support = new VisibleSupport(dataSource);
        assertThrows(DomainException.class, () -> support.withConnection(connection -> null));
    }

    @Test
    void generatedIdRequiresRow() throws Exception {
        VisibleSupport support = new VisibleSupport(mock(DataSource.class));
        PreparedStatement statement = mock(PreparedStatement.class);
        ResultSet keys = mock(ResultSet.class);
        when(statement.getGeneratedKeys()).thenReturn(keys);
        when(keys.next()).thenReturn(false);
        assertThrows(DomainException.class, () -> support.generatedId(statement));

        when(keys.next()).thenReturn(true);
        when(keys.getInt(1)).thenReturn(42);
        assertEquals(42, support.generatedId(statement));
    }

    @Test
    void parseEnumRejectsInvalid() {
        assertEquals(Role.ADMIN, JdbcSupport.parseEnum(Role.class, "ADMIN"));
        assertThrows(DomainException.class, () -> JdbcSupport.parseEnum(Role.class, "BOSS"));
        assertThrows(DomainException.class, () -> JdbcSupport.parseEnum(Role.class, null));
    }
}
