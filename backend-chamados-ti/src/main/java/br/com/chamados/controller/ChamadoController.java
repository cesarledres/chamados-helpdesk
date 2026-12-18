package br.com.chamados.controller;

import br.com.chamados.dto.EncerramentoRequest;
import br.com.chamados.model.Chamado;
import br.com.chamados.service.ChamadoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/")
@CrossOrigin(origins = {
        "https://chamados-helpdesk-ct.vercel.app/",
        "http://localhost:5173/"
})
public class ChamadoController {
    private final ChamadoService service;

    public ChamadoController(ChamadoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Chamado> listar() {
        return service.listarTodos();
    }

    @GetMapping("/{id}")
    public Chamado buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Chamado criar(@Valid @RequestBody Chamado chamado) {
        return service.criar(chamado);
    }

    @PutMapping("/{id}")
    public Chamado atualizar(@PathVariable Long id, @Valid @RequestBody Chamado chamado) {
        return service.atualizar(id, chamado);
    }

    @PatchMapping("/{id}/encerrar")
    public Chamado encerrar(@PathVariable Long id, @Valid @RequestBody EncerramentoRequest request) {
        return service.encerrar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}
