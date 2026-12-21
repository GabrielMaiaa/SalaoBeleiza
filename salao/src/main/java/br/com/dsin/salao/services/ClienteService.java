package br.com.dsin.salao.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.dsin.salao.dto.ClienteDTO;
import br.com.dsin.salao.model.Cliente;
import br.com.dsin.salao.model.Usuario;
import br.com.dsin.salao.model.enums.PerfilUsuario;
import br.com.dsin.salao.repository.ClienteRepository;
import br.com.dsin.salao.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;

@Service
public class ClienteService {

	@Autowired 
	private ClienteRepository repositorio;
	@Autowired
	private UsuarioRepository usuarioRepositorio;

	@Autowired
	private PasswordEncoder encoder;

	@Transactional
	public Cliente cadastrar(ClienteDTO dados) {
		validar(dados);
		if (dados.senha() == null || dados.senha().length() < 6) {
			throw new IllegalArgumentException("A senha deve ter ao menos 6 caracteres.");
		}
		if (usuarioRepositorio.existsByEmailIgnoreCase(dados.email())) {
			throw new IllegalArgumentException("Já existe um usuário com esse e-mail.");
		}

		Usuario usuario = new Usuario();
		usuario.setNome(dados.nome());
		usuario.setEmail(dados.email());
		usuario.setTelefone(dados.telefone());
		usuario.setSenha(encoder.encode(dados.senha()));
		usuario.setPerfil(PerfilUsuario.CLIENTE);
		usuario.setAtivo(true);

		usuario = usuarioRepositorio.save(usuario);
		
		Cliente cliente = new Cliente();
		cliente.setUsuario(usuario);

		return repositorio.save(cliente);
	}

	@Transactional(readOnly = true)
	public List<Cliente> listarTodos() {
		return repositorio.findAll();
	}

	@Transactional(readOnly = true)
	public Cliente buscarPorId(Long id) {
		return repositorio.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado com o id " + id));
	}
	
	@Transactional(readOnly = true)
	public Cliente buscarPorUsuario(Long idUsuario) {
		return repositorio.findByUsuarioIdUsuario(idUsuario)
				.orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado para o usuário " + idUsuario));
	}

	@Transactional
	public Cliente atualizar(Long id, ClienteDTO dados) {
		Cliente existente = buscarPorId(id);
		validar(dados);

		Usuario usuario = existente.getUsuario();
		boolean emailMudou = !usuario.getEmail().equalsIgnoreCase(dados.email());
		if (emailMudou && usuarioRepositorio.existsByEmailIgnoreCase(dados.email())) {
			throw new IllegalArgumentException("Já existe um usuário com esse e-mail.");
		}

		usuario.setNome(dados.nome());
		usuario.setEmail(dados.email());
		usuario.setTelefone(dados.telefone());
		if (dados.senha() != null && !dados.senha().isBlank()) {
			if (dados.senha().length() < 6) {
				throw new IllegalArgumentException("A senha deve ter ao menos 6 caracteres.");
			}
			usuario.setSenha(encoder.encode(dados.senha()));
		}

		return repositorio.save(existente);
	}

	@Transactional
	public Cliente desativar(Long id) {
		Cliente cliente = buscarPorId(id);
		cliente.getUsuario().setAtivo(false);
		return repositorio.save(cliente);
	}

	private void validar(ClienteDTO c) {
		if (c.nome() == null || c.nome().isBlank()) {
			throw new IllegalArgumentException("O nome é obrigatório.");
		}
		if (c.telefone() == null || c.telefone().isBlank()) {
			throw new IllegalArgumentException("O telefone é obrigatório.");
		}
		if (c.email() == null || c.email().isBlank()) {
			throw new IllegalArgumentException("O e-mail é obrigatório.");
		}
	}
	
}
