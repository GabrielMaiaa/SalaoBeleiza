package br.com.dsin.salao.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.dsin.salao.dto.LoginDTO;
import br.com.dsin.salao.model.Usuario;
import br.com.dsin.salao.services.UsuarioService;

@RestController
@RequestMapping("/auth")
public class LoginController {

	@Autowired
	private UsuarioService service;

	@PostMapping("/login")
	public Usuario login(@RequestBody LoginDTO dados) {
		return service.autenticar(dados.email(), dados.senha());
	}
}
