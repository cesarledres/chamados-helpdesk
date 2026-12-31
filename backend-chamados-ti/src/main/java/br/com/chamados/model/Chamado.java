package br.com.chamados.model;

import br.com.chamados.model.enums.NivelUrgencia;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
public class Chamado {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String idEmailOutlook;

    @NotBlank
    @Size(max = 120)
    @Column(nullable = false, length = 120)
    private String nomePessoa;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String setorPessoa;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private NivelUrgencia nivelUrgencia;

    @NotBlank
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String tipoProblema;

    @NotNull
    @Column(nullable = false)
    private LocalDateTime dataEnvio;

    private LocalDateTime dataEncerramento;

    @Column(length = 3000)
    private String descricaoResolucao;

    public Chamado() {}
}
