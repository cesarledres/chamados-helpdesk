package br.com.chamados.integration.microsoft;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class MicrosoftAuthService {
    @Value("${microsoft.tenant-id}")
    private String tenantId;

    @Value("${microsoft.client-id}")
    private String clientId;

    @Value("${microsoft.client-secret}")
    private String clientSecret;

    private final RestClient restClient = RestClient.create();

    public String obterToken() {

        Map<String, String> resposta = restClient.post()
                .uri("https://login.microsoftonline.com/"
                        + tenantId + "/oauth2/v2.0/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body("client_id=" + clientId
                        + "&client_secret=" + clientSecret
                        + "&scope=https%3A%2F%2Fgraph.microsoft.com%2F.default"
                        + "&grant_type=client_credentials")
                .retrieve()
                .body(Map.class);

        return resposta.get("access_token");
    }
}
