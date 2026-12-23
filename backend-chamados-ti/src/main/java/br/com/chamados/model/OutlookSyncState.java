
package br.com.chamados.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "outlook_sync_state")
public class OutlookSyncState {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String chave;

    @Column(nullable = false)
    private Instant ultimaSincronizacao;

    public OutlookSyncState() {
    }

    public Long getId() {
        return id;
    }

    public String getChave() {
        return chave;
    }

    public void setChave(String chave) {
        this.chave = chave;
    }

    public Instant getUltimaSincronizacao() {
        return ultimaSincronizacao;
    }

    public void setUltimaSincronizacao(Instant ultimaSincronizacao) {
        this.ultimaSincronizacao = ultimaSincronizacao;
    }
}
