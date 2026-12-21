package br.com.dsin.salao.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.dsin.salao.model.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long>{
	
	Optional<Cliente> findByUsuarioIdUsuario(Long idUsuario);

	Optional<Cliente> findByUsuarioEmailIgnoreCase(String email);

}
