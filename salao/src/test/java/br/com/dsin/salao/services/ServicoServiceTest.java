package br.com.dsin.salao.services;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import br.com.dsin.salao.model.Servico;
import br.com.dsin.salao.repository.ServicoRepository;
import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
class ServicoServiceTest {

    @Mock
    ServicoRepository repositorio;

    @InjectMocks
    ServicoService service;

    private Servico servicoValido() {
        Servico s = new Servico();
        s.setNome("Corte");
        s.setDescricao("Corte feminino");
        s.setValor(new BigDecimal("50.00"));
        s.setDuracaoMinutos(30);
        return s;
    }


    @Test
    void deveCadastrarServicoAtivoPorPadrao() {
        Servico servico = servicoValido();
        servico.setIdServico(99L); 
        when(repositorio.existsByNomeIgnoreCase("Corte")).thenReturn(false);
        when(repositorio.save(any(Servico.class))).thenAnswer(i -> i.getArgument(0));

        Servico salvo = service.cadastrar(servico);

        assertNull(salvo.getIdServico());
        assertTrue(salvo.getAtivo());
        verify(repositorio).save(servico);
    }

    @Test
    void deveManterAtivoFalseInformadoNoCadastro() {
        Servico servico = servicoValido();
        servico.setAtivo(false);
        when(repositorio.existsByNomeIgnoreCase("Corte")).thenReturn(false);
        when(repositorio.save(any(Servico.class))).thenAnswer(i -> i.getArgument(0));

        Servico salvo = service.cadastrar(servico);

        assertFalse(salvo.getAtivo());
    }

    @Test
    void naoDeveCadastrarComNomeDuplicado() {
        when(repositorio.existsByNomeIgnoreCase("Corte")).thenReturn(true);

        var ex = assertThrows(IllegalArgumentException.class,
                () -> service.cadastrar(servicoValido()));

        assertEquals("Já existe um serviço com esse nome.", ex.getMessage());
        verify(repositorio, never()).save(any());
    }

    @Test
    void naoDeveCadastrarSemNome() {
        Servico servico = servicoValido();
        servico.setNome("  ");

        var ex = assertThrows(IllegalArgumentException.class, () -> service.cadastrar(servico));

        assertEquals("O nome é obrigatório.", ex.getMessage());
        verify(repositorio, never()).save(any());
    }

    @Test
    void naoDeveCadastrarComValorNegativo() {
        Servico servico = servicoValido();
        servico.setValor(new BigDecimal("-1"));

        var ex = assertThrows(IllegalArgumentException.class, () -> service.cadastrar(servico));

        assertEquals("O valor deve ser maior ou igual a zero.", ex.getMessage());
    }

    @Test
    void naoDeveCadastrarSemValor() {
        Servico servico = servicoValido();
        servico.setValor(null);

        assertThrows(IllegalArgumentException.class, () -> service.cadastrar(servico));
    }

    @Test
    void devePermitirValorZero() {
        Servico servico = servicoValido();
        servico.setValor(BigDecimal.ZERO);
        when(repositorio.existsByNomeIgnoreCase("Corte")).thenReturn(false);
        when(repositorio.save(any(Servico.class))).thenAnswer(i -> i.getArgument(0));

        assertDoesNotThrow(() -> service.cadastrar(servico));
    }

    @Test
    void naoDeveCadastrarComDuracaoZero() {
        Servico servico = servicoValido();
        servico.setDuracaoMinutos(0);

        var ex = assertThrows(IllegalArgumentException.class, () -> service.cadastrar(servico));

        assertEquals("A duração deve ser maior que zero.", ex.getMessage());
    }

    @Test
    void naoDeveCadastrarSemDuracao() {
        Servico servico = servicoValido();
        servico.setDuracaoMinutos(null);

        assertThrows(IllegalArgumentException.class, () -> service.cadastrar(servico));
    }

    @Test
    void deveListarTodos() {
        List<Servico> lista = List.of(new Servico(), new Servico());
        when(repositorio.findAll()).thenReturn(lista);

        assertEquals(2, service.listarTodos().size());
    }

    @Test
    void deveListarSomenteAtivos() {
        List<Servico> lista = List.of(new Servico());
        when(repositorio.findByAtivoTrue()).thenReturn(lista);

        assertSame(lista, service.listarAtivos());
    }

    @Test
    void deveBuscarPorId() {
        Servico servico = new Servico();
        when(repositorio.findById(1L)).thenReturn(Optional.of(servico));

        assertSame(servico, service.buscarPorId(1L));
    }

    @Test
    void deveLancarErroQuandoServicoNaoExiste() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        var ex = assertThrows(EntityNotFoundException.class, () -> service.buscarPorId(99L));

        assertEquals("Serviço não encontrado com o id 99", ex.getMessage());
    }

    @Test
    void deveAtualizarServico() {
        Servico existente = servicoValido();
        existente.setAtivo(true);
        when(repositorio.findById(1L)).thenReturn(Optional.of(existente));
        when(repositorio.existsByNomeIgnoreCaseAndIdServicoNot("Escova", 1L)).thenReturn(false);
        when(repositorio.save(any(Servico.class))).thenAnswer(i -> i.getArgument(0));

        Servico dados = new Servico();
        dados.setNome("Escova");
        dados.setDescricao("Escova modelada");
        dados.setValor(new BigDecimal("70.00"));
        dados.setDuracaoMinutos(45);

        Servico atualizado = service.atualizar(1L, dados);

        assertEquals("Escova", atualizado.getNome());
        assertEquals("Escova modelada", atualizado.getDescricao());
        assertEquals(new BigDecimal("70.00"), atualizado.getValor());
        assertEquals(45, atualizado.getDuracaoMinutos());
        assertTrue(atualizado.getAtivo()); // dados.getAtivo() era null, então não muda
    }

    @Test
    void deveAtualizarStatusQuandoInformado() {
        Servico existente = servicoValido();
        existente.setAtivo(true);
        when(repositorio.findById(1L)).thenReturn(Optional.of(existente));
        when(repositorio.existsByNomeIgnoreCaseAndIdServicoNot(anyString(), anyLong())).thenReturn(false);
        when(repositorio.save(any(Servico.class))).thenAnswer(i -> i.getArgument(0));

        Servico dados = servicoValido();
        dados.setAtivo(false);

        assertFalse(service.atualizar(1L, dados).getAtivo());
    }

    @Test
    void naoDeveAtualizarComNomeDeOutroServico() {
        when(repositorio.findById(1L)).thenReturn(Optional.of(servicoValido()));
        when(repositorio.existsByNomeIgnoreCaseAndIdServicoNot("Corte", 1L)).thenReturn(true);

        var ex = assertThrows(IllegalArgumentException.class,
                () -> service.atualizar(1L, servicoValido()));

        assertEquals("Já existe outro serviço com esse nome.", ex.getMessage());
        verify(repositorio, never()).save(any());
    }

    @Test
    void naoDeveAtualizarServicoInexistente() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> service.atualizar(99L, servicoValido()));
        verify(repositorio, never()).save(any());
    }

    @Test
    void naoDeveAtualizarComDadosInvalidos() {
        when(repositorio.findById(1L)).thenReturn(Optional.of(servicoValido()));
        Servico dados = servicoValido();
        dados.setNome(null);

        assertThrows(IllegalArgumentException.class, () -> service.atualizar(1L, dados));
        verify(repositorio, never()).save(any());
    }

    @Test
    void deveAtivarServico() {
        Servico servico = servicoValido();
        servico.setAtivo(false);
        when(repositorio.findById(1L)).thenReturn(Optional.of(servico));
        when(repositorio.save(any(Servico.class))).thenAnswer(i -> i.getArgument(0));

        assertTrue(service.ativar(1L).getAtivo());
    }

    @Test
    void deveDesativarServico() {
        Servico servico = servicoValido();
        servico.setAtivo(true);
        when(repositorio.findById(1L)).thenReturn(Optional.of(servico));
        when(repositorio.save(any(Servico.class))).thenAnswer(i -> i.getArgument(0));

        assertFalse(service.desativar(1L).getAtivo());
    }

    @Test
    void deveDeletarServicoSemVinculos() {
        Servico servico = servicoValido();
        when(repositorio.findById(1L)).thenReturn(Optional.of(servico));

        service.deletar(1L);

        verify(repositorio).delete(servico);
        verify(repositorio).flush();
    }

    @Test
    void naoDeveDeletarServicoVinculadoAAgendamentos() {
        Servico servico = servicoValido();
        when(repositorio.findById(1L)).thenReturn(Optional.of(servico));
        doThrow(new DataIntegrityViolationException("FK")).when(repositorio).flush();

        var ex = assertThrows(IllegalStateException.class, () -> service.deletar(1L));

        assertTrue(ex.getMessage().contains("vinculado a agendamentos"));
    }

    @Test
    void naoDeveDeletarServicoInexistente() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.deletar(99L));
        verify(repositorio, never()).delete(any(Servico.class));
    }
}