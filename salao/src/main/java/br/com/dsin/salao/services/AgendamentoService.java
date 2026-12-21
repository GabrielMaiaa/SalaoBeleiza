package br.com.dsin.salao.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import br.com.dsin.salao.dto.AgendamentoDTO;
import br.com.dsin.salao.model.Agendamento;
import br.com.dsin.salao.model.AgendamentoServico;
import br.com.dsin.salao.model.Cliente;
import br.com.dsin.salao.model.Servico;
import br.com.dsin.salao.model.enums.StatusAgendamento;
import br.com.dsin.salao.model.enums.StatusServico;
import br.com.dsin.salao.repository.AgendamentoRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;

@Service
public class AgendamentoService {
	@Autowired
	private AgendamentoRepository repositorio;

	@Autowired
	private ClienteService clienteService;

	@Autowired
	private ServicoService servicoService;

	@Transactional
	public Agendamento criar(@Valid @RequestBody AgendamentoDTO dados) {
		if (dados.idCliente() == null) {
			throw new IllegalArgumentException("O cliente é obrigatório.");
		}
		if (dados.dataHora() == null || dados.dataHora().isBefore(LocalDateTime.now())) {
			throw new IllegalArgumentException("Informe uma data e hora futuras.");
		}
		if (dados.idsServicos() == null || dados.idsServicos().isEmpty()) {
			throw new IllegalArgumentException("Selecione ao menos um serviço.");
		}
		if (repositorio.existsByDataHoraAndStatusNot(dados.dataHora(), StatusAgendamento.CANCELADO)) {
			throw new IllegalStateException("Já existe um agendamento nesse horário.");
		}

		Cliente cliente = clienteService.buscarPorId(dados.idCliente());

		Agendamento agendamento = new Agendamento();
		agendamento.setCliente(cliente);
		agendamento.setDataHora(dados.dataHora());
		agendamento.setObservacao(dados.observacao());
		agendamento.setStatus(StatusAgendamento.PENDENTE);

		for (Long idServico : dados.idsServicos()) {
			Servico servico = servicoService.buscarPorId(idServico);
			if (!Boolean.TRUE.equals(servico.getAtivo())) {
				throw new IllegalArgumentException("O serviço '" + servico.getNome() + "' está desativado.");
			}
			AgendamentoServico item = new AgendamentoServico();
			item.setServico(servico);
			item.setValor(servico.getValor());
			item.setStatus(StatusServico.PENDENTE);
			agendamento.adicionarServico(item);
		}

		return repositorio.save(agendamento);
	}

	@Transactional(readOnly = true)
	public List<Agendamento> listarTodos() {
		return repositorio.findAll();
	}

	@Transactional(readOnly = true)
	public List<Agendamento> listarPorCliente(Long idCliente) {
		return repositorio.findByClienteIdCliente(idCliente);
	}

	@Transactional(readOnly = true)
	public List<Agendamento> listarPorStatus(StatusAgendamento status) {
		return repositorio.findByStatus(status);
	}

	@Transactional(readOnly = true)
	public Agendamento buscarPorId(Long id) {
		return repositorio.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Agendamento não encontrado com o id " + id));
	}

	@Transactional
	public Agendamento confirmar(Long id) {
		Agendamento a = buscarPorId(id);
		if (a.getStatus() != StatusAgendamento.PENDENTE) {
			throw new IllegalStateException("Só é possível confirmar agendamentos pendentes.");
		}
		a.setStatus(StatusAgendamento.CONFIRMADO);
		return repositorio.save(a);
	}

	@Transactional
	public Agendamento concluir(Long id) {
		Agendamento a = buscarPorId(id);
		if (a.getStatus() != StatusAgendamento.CONFIRMADO) {
			throw new IllegalStateException("Só é possível concluir agendamentos confirmados.");
		}
		a.setStatus(StatusAgendamento.CONCLUIDO);
		a.getServicos().forEach(s -> s.setStatus(StatusServico.CONCLUIDO));
		return repositorio.save(a);
	}

	@Transactional
	public Agendamento cancelar(Long id) {
		Agendamento a = buscarPorId(id);
		if (a.getStatus() == StatusAgendamento.CONCLUIDO || a.getStatus() == StatusAgendamento.CANCELADO) {
			throw new IllegalStateException("Esse agendamento não pode mais ser cancelado.");
		}
		a.setStatus(StatusAgendamento.CANCELADO);
		a.getServicos().forEach(s -> s.setStatus(StatusServico.CANCELADO));
		return repositorio.save(a);
	}
}
