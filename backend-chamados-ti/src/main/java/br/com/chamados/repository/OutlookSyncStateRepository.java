
package br.com.chamados.repository;

import br.com.chamados.model.OutlookSyncState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OutlookSyncStateRepository
        extends JpaRepository<OutlookSyncState, Long> {

    Optional<OutlookSyncState> findByChave(String chave);
}
