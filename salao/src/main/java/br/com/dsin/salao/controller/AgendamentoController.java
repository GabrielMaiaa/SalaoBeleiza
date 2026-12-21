package br.com.dsin.salao.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.dsin.salao.dto.AgendamentoDTO;
import br.com.dsin.salao.dto.AgendamentoResposta;
import br.com.dsin.salao.model.Agendamento;
import br.com.dsin.salao.model.enums.StatusAgendamento;
import br.com.dsin.salao.services.AgendamentoService;

@RestController
@RequestMapping("/agendamentos")
public class AgendamentoController {

	@Autowired
	private AgendamentoService service;

	@GetMapping
	public List<Agendamento> listar(@RequestParam(required = false) StatusAgendamento status) {
		return status == null ? service.listarTodos() : service.listarPorStatus(status);
	}

	@GetMapping("/{id}")
	public Agendamento buscar(@PathVariable Long id) {
		return service.buscarPorId(id);
	}

	@PostMapping
	public AgendamentoResposta criar(@RequestBody AgendamentoDTO dados) {
		return AgendamentoResposta.de(service.criar(dados));
	}

	@PatchMapping("/{id}/confirmar")
	public Agendamento confirmar(@PathVariable Long id) {
		return service.confirmar(id);
	}

	@PatchMapping("/{id}/concluir")
	public Agendamento concluir(@PathVariable Long id) {
		return service.concluir(id);
	}

	@PatchMapping("/{id}/cancelar")
	public Agendamento cancelar(@PathVariable Long id) {
		return service.cancelar(id);
	}
}
