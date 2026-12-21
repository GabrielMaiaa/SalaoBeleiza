package br.com.dsin.salao.dto;

import java.time.LocalDateTime;
import java.util.List;

public record AgendamentoRequest(Long idCliente, LocalDateTime dataHora, String observacao, List<Long> idsServicos) {
}
