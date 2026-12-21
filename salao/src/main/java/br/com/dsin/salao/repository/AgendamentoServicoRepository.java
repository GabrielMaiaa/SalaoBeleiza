package br.com.dsin.salao.repository;

import java.math.BigDecimal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.dsin.salao.model.AgendamentoServico;
import br.com.dsin.salao.model.enums.StatusAgendamento;

public interface AgendamentoServicoRepository extends JpaRepository<AgendamentoServico, Long>{

	@Query("select coalesce(sum(a.valor), 0) from AgendamentoServico a where a.agendamento.status = :status")
	BigDecimal somarValorPorStatusAgendamento(StatusAgendamento status);
}
