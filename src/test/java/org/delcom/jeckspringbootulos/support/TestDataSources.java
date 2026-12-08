package org.delcom.jeckspringbootulos.support;

import java.util.UUID;
import javax.sql.DataSource;
import org.delcom.jeckspringbootulos.adapter.repository.SchemaInitializer;
import org.h2.jdbcx.JdbcDataSource;

public final class TestDataSources {

    private TestDataSources() {
    }

    public static DataSource h2() {
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:ulos_" + UUID.randomUUID()
                + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1");
        dataSource.setUser("sa");
        dataSource.setPassword("");
        new SchemaInitializer(dataSource).initialize();
        return dataSource;
    }
}
