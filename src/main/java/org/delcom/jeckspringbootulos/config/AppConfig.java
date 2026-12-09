package org.delcom.jeckspringbootulos.config;

import org.delcom.jeckspringbootulos.adapter.ai.InMemoryUlosAdvisor;
import org.delcom.jeckspringbootulos.adapter.ai.OpenAiUlosAdvisor;
import org.delcom.jeckspringbootulos.adapter.presenter.SummaryPresenter;
import org.delcom.jeckspringbootulos.adapter.repository.JdbcUlosLogRepository;
import org.delcom.jeckspringbootulos.adapter.repository.JdbcUlosRepository;
import org.delcom.jeckspringbootulos.adapter.repository.JdbcUserRepository;
import org.delcom.jeckspringbootulos.adapter.repository.SchemaInitializer;
import org.delcom.jeckspringbootulos.adapter.storage.LocalFileStorage;
import org.delcom.jeckspringbootulos.domain.repository.IFileStorage;
import org.delcom.jeckspringbootulos.domain.repository.IPasswordHasher;
import org.delcom.jeckspringbootulos.domain.repository.IUlosAdviceService;
import org.delcom.jeckspringbootulos.domain.repository.IUlosLogRepository;
import org.delcom.jeckspringbootulos.domain.repository.IUlosRepository;
import org.delcom.jeckspringbootulos.domain.repository.IUserRepository;
import org.delcom.jeckspringbootulos.framework.auth.PasswordHasher;
import org.delcom.jeckspringbootulos.usecase.AuthUseCase;
import org.delcom.jeckspringbootulos.usecase.UlosAdviceUseCase;
import org.delcom.jeckspringbootulos.usecase.UlosLogUseCase;
import org.delcom.jeckspringbootulos.usecase.UlosUseCase;
import java.net.http.HttpClient;
import java.nio.file.Path;
import java.time.Clock;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Composition root: satu-satunya tempat yang tahu semua implementasi konkret. */
@Configuration
public class AppConfig {

    @Bean
    public SchemaInitializer schemaInitializer(DataSource dataSource) {
        SchemaInitializer initializer = new SchemaInitializer(dataSource);
        initializer.initialize();
        return initializer;
    }

    @Bean
    public IUserRepository userRepository(DataSource dataSource, SchemaInitializer schemaInitializer) {
        return new JdbcUserRepository(dataSource);
    }

    @Bean
    public IUlosRepository ulosRepository(DataSource dataSource, SchemaInitializer schemaInitializer) {
        return new JdbcUlosRepository(dataSource);
    }

    @Bean
    public IUlosLogRepository ulosLogRepository(DataSource dataSource, SchemaInitializer schemaInitializer) {
        return new JdbcUlosLogRepository(dataSource);
    }

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public IPasswordHasher passwordHasher() {
        return new PasswordHasher();
    }

    @Bean
    public IFileStorage fileStorage(@Value("${app.upload-dir}") String uploadDir) {
        return new LocalFileStorage(Path.of(uploadDir));
    }

    @Bean
    public IUlosAdviceService adviceService(@Value("${app.openai.endpoint}") String endpoint,
                                            @Value("${app.openai.key}") String key,
                                            @Value("${app.openai.model}") String model) {
        if (key == null || key.isBlank()) {
            return new InMemoryUlosAdvisor();
        }
        return new OpenAiUlosAdvisor(HttpClient.newHttpClient(),
                OpenAiUlosAdvisor.completionsUrl(endpoint), key, model);
    }

    @Bean
    public AuthUseCase authUseCase(IUserRepository users, IPasswordHasher hasher) {
        return new AuthUseCase(users, hasher);
    }

    @Bean
    public UlosUseCase ulosUseCase(IUlosRepository ulos, IUlosLogRepository logs, Clock clock) {
        return new UlosUseCase(ulos, logs, clock);
    }

    @Bean
    public UlosLogUseCase ulosLogUseCase(IUlosRepository ulos, IUlosLogRepository logs, Clock clock) {
        return new UlosLogUseCase(ulos, logs, clock);
    }

    @Bean
    public UlosAdviceUseCase ulosAdviceUseCase(IUlosRepository ulos, IUlosAdviceService advice,
                                               UlosLogUseCase logUseCase, Clock clock) {
        return new UlosAdviceUseCase(ulos, advice, logUseCase, clock);
    }

    @Bean
    public SummaryPresenter summaryPresenter() {
        return new SummaryPresenter();
    }

    @Bean
    public SeedData seedData(AuthUseCase auth, IUserRepository users, IUlosRepository ulos,
                             IUlosLogRepository logs, Clock clock,
                             @Value("${app.root.username}") String rootUsername,
                             @Value("${app.root.password}") String rootPassword,
                             @Value("${app.root.full-name}") String rootFullName) {
        return new SeedData(auth, users, ulos, logs, clock,
                new SeedData.RootAccount(rootUsername, rootPassword, rootFullName));
    }

    /** Dijalankan setelah skema dibuat (SchemaInitializer sudah menjalankan initialize()). */
    @Bean
    public ApplicationRunner seedRunner(SeedData seedData) {
        return args -> seedData.seed();
    }
}
