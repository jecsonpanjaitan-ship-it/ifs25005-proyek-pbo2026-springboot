package org.delcom.jeckspringbootulos;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Meta;
import com.vaadin.flow.component.page.Push;
import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.theme.lumo.Lumo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
@Push
@Meta(name = "description", content = "Katalog koleksi ulos dan penasihat pemilihan ulos adat berbasis AI.")
@StyleSheet(Lumo.STYLESHEET)
@StyleSheet("styles.css")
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