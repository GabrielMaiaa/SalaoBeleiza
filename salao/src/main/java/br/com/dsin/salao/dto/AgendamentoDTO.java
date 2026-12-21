package br.com.dsin.salao.dto;

import java.time.LocalDateTime;
import java.util.List;

public record AgendamentoDTO(Long idCliente, LocalDateTime dataHora, String observacao, List<Long> idsServicos) {
}
