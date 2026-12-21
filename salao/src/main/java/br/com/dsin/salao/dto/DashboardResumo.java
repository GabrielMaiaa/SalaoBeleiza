package br.com.dsin.salao.dto;

import java.math.BigDecimal;
import java.util.Map;

public record DashboardResumo(
		long totalClientes,
		long totalServicosAtivos,
		long totalAgendamentos,
		Map<String, Long> agendamentosPorStatus,
		BigDecimal receitaConcluida) {
}
