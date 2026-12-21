package br.com.dsin.salao.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.dsin.salao.dto.ClienteDTO;
import br.com.dsin.salao.model.Agendamento;
import br.com.dsin.salao.model.Cliente;
import br.com.dsin.salao.services.AgendamentoService;
import br.com.dsin.salao.services.ClienteService;

@RestController
@RequestMapping("/clientes")
public class ClienteController {
	@Autowired
	private ClienteService service;

	@Autowired
	private AgendamentoService agendamentoService;

	@GetMapping
	public List<Cliente> listar() {
		return service.listarTodos();
	}

	@GetMapping("/{id}")
	public Cliente buscar(@PathVariable Long id) {
		return service.buscarPorId(id);
	}

	@GetMapping("/usuario/{idUsuario}")
	public Cliente buscarPorUsuario(@PathVariable Long idUsuario) {
		return service.buscarPorUsuario(idUsuario);
	}

	@GetMapping("/{id}/agendamentos")
	public List<Agendamento> agendamentosDoCliente(@PathVariable Long id) {
		return agendamentoService.listarPorCliente(id);
	}

	@PostMapping
	public ResponseEntity<Cliente> cadastrar(@RequestBody ClienteDTO dados) {
		return ResponseEntity.status(HttpStatus.CREATED).body(service.cadastrar(dados));
	}

	@PutMapping("/{id}")
	public Cliente atualizar(@PathVariable Long id, @RequestBody ClienteDTO dados) {
		return service.atualizar(id, dados);
	}

	@PatchMapping("/{id}/desativar")
	public Cliente desativar(@PathVariable Long id) {
		return service.desativar(id);
	}
}
