package br.com.dsin.salao.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.dsin.salao.model.Servico;

public interface ServicoRepository extends JpaRepository<Servico, Long>{
	List<Servico> findByAtivoTrue();
    boolean existsByNomeIgnoreCase(String nome);
    boolean existsByNomeIgnoreCaseAndIdServicoNot(String nome, Long idServico);
}
