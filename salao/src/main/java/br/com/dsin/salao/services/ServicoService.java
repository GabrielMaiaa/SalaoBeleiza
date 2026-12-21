package br.com.dsin.salao.services;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import br.com.dsin.salao.model.Servico;
import br.com.dsin.salao.repository.ServicoRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;

@Service
public class ServicoService {
	
	@Autowired
	private ServicoRepository repositorio;

    @Transactional
    public Servico cadastrar(Servico servico) {
        validar(servico);

        if (repositorio.existsByNomeIgnoreCase(servico.getNome())) {
            throw new IllegalArgumentException("Já existe um serviço com esse nome.");
        }

        servico.setIdServico(null); // garante INSERT
        if (servico.getAtivo() == null) {
            servico.setAtivo(true);
        }

        return repositorio.save(servico);
    }

    
    @Transactional
    public List<Servico> listarTodos() {
        return repositorio.findAll();
    }

    @Transactional
    public List<Servico> listarAtivos() {
        return repositorio.findByAtivoTrue();
    }

    @Transactional
    public Servico buscarPorId(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Serviço não encontrado com o id " + id));
    }

    @Transactional
    public Servico atualizar(Long id, Servico dados) {
        Servico existente = buscarPorId(id);
        validar(dados);

        if (repositorio.existsByNomeIgnoreCaseAndIdServicoNot(dados.getNome(), id)) {
            throw new IllegalArgumentException("Já existe outro serviço com esse nome.");
        }

        existente.setNome(dados.getNome());
        existente.setDescricao(dados.getDescricao());
        existente.setValor(dados.getValor());
        existente.setDuracaoMinutos(dados.getDuracaoMinutos());
        if (dados.getAtivo() != null) {
            existente.setAtivo(dados.getAtivo());
        }

        return repositorio.save(existente);
    }

    @Transactional
    public Servico ativar(Long id) {
        Servico servico = buscarPorId(id);
        servico.setAtivo(true);
        return repositorio.save(servico);
    }

    @Transactional
    public Servico desativar(Long id) {
        Servico servico = buscarPorId(id);
        servico.setAtivo(false);
        return repositorio.save(servico);
    }

    @Transactional
    public void deletar(Long id) {
        Servico servico = buscarPorId(id);
        try {
            repositorio.delete(servico);
            repositorio.flush(); 
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException(
                    "Não é possível excluir: o serviço está vinculado a agendamentos. "
                    + "Desative-o em vez de excluir.");
        }
    }

    private void validar(Servico s) {
        if (s.getNome() == null || s.getNome().isBlank()) {
            throw new IllegalArgumentException("O nome é obrigatório.");
        }
        if (s.getValor() == null || s.getValor().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("O valor deve ser maior ou igual a zero.");
        }
        if (s.getDuracaoMinutos() == null || s.getDuracaoMinutos() <= 0) {
            throw new IllegalArgumentException("A duração deve ser maior que zero.");
        }
    }
	
	
}
