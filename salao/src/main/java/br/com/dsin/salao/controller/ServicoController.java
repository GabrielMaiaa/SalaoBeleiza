package br.com.dsin.salao.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.dsin.salao.model.Servico;
import br.com.dsin.salao.services.ServicoService;

@RestController
@RequestMapping("/servicos")
public class ServicoController {
	
	@Autowired
	private ServicoService service;
	
	@GetMapping
	public List<Servico> obterServicos(){
		return service.listarTodos();
	}
	
	@GetMapping("/ativos")
	public List<Servico> obterServicosAtivos(){
		return service.listarAtivos();
	}
	
	@GetMapping("/{id}")
	public Servico obterServicoPorId(@PathVariable Long id) {
		return service.buscarPorId(id);
	}

	@PostMapping
	public ResponseEntity<Servico> cadastrar(@RequestBody Servico servico){
		Servico criado = service.cadastrar(servico);
		return ResponseEntity.status(HttpStatus.CREATED).body(criado);
	}
	
	@PutMapping("/{id}")
	public Servico atualizar(@PathVariable Long id, @RequestBody Servico dados) {
		return service.atualizar(id, dados);
	}

    @PatchMapping("/{id}/ativar")
    public Servico ativar(@PathVariable Long id) {
        return service.ativar(id);
    }

    @PatchMapping("/{id}/desativar")
    public Servico desativar(@PathVariable Long id) {
        return service.desativar(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
    	service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
