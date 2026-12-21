package br.com.dsin.salao.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.dsin.salao.model.Agendamento;
import br.com.dsin.salao.model.enums.StatusAgendamento;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long>{
	List<Agendamento> findByClienteIdCliente(Long idCliente);

	List<Agendamento> findByStatus(StatusAgendamento status);

	long countByStatus(StatusAgendamento status);

	// Evita dois agendamentos no mesmo horário (ignora os cancelados)
	boolean existsByDataHoraAndStatusNot(LocalDateTime dataHora, StatusAgendamento status);
}
