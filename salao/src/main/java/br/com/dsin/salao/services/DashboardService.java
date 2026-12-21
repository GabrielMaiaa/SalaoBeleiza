package br.com.dsin.salao.services;

import java.util.EnumMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.dsin.salao.dto.HistoricoDTO;
import br.com.dsin.salao.model.enums.StatusAgendamento;
import br.com.dsin.salao.repository.AgendamentoRepository;
import br.com.dsin.salao.repository.AgendamentoServicoRepository;
import br.com.dsin.salao.repository.ClienteRepository;
import br.com.dsin.salao.repository.ServicoRepository;

@Service
public class DashboardService {

	@Autowired
	private ClienteRepository clienteRepo;

	@Autowired
	private ServicoRepository servicoRepo;

	@Autowired
	private AgendamentoRepository agendamentoRepo;

	@Autowired
	private AgendamentoServicoRepository itemRepo;

	@Transactional(readOnly = true)
	public HistoricoDTO resumo() {
		Map<StatusAgendamento, Long> porStatus = new EnumMap<>(StatusAgendamento.class);
		for (StatusAgendamento s : StatusAgendamento.values()) {
			porStatus.put(s, agendamentoRepo.countByStatus(s));
		}
		Map<String, Long> porStatusTexto = porStatus.entrySet().stream()
				.collect(Collectors.toMap(e -> e.getKey().name(), Map.Entry::getValue));

		return new HistoricoDTO(
				clienteRepo.count(),
				servicoRepo.findByAtivoTrue().size(),
				agendamentoRepo.count(),
				porStatusTexto,
				itemRepo.somarValorPorStatusAgendamento(StatusAgendamento.CONCLUIDO));
	}
}
