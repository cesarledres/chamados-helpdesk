package br.com.chamados.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record EncerramentoRequest(
        @NotNull LocalDateTime dataEncerramento,
        String descricaoResolucao
) {}
