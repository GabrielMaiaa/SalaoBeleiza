package br.com.dsin.salao.dto;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AgendamentoDTO(
		@NotNull(message = "O cliente é obrigatório.") Long idCliente, 
		@NotNull @Future(message = "Informe uma data e hora futuras.") LocalDateTime dataHora, 
		@Size(max = 255) String observacao, 
		@NotEmpty(message = "Selecione ao menos um serviço.")List<Long> idsServicos) {
}
