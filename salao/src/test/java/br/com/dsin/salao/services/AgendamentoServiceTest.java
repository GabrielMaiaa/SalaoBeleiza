package br.com.dsin.salao.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.dsin.salao.dto.AgendamentoDTO;
import br.com.dsin.salao.model.Agendamento;
import br.com.dsin.salao.model.Cliente;
import br.com.dsin.salao.model.Servico;
import br.com.dsin.salao.model.enums.StatusAgendamento;
import br.com.dsin.salao.repository.AgendamentoRepository;

@ExtendWith(MockitoExtension.class)
class AgendamentoServiceTest {

    @Mock AgendamentoRepository repositorio;
    @Mock ClienteService clienteService;
    @Mock ServicoService servicoService;
    @InjectMocks AgendamentoService service;

    @Test
    void deveCriarAgendamentoComSucesso() {
        Cliente cliente = new Cliente();
        Servico servico = new Servico();
        servico.setNome("Corte");
        servico.setValor(new BigDecimal("50"));
        servico.setAtivo(true);

        LocalDateTime data = LocalDateTime.now().plusDays(1);
        AgendamentoDTO dto = new AgendamentoDTO(1L, data, null, List.of(10L));

        when(repositorio.existsByDataHoraAndStatusNot(data, StatusAgendamento.CANCELADO)).thenReturn(false);
        when(clienteService.buscarPorId(1L)).thenReturn(cliente);
        when(servicoService.buscarPorId(10L)).thenReturn(servico);
        when(repositorio.save(any(Agendamento.class))).thenAnswer(i -> i.getArgument(0));

        Agendamento resultado = service.criar(dto);

        assertEquals(StatusAgendamento.PENDENTE, resultado.getStatus());
        verify(repositorio).save(any(Agendamento.class));
    }

    @Test
    void naoDeveAgendarNoPassado() {
        AgendamentoDTO dto = new AgendamentoDTO(1L, LocalDateTime.now().minusDays(1), null, List.of(10L));

        assertThrows(IllegalArgumentException.class, () -> service.criar(dto));
        verify(repositorio, never()).save(any());
    }

    @Test
    void naoDeveAgendarHorarioOcupado() {
        LocalDateTime data = LocalDateTime.now().plusDays(1);
        AgendamentoDTO dto = new AgendamentoDTO(1L, data, null, List.of(10L));
        when(repositorio.existsByDataHoraAndStatusNot(data, StatusAgendamento.CANCELADO)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> service.criar(dto));
    }

    @Test
    void naoDeveAgendarServicoDesativado() {
        Servico servico = new Servico();
        servico.setNome("Escova");
        servico.setAtivo(false);

        LocalDateTime data = LocalDateTime.now().plusDays(1);
        AgendamentoDTO dto = new AgendamentoDTO(1L, data, null, List.of(10L));
        when(clienteService.buscarPorId(1L)).thenReturn(new Cliente());
        when(servicoService.buscarPorId(10L)).thenReturn(servico);

        assertThrows(IllegalArgumentException.class, () -> service.criar(dto));
    }
}