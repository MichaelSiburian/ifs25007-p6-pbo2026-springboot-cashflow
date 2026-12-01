package org.delcom.ifs25007springbootcashflow.framework.view;

import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;

/** Indikator loading, atribut lang, dan meta SEO pada halaman index. */
@Component
public class LoadingIndicatorInitListener implements VaadinServiceInitListener {

    private static final long serialVersionUID = 1L;

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.addIndexHtmlRequestListener(response -> {
            response.getDocument().select("html").attr("lang", "id");
            response.getDocument().head()
                    .appendElement("meta").attr("name", "description")
                    .attr("content", "Cashflow: catat pemasukan dan pengeluaran, pantau saldo, "
                            + "dan buat transaksi otomatis dengan bantuan AI.");
            response.getDocument().head()
                    .appendElement("meta").attr("name", "theme-color").attr("content", "#2563EB");
        });
        event.getSource().addUIInitListener(uiEvent -> {
            var config = uiEvent.getUI().getLoadingIndicatorConfiguration();
            config.setFirstDelay(100);
            config.setSecondDelay(500);
            config.setThirdDelay(1500);
        });
    }
}
