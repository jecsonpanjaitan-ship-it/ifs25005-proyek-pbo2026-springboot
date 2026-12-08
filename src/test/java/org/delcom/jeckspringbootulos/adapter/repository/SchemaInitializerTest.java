package org.delcom.jeckspringbootulos.adapter.repository;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.sql.SQLException;
import javax.sql.DataSource;
import org.delcom.jeckspringbootulos.domain.exception.DomainException;
import org.delcom.jeckspringbootulos.support.TestDataSources;
import org.junit.jupiter.api.Test;

class SchemaInitializerTest {

    @Test
    void initializeIsIdempotent() {
        DataSource dataSource = TestDataSources.h2();
        SchemaInitializer initializer = new SchemaInitializer(dataSource);
        assertDoesNotThrow(initializer::initialize);
        assertDoesNotThrow(initializer::initialize);
    }

    @Test
    void initializeWrapsSqlException() throws Exception {
        DataSource dataSource = mock(DataSource.class);
        when(dataSource.getConnection()).thenThrow(new SQLException("no db"));
        assertThrows(DomainException.class, () -> new SchemaInitializer(dataSource).initialize());
    }

    @Test
    void constructorRejectsNull() {
        assertThrows(NullPointerException.class, () -> new SchemaInitializer(null));
    }
}
