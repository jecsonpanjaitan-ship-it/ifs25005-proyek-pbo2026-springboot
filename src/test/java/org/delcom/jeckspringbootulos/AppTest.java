package org.delcom.jeckspringbootulos;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

class AppTest {

    @Test
    void instantiatesApplication() {
        new App();
    }

    @Test
    void mainClosesWhenRequested() {
        System.setProperty("ulosloka.close-after-start", "true");
        ConfigurableApplicationContext context = mock(ConfigurableApplicationContext.class);
        try (MockedStatic<SpringApplication> mocked = mockStatic(SpringApplication.class)) {
            mocked.when(() -> SpringApplication.run(eq(App.class), eq(new String[] {"--test"})))
                    .thenReturn(context);
            App.main(new String[] {"--test"});
            verify(context).close();
        } finally {
            System.clearProperty("ulosloka.close-after-start");
        }
    }

    @Test
    void mainKeepsContextOpenByDefault() {
        System.clearProperty("ulosloka.close-after-start");
        ConfigurableApplicationContext context = mock(ConfigurableApplicationContext.class);
        try (MockedStatic<SpringApplication> mocked = mockStatic(SpringApplication.class)) {
            mocked.when(() -> SpringApplication.run(eq(App.class), eq(new String[0])))
                    .thenReturn(context);
            App.main(new String[0]);
            verify(context, never()).close();
        }
    }

    @Test
    void closeIfRequestedIgnoresWhenDisabled() {
        System.setProperty("ulosloka.close-after-start", "false");
        ConfigurableApplicationContext context = mock(ConfigurableApplicationContext.class);
        try {
            App.closeIfRequested(context);
            verify(context, never()).close();
        } finally {
            System.clearProperty("ulosloka.close-after-start");
        }
    }
}
