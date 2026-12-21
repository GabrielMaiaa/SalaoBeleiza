package br.com.dsin.salao.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import br.com.dsin.salao.model.enums.StatusAgendamento;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "agendamento")
public class Agendamento {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long idAgendamento;
	
	//Muitos agendamentos para um cliente
	@ManyToOne
	private Cliente cliente;
	
	private LocalDateTime dataHora;
	
	@Enumerated(EnumType.STRING)
	private StatusAgendamento status;
	
	private String observacao;
	
	@OneToMany(mappedBy = "agendamento", cascade = CascadeType.ALL)
	private List<AgendamentoServico> servicos = new ArrayList<>();
	
	public void adicionarServico(AgendamentoServico item) {
		item.setAgendamento(this);
		servicos.add(item);
	}
	
	public Long getIdAgendamento() {
		return idAgendamento;
	}
	public void setIdAgendamento(Long idAgendamento) {
		this.idAgendamento = idAgendamento;
	}
	public Cliente getCliente() {
		return cliente;
	}
	public void setCliente(Cliente cliente) {
		this.cliente = cliente;
	}
	public LocalDateTime getDataHora() {
		return dataHora;
	}
	public void setDataHora(LocalDateTime dataHora) {
		this.dataHora = dataHora;
	}
	
	public StatusAgendamento getStatus() {
		return status;
	}
	public void setStatus(StatusAgendamento status) {
		this.status = status;
	}
	public String getObservacao() {
		return observacao;
	}
	public void setObservacao(String observacao) {
		this.observacao = observacao;
	}

	public List<AgendamentoServico> getServicos() {
		return servicos;
	}

	public void setServicos(List<AgendamentoServico> servicos) {
		this.servicos = servicos;
	}
	
	
	
	
}
