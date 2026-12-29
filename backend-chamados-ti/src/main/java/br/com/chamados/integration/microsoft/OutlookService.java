
package br.com.chamados.integration.microsoft;

import br.com.chamados.integration.microsoft.dto.GraphMessageResponse;
import br.com.chamados.model.Chamado;
import br.com.chamados.repository.ChamadoRepository;
import br.com.chamados.service.ChamadoService;
import org.springframework.stereotype.Service;
import br.com.chamados.repository.OutlookSyncStateRepository;
import br.com.chamados.model.OutlookSyncState;
import java.time.Instant;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Service
public class OutlookService {

    private final MicrosoftGraphService graphService;
    private final JotformEmailParser parser;
    private final ChamadoService chamadoService;
    private final ChamadoRepository chamadoRepository;
    private final OutlookSyncStateRepository syncStateRepository;

    public OutlookService(
            MicrosoftGraphService graphService,
            JotformEmailParser parser,
            ChamadoService chamadoService,
            ChamadoRepository chamadoRepository,
            OutlookSyncStateRepository syncStateRepository
    ) {
        this.graphService = graphService;
        this.parser = parser;
        this.chamadoService = chamadoService;
        this.chamadoRepository = chamadoRepository;
        this.syncStateRepository = syncStateRepository;
    }



    public void sincronizarMensagens() {

        if (inicializarControleSincronizacao()) {
            return;
        }

        OutlookSyncState estado = syncStateRepository
                .findByChave("OUTLOOK_CHAMADOS")
                .orElseThrow();

        Instant ultimaSincronizacao = estado.getUltimaSincronizacao();

        var mensagens = graphService.consultarMensagens(
                ultimaSincronizacao.minus(Duration.ofMinutes(2))
        );

        Instant ultimaMensagemProcessada = ultimaSincronizacao;

        for (GraphMessageResponse mensagem : mensagens) {

            Instant dataRecebimento = OffsetDateTime
                    .parse(mensagem.receivedDateTime())
                    .toInstant();

            if (chamadoRepository.existsByIdEmailOutlook(mensagem.id())) {
                if (dataRecebimento.isAfter(ultimaMensagemProcessada)) {
                    ultimaMensagemProcessada = dataRecebimento;
                }
                continue;
            }

            try {

                if (mensagem.body() == null ||
                        !"html".equalsIgnoreCase(mensagem.body().contentType())) {

                    throw new IllegalArgumentException(
                            "Mensagem sem conteúdo HTML"
                    );
                }

                var dados = parser.extrairDados(mensagem.body().content());

                Chamado chamado = new Chamado();

                chamado.setNomePessoa(dados.nomePessoa());
                chamado.setSetorPessoa(dados.setorPessoa());
                chamado.setNivelUrgencia(dados.nivelUrgencia());
                chamado.setTipoProblema(dados.tipoProblema());

                chamado.setDataEnvio(
                        OffsetDateTime.parse(mensagem.receivedDateTime())
                                .toLocalDateTime()
                );

                chamado.setIdEmailOutlook(mensagem.id());

                chamadoService.criar(chamado);

                System.out.println(
                        "Chamado importado: " + mensagem.subject()
                );

            } catch (IllegalArgumentException e) {

                System.out.println(
                        "E-mail ignorado (não é um formulário válido): "
                                + mensagem.subject()
                                + " | Motivo: " + e.getMessage()
                );
            }

            if (dataRecebimento.isAfter(ultimaMensagemProcessada)) {
                ultimaMensagemProcessada = dataRecebimento;
            }
        }

        if (ultimaMensagemProcessada.isAfter(ultimaSincronizacao)) {
            estado.setUltimaSincronizacao(ultimaMensagemProcessada);
            syncStateRepository.save(estado);
        }
        sincronizarRespostasEnviadas();
    }

    private boolean inicializarControleSincronizacao() {

        boolean existeControle = syncStateRepository
                .findByChave("OUTLOOK_CHAMADOS")
                .isPresent();

        if (!existeControle) {

            OutlookSyncState estado = new OutlookSyncState();

            estado.setChave("OUTLOOK_CHAMADOS");
            estado.setUltimaSincronizacao(Instant.now());

            syncStateRepository.save(estado);

            System.out.println(
                    "Controle inicializado. Aguardando novos e-mails."
            );

            return true;
        }

        return false;
    }

    private void sincronizarRespostasEnviadas() {

        var chamadosAbertos = chamadoRepository
                .findByDataEncerramentoIsNullAndIdEmailOutlookIsNotNull();

        for (Chamado chamado : chamadosAbertos) {

            GraphMessageResponse mensagemOriginal =
                    graphService.consultarMensagemPorId(
                            chamado.getIdEmailOutlook()
                    );

            if (mensagemOriginal.conversationId() == null) {
                continue;
            }

            var respostas = graphService.consultarRespostasEnviadas(
                    mensagemOriginal.conversationId()
            );

            if (respostas.isEmpty()) {
                continue;
            }

            // Seleciona a primeira resposta enviada.
            var primeiraResposta = respostas.stream()
                    .filter(resposta -> resposta.sentDateTime() != null)
                    .min(java.util.Comparator.comparing(
                            resposta -> OffsetDateTime
                                    .parse(resposta.sentDateTime())
                                    .toInstant()
                    ))
                    .orElse(null);

            if (primeiraResposta == null) {
                continue;
            }

            LocalDateTime dataEncerramento = OffsetDateTime
                    .parse(primeiraResposta.sentDateTime())
                    .toLocalDateTime();

            String descricaoResolucao = "";

            if (primeiraResposta.body() != null
                    && primeiraResposta.body().content() != null) {

                String conteudo = primeiraResposta.body().content();

                if ("html".equalsIgnoreCase(
                        primeiraResposta.body().contentType())) {
                    descricaoResolucao = extrairCorpoResposta(conteudo);
                } else {
                    descricaoResolucao = conteudo;
                }
            }

            chamadoService.encerrarAutomaticamente(
                    chamado.getId(),
                    dataEncerramento,
                    descricaoResolucao
            );

            System.out.println(
                    "Chamado encerrado automaticamente: " + chamado.getId()
            );
        }
    }

    private String extrairCorpoResposta(String html) {

        System.out.println("HTML ORIGINAL DA RESPOSTA:");
        System.out.println(html);

        org.jsoup.nodes.Document documento =
                org.jsoup.Jsoup.parse(html);

        // Remove elementos que normalmente contêm o histórico da conversa.
        documento.select(
                "blockquote, " +
                        "div.gmail_quote, " +
                        "div.yahoo_quoted, " +
                        "div#divRplyFwdMsg, " +
                        "hr"
        ).remove();

        // Remove separadores comuns de mensagens anteriores.
        documento.select("div").forEach(div -> {
            String texto = div.text().trim().toLowerCase();

            if (texto.startsWith("de:") ||
                    texto.startsWith("from:") ||
                    texto.startsWith("enviado:") ||
                    texto.startsWith("sent:") ||
                    texto.startsWith("para:") ||
                    texto.startsWith("to:")) {

                div.remove();
            }
        });

        return documento.body().text().trim();
    }
}
