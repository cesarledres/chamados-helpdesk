
package br.com.chamados.integration.microsoft;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OutlookSyncScheduler {

    private final OutlookService outlookService;

    public OutlookSyncScheduler(OutlookService outlookService) {
        this.outlookService = outlookService;
    }

    @Scheduled(fixedDelay = 300000)
    public void sincronizar() {

        try {
            outlookService.sincronizarMensagens();

        } catch (Exception e) {
            System.err.println(
                    "Erro ao sincronizar e-mails do Outlook: "
                            + e.getMessage()
            );
        }
    }
}
