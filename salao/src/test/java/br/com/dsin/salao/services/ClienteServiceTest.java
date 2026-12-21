package br.com.dsin.salao.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import br.com.dsin.salao.dto.ClienteDTO;
import br.com.dsin.salao.model.Cliente;
import br.com.dsin.salao.model.enums.PerfilUsuario;
import br.com.dsin.salao.repository.ClienteRepository;
import br.com.dsin.salao.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock ClienteRepository repositorio;         
    @Mock UsuarioRepository usuarioRepositorio;   
    @Mock PasswordEncoder encoder;

    @InjectMocks ClienteService service;

    // AJUSTAR: ordem e quantidade de campos do seu ClienteDTO
    private ClienteDTO dadosValidos() {
        return new ClienteDTO("Maria Silva", "maria@email.com", "11999999999", "senha123");
    }

    @Test
    void deveCadastrarClienteComSenhaCriptografada() {
        ClienteDTO dados = dadosValidos();
        when(usuarioRepositorio.existsByEmailIgnoreCase("maria@email.com")).thenReturn(false);
        when(encoder.encode("senha123")).thenReturn("HASH");
        when(repositorio.save(any(Cliente.class))).thenAnswer(i -> i.getArgument(0));

        Cliente salvo = service.cadastrar(dados);

        ArgumentCaptor<Cliente> captor = ArgumentCaptor.forClass(Cliente.class);
        verify(repositorio).save(captor.capture());
        var usuario = captor.getValue().getUsuario();

        assertEquals("Maria Silva", usuario.getNome());
        assertEquals("maria@email.com", usuario.getEmail());
        assertEquals("HASH", usuario.getSenha());           // nunca a senha pura
        assertEquals(PerfilUsuario.CLIENTE, usuario.getPerfil());
        assertTrue(usuario.getAtivo());
        assertNotNull(salvo);
    }

    @Test
    void naoDeveCadastrarComSenhaCurta() {
        ClienteDTO dados = new ClienteDTO("Maria Silva", "maria@email.com", "11999999999", "123");

        var ex = assertThrows(IllegalArgumentException.class, () -> service.cadastrar(dados));

        assertEquals("A senha deve ter ao menos 6 caracteres.", ex.getMessage());
        verify(repositorio, never()).save(any());
    }

    @Test
    void naoDeveCadastrarComSenhaNula() {
        ClienteDTO dados = new ClienteDTO("Maria Silva", "maria@email.com", "11999999999", null);

        assertThrows(IllegalArgumentException.class, () -> service.cadastrar(dados));
        verify(repositorio, never()).save(any());
    }

    @Test
    void naoDeveCadastrarComEmailDuplicado() {
        when(usuarioRepositorio.existsByEmailIgnoreCase("maria@email.com")).thenReturn(true);

        var ex = assertThrows(IllegalArgumentException.class, () -> service.cadastrar(dadosValidos()));

        assertEquals("Já existe um usuário com esse e-mail.", ex.getMessage());
        verify(repositorio, never()).save(any());
        verify(encoder, never()).encode(any());
    }

    @Test
    void deveBuscarClientePorId() {
        Cliente cliente = new Cliente();
        when(repositorio.findById(1L)).thenReturn(Optional.of(cliente));

        assertSame(cliente, service.buscarPorId(1L));
    }

    @Test
    void deveLancarErroQuandoClienteNaoExiste() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.buscarPorId(99L));
    }
}
