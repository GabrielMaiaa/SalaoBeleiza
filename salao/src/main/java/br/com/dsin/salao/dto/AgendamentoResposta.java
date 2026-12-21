package br.com.dsin.salao.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import br.com.dsin.salao.model.Agendamento;
import br.com.dsin.salao.model.enums.StatusAgendamento;
import br.com.dsin.salao.model.enums.StatusServico;

public record AgendamentoResposta(
        Long id,
        Long clienteId,
        String clienteNome,
        LocalDateTime dataHora,
        String observacao,
        StatusAgendamento status,
        List<ItemResposta> servicos
) {
    public record ItemResposta(Long servicoId, String servicoNome, BigDecimal valor, StatusServico status) {}

    public static AgendamentoResposta de(Agendamento a) {
        return new AgendamentoResposta(
                a.getIdAgendamento(),
                a.getCliente().getIdCliente(),
                a.getCliente().getUsuario().getNome(),
                a.getDataHora(),
                a.getObservacao(),
                a.getStatus(),
                a.getServicos().stream()
                        .map(i -> new ItemResposta(
                                i.getServico().getIdServico(),
                                i.getServico().getNome(),
                                i.getValor(),
                                i.getStatus()))
                        .toList()
        );
    }
}
