
package br.com.chamados.integration.microsoft.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GraphMessageResponse(
        String id,
        String subject,
        String conversationId,
        String receivedDateTime,
        String sentDateTime,
        GraphBody body
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GraphBody(
            String contentType,
            String content
    ) {}
}
