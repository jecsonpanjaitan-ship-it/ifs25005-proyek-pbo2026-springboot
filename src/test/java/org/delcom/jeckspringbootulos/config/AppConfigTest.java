package org.delcom.jeckspringbootulos.config;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import javax.sql.DataSource;
import org.delcom.jeckspringbootulos.adapter.repository.JdbcUlosLogRepository;
import org.delcom.jeckspringbootulos.adapter.repository.JdbcUlosRepository;
import org.delcom.jeckspringbootulos.adapter.repository.JdbcUserRepository;
import org.delcom.jeckspringbootulos.adapter.repository.SchemaInitializer;
import org.delcom.jeckspringbootulos.support.TestDataSources;
import org.junit.jupiter.api.Test;

class AppConfigTest {

    @Test
    void wiresJdbcAdapters() {
        DataSource dataSource = TestDataSources.h2();
        AppConfig config = new AppConfig();
        SchemaInitializer initializer = config.schemaInitializer(dataSource);
        assertNotNull(initializer);
        assertInstanceOf(JdbcUserRepository.class, config.userRepository(dataSource, initializer));
        assertInstanceOf(JdbcUlosRepository.class, config.ulosRepository(dataSource, initializer));
        assertInstanceOf(JdbcUlosLogRepository.class, config.ulosLogRepository(dataSource, initializer));
    }
}
