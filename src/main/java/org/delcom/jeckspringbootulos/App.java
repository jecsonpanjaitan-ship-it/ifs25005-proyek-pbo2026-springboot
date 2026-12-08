package org.delcom.jeckspringbootulos;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Push;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
@Push
public class App implements AppShellConfigurator {

    public static void main(String[] args) {
        closeIfRequested(run(args));
    }

    static ConfigurableApplicationContext run(String[] args) {
        DotEnv.load();
        return SpringApplication.run(App.class, args);
    }

    static void closeIfRequested(ConfigurableApplicationContext context) {
        if (Boolean.parseBoolean(System.getProperty("ulosloka.close-after-start", "false"))) {
            context.close();
        }
    }
}
