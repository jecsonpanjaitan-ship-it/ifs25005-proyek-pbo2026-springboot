package org.delcom.jeckspringbootulos.framework.view;

import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;

/**
 * Memberi atribut live-region pada indikator koneksi bawaan Vaadin agar
 * dianggap sebagai region yang sah oleh aturan Axe "region".
 */
@Component
public class ConnectionIndicatorA11y implements VaadinServiceInitListener {

    private static final String MARK_INDICATOR_JS = """
            let attempts = 0;
            const timer = setInterval(() => {
              const indicator = document.querySelector('vaadin-connection-indicator');
              if (indicator) {
                indicator.setAttribute('role', 'status');
                indicator.setAttribute('aria-live', 'polite');
                clearInterval(timer);
              } else if (++attempts >= 50) {
                clearInterval(timer);
              }
            }, 100);
            """;

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addUIInitListener(uiEvent ->
                uiEvent.getUI().getPage().executeJs(MARK_INDICATOR_JS));
    }
}