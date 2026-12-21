package br.com.dsin.salao.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.dsin.salao.model.Usuario;
import br.com.dsin.salao.services.UsuarioService;

@RestController
@RequestMapping("/admin/usuarios")
public class AdminController {

	@Autowired
	private UsuarioService service;

	@GetMapping
	public List<Usuario> listar() {
		return service.listarTodos();
	}

	@GetMapping("/{id}")
	public Usuario buscar(@PathVariable Long id) {
		return service.buscarPorId(id);
	}

	@PatchMapping("/{id}/ativar")
	public Usuario ativar(@PathVariable Long id) {
		return service.ativar(id);
	}

	@PatchMapping("/{id}/desativar")
	public Usuario desativar(@PathVariable Long id) {
		return service.desativar(id);
	}
}
