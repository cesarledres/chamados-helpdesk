package br.com.chamados.repository;

import br.com.chamados.model.Chamado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChamadoRepository extends JpaRepository<Chamado, Long> {
    boolean existsByIdEmailOutlook(String idEmailOutlook);

    List<Chamado> findByDataEncerramentoIsNullAndIdEmailOutlookIsNotNull();
}
