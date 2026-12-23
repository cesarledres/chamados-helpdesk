package br.com.chamados.service;

import br.com.chamados.dto.EncerramentoRequest;
import br.com.chamados.model.Chamado;
import br.com.chamados.repository.ChamadoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChamadoService {
    private final ChamadoRepository repository;

    public ChamadoService(ChamadoRepository repository) {
        this.repository = repository;
    }

    public List<Chamado> listarTodos() {
        return repository.findAll();
    }

    public Chamado buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Chamado não encontrado: " + id));
    }

    public Chamado criar(Chamado chamado) {
        chamado.setId(null);
        if (chamado.getDataEnvio() == null) chamado.setDataEnvio(LocalDateTime.now());
        if (chamado.getDataEncerramento() != null &&
                chamado.getDataEncerramento().isBefore(chamado.getDataEnvio())) {
            throw new IllegalArgumentException("A data de encerramento não pode ser anterior à data de envio.");
        }
        return repository.save(chamado);
    }

    public Chamado atualizar(Long id, Chamado dados) {
        Chamado existente = buscarPorId(id);
        existente.setNomePessoa(dados.getNomePessoa());
        existente.setSetorPessoa(dados.getSetorPessoa());
        existente.setNivelUrgencia(dados.getNivelUrgencia());
        existente.setTipoProblema(dados.getTipoProblema());
        existente.setDataEnvio(dados.getDataEnvio());
        existente.setDataEncerramento(dados.getDataEncerramento());
        existente.setDescricaoResolucao(dados.getDescricaoResolucao());
        if (existente.getDataEncerramento() != null &&
                existente.getDataEncerramento().isBefore(existente.getDataEnvio())) {
            throw new IllegalArgumentException("A data de encerramento não pode ser anterior à data de envio.");
        }
        return repository.save(existente);
    }

    @Transactional
    public Chamado encerrar(Long id, EncerramentoRequest request) {
        Chamado chamado = buscarPorId(id);
        if (chamado.getDataEncerramento() != null) {
            throw new IllegalArgumentException("Este chamado já está encerrado.");
        }
        if (request.dataEncerramento().isBefore(chamado.getDataEnvio())) {
            throw new IllegalArgumentException("A data de encerramento não pode ser anterior à data de envio.");
        }
        chamado.setDataEncerramento(request.dataEncerramento());
        chamado.setDescricaoResolucao(request.descricaoResolucao());
        return repository.save(chamado);
    }

    public void excluir(Long id) {
        Chamado chamado = buscarPorId(id);
        repository.delete(chamado);
    }

    @Transactional
    public Chamado encerrarAutomaticamente(
            Long id,
            LocalDateTime dataEncerramento,
            String descricaoResolucao
    ) {
        Chamado chamado = buscarPorId(id);

        if (chamado.getDataEncerramento() != null) {
            return chamado;
        }

        if (dataEncerramento.isBefore(chamado.getDataEnvio())) {
            throw new IllegalArgumentException(
                    "A data de encerramento não pode ser anterior à data de envio."
            );
        }

        chamado.setDataEncerramento(dataEncerramento);
        chamado.setDescricaoResolucao(descricaoResolucao);

        return repository.save(chamado);
    }
}
