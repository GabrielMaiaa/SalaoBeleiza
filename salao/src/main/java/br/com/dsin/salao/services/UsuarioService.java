package br.com.dsin.salao.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.dsin.salao.model.Usuario;
import br.com.dsin.salao.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;

@Service
public class UsuarioService {

	@Autowired
	private UsuarioRepository repositorio;

	@Autowired
	private PasswordEncoder encoder;

	@Transactional(readOnly = true)
	public List<Usuario> listarTodos() {
		return repositorio.findAll();
	}

	@Transactional(readOnly = true)
	public Usuario buscarPorId(Long id) {
		return repositorio.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado com o id " + id));
	}

	@Transactional
	public Usuario ativar(Long id) {
		Usuario u = buscarPorId(id);
		u.setAtivo(true);
		return repositorio.save(u);
	}

	@Transactional
	public Usuario desativar(Long id) {
		Usuario u = buscarPorId(id);
		u.setAtivo(false);
		return repositorio.save(u);
	}

	@Transactional(readOnly = true)
	public Usuario autenticar(String email, String senha) {
		if (email == null || senha == null) {
			throw new IllegalArgumentException("E-mail e senha são obrigatórios.");
		}
		Usuario u = repositorio.findByEmailIgnoreCase(email)
				.orElseThrow(() -> new IllegalArgumentException("E-mail ou senha inválidos."));

		if (!encoder.matches(senha, u.getSenha())) {
			throw new IllegalArgumentException("E-mail ou senha inválidos.");
		}
		if (!Boolean.TRUE.equals(u.getAtivo())) {
			throw new IllegalStateException("Usuário desativado.");
		}
		return u;
	}
}
