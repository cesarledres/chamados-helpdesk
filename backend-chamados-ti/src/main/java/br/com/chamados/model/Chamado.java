package br.com.chamados.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "chamados")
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

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNomePessoa() { return nomePessoa; }
    public void setNomePessoa(String nomePessoa) { this.nomePessoa = nomePessoa; }
    public String getSetorPessoa() { return setorPessoa; }
    public void setSetorPessoa(String setorPessoa) { this.setorPessoa = setorPessoa; }
    public NivelUrgencia getNivelUrgencia() { return nivelUrgencia; }
    public void setNivelUrgencia(NivelUrgencia nivelUrgencia) { this.nivelUrgencia = nivelUrgencia; }
    public String getTipoProblema() { return tipoProblema; }
    public void setTipoProblema(String tipoProblema) { this.tipoProblema = tipoProblema; }
    public LocalDateTime getDataEnvio() { return dataEnvio; }
    public void setDataEnvio(LocalDateTime dataEnvio) { this.dataEnvio = dataEnvio; }
    public LocalDateTime getDataEncerramento() { return dataEncerramento; }
    public void setDataEncerramento(LocalDateTime dataEncerramento) { this.dataEncerramento = dataEncerramento; }
    public String getDescricaoResolucao() { return descricaoResolucao; }
    public void setDescricaoResolucao(String descricaoResolucao) { this.descricaoResolucao = descricaoResolucao; }
    public String getIdEmailOutlook() {
        return idEmailOutlook;
    }

    public void setIdEmailOutlook(String idEmailOutlook) {
        this.idEmailOutlook = idEmailOutlook;
    }
}
