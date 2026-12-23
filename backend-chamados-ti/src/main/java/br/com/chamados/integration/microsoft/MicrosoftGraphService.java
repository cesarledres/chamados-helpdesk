
package br.com.chamados.integration.microsoft;

import br.com.chamados.integration.microsoft.dto.GraphMessageResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.springframework.web.util.UriUtils;

import java.time.Instant;
import java.util.ArrayList;

import java.util.List;
import java.util.Map;

@Service
public class MicrosoftGraphService {

    private final MicrosoftAuthService authService;
    private final RestClient restClient = RestClient.create();

    @Value("${microsoft.mailbox}")
    private String mailbox;

    @Value("${microsoft.folder-id}")
    private String folderId;

    public MicrosoftGraphService(MicrosoftAuthService authService) {
        this.authService = authService;
    }

    public List<GraphMessageResponse> consultarMensagens(Instant recebidasDepoisDe) {

        String token = authService.obterToken();

        String folderIdEncoded = UriUtils.encodePathSegment(folderId, StandardCharsets.UTF_8);

        String mailboxEncoded = URLEncoder.encode(mailbox, StandardCharsets.UTF_8)
                .replace("+", "%20");

        String urlInicial = "https://graph.microsoft.com/v1.0/users/"
                + mailboxEncoded
                + "/mailFolders/"
                + folderIdEncoded
                + "/messages"
                + "?$select=id,subject,conversationId,receivedDateTime,body"
                + "&$filter=receivedDateTime%20gt%20"
                + recebidasDepoisDe
                + "&$orderby=receivedDateTime%20asc"
                + "&$top=100";

        List<GraphMessageResponse> resultado = new ArrayList<>();
        String proximaUrl = urlInicial;

        while (proximaUrl != null) {
            Map<String, Object> resposta = restClient.get()
                    .uri(URI.create(proximaUrl))
                    .headers(headers -> headers.setBearerAuth(token))
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            List<Map<String, Object>> mensagens =
                    (List<Map<String, Object>>) resposta.get("value");

            ObjectMapper mapper = new ObjectMapper();

            if (mensagens != null) {
                mensagens.stream()
                        .map(mensagem -> mapper.convertValue(
                                mensagem,
                                GraphMessageResponse.class
                        ))
                        .forEach(resultado::add);
            }

            proximaUrl = (String) resposta.get("@odata.nextLink");
        }

        return resultado;
    }

    public GraphMessageResponse consultarMensagemPorId(String idEmailOutlook) {

        String token = authService.obterToken();

        String mailboxEncoded = UriUtils.encodePathSegment(
                mailbox,
                StandardCharsets.UTF_8
        );

        String messageIdEncoded = UriUtils.encodePathSegment(
                idEmailOutlook,
                StandardCharsets.UTF_8
        );

        String url = "https://graph.microsoft.com/v1.0/users/"
                + mailboxEncoded
                + "/messages/"
                + messageIdEncoded
                + "?$select=id,conversationId";

        return restClient.get()
                .uri(URI.create(url))
                .headers(headers -> headers.setBearerAuth(token))
                .retrieve()
                .body(GraphMessageResponse.class);
    }

    public List<GraphMessageResponse> consultarRespostasEnviadas(String conversationId) {

        String token = authService.obterToken();

        String mailboxEncoded = UriUtils.encodePathSegment(
                mailbox,
                StandardCharsets.UTF_8
        );

        String filtro = URLEncoder.encode(
                "conversationId eq '" + conversationId + "'",
                StandardCharsets.UTF_8
        ).replace("+", "%20");

        String url = "https://graph.microsoft.com/v1.0/users/"
                + mailboxEncoded
                + "/mailFolders/sentitems/messages"
                + "?$select=id,subject,conversationId,sentDateTime,body"
                + "&$filter=" + filtro
                + "&$top=100";

        List<GraphMessageResponse> resultado = new ArrayList<>();

        String proximaUrl = url;

        while (proximaUrl != null) {

            Map<String, Object> resposta = restClient.get()
                    .uri(URI.create(proximaUrl))
                    .headers(headers -> headers.setBearerAuth(token))
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            List<Map<String, Object>> mensagens =
                    (List<Map<String, Object>>) resposta.get("value");

            ObjectMapper mapper = new ObjectMapper();

            if (mensagens != null) {
                mensagens.stream()
                        .map(mensagem -> mapper.convertValue(
                                mensagem,
                                GraphMessageResponse.class
                        ))
                        .forEach(resultado::add);
            }

            proximaUrl = (String) resposta.get("@odata.nextLink");
        }

        return resultado;
    }
}
