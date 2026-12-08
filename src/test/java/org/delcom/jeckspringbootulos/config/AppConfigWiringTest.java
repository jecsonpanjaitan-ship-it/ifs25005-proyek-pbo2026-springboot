package org.delcom.jeckspringbootulos.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.delcom.jeckspringbootulos.adapter.ai.InMemoryUlosAdvisor;
import org.delcom.jeckspringbootulos.adapter.ai.OpenAiUlosAdvisor;
import org.delcom.jeckspringbootulos.adapter.presenter.SummaryPresenter;
import org.delcom.jeckspringbootulos.adapter.repository.SchemaInitializer;
import org.delcom.jeckspringbootulos.adapter.storage.LocalFileStorage;
import org.delcom.jeckspringbootulos.domain.repository.IFileStorage;
import org.delcom.jeckspringbootulos.domain.repository.IPasswordHasher;
import org.delcom.jeckspringbootulos.domain.repository.IUlosAdviceService;
import org.delcom.jeckspringbootulos.domain.repository.IUlosLogRepository;
import org.delcom.jeckspringbootulos.domain.repository.IUlosRepository;
import org.delcom.jeckspringbootulos.domain.repository.IUserRepository;
import org.delcom.jeckspringbootulos.support.TestDataSources;
import org.delcom.jeckspringbootulos.usecase.AuthUseCase;
import org.delcom.jeckspringbootulos.usecase.UlosAdviceUseCase;
import org.delcom.jeckspringbootulos.usecase.UlosLogUseCase;
import org.delcom.jeckspringbootulos.usecase.UlosUseCase;
import java.nio.file.Path;
import java.time.Clock;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AppConfigWiringTest {

    @Test
    void wiresUseCasesAndRunsSeed(@TempDir Path dir) throws Exception {
        DataSource ds = TestDataSources.h2();
        AppConfig config = new AppConfig();
        SchemaInitializer schema = config.schemaInitializer(ds);
        IUserRepository users = config.userRepository(ds, schema);
        IUlosRepository ulos = config.ulosRepository(ds, schema);
        IUlosLogRepository logs = config.ulosLogRepository(ds, schema);
        Clock clock = config.clock();
        IPasswordHasher hasher = config.passwordHasher();
        assertTrue(hasher.matches("rahasia123", hasher.hash("rahasia123")));
        IFileStorage storage = config.fileStorage(dir.toString());
        assertInstanceOf(LocalFileStorage.class, storage);

        IUlosAdviceService advice = config.adviceService("https://api.openai.com/v1", "kunci", "m");
        assertInstanceOf(OpenAiUlosAdvisor.class, advice);
        assertInstanceOf(InMemoryUlosAdvisor.class, config.adviceService("https://x", "", "m"));
        assertInstanceOf(InMemoryUlosAdvisor.class, config.adviceService("https://x", null, "m"));

        AuthUseCase auth = config.authUseCase(users, hasher);
        UlosUseCase ulosUseCase = config.ulosUseCase(ulos, logs, clock);
        UlosLogUseCase logUseCase = config.ulosLogUseCase(ulos, logs, clock);
        assertNotNull(config.ulosAdviceUseCase(ulos, advice, logUseCase, clock));
        assertInstanceOf(SummaryPresenter.class, config.summaryPresenter());

        SeedData seed = config.seedData(auth, users, ulos, logs, clock, "admin", "secret123", "Admin");
        config.seedRunner(seed).run(null);
        assertEquals(1, auth.listUsers().size());
        assertEquals(6, ulosUseCase.summary().totalTypes());
        assertEquals(3, ulosUseCase.summary().usageLast30Days());
    }
}
