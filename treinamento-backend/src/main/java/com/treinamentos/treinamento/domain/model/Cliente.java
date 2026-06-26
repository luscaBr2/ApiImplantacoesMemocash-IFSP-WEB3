package com.treinamentos.treinamento.domain.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.MapKeyEnumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "cliente")
public class Cliente {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotNull
	@Column(name = "id_cliente", unique = true)
	private Long idCliente;

	@NotNull
	@Column(name = "nome")
	private String nome;

	@NotNull
	@Column(name = "telefone")
	private String telefone;

	@NotNull
	@Enumerated(EnumType.STRING)
	@Column(name = "status")
	private StatusCliente status;

	@Column(name = "data_atualizacao")
	private LocalDateTime dataAtualizacao;

	@OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Contato> contatos = new ArrayList<>();

	@ElementCollection
	@CollectionTable(name = "cliente_observacoes", joinColumns = @JoinColumn(name = "cliente_id"))
	@MapKeyEnumerated(jakarta.persistence.EnumType.STRING)
	@MapKeyColumn(name = "status")
	private Map<StatusCliente, StatusDet> observacoes = new EnumMap<>(StatusCliente.class);

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getTelefone() {
		return telefone;
	}

	public void setTelefone(String telefone) {
		this.telefone = telefone;
	}

	public StatusCliente getStatus() {
		return status;
	}

	public void setStatus(StatusCliente status) {
		this.status = status;
		this.dataAtualizacao = LocalDateTime.now();
	}

	public LocalDateTime getDataAtualizacao() {
		return dataAtualizacao;
	}

	public void setDataAtualizacao(LocalDateTime dataAtualizacao) {
		this.dataAtualizacao = dataAtualizacao;
	}

	public List<Contato> getContatos() {
		return contatos;
	}

	public void setContatos(List<Contato> contatos) {
		this.contatos = contatos;
	}

	public void adicionarContato(Contato contato) {
		contato.setCliente(this);
		this.contatos.add(contato);
	}

	public void removerContato(Contato contato) {
		this.contatos.remove(contato);
		contato.setCliente(null);
	}

	public Cliente() {
		this.status = StatusCliente.ATIVACAO_PENDENTE;
		this.dataAtualizacao = LocalDateTime.now();
		this.observacoes = new EnumMap<>(StatusCliente.class);
	}

	public Cliente(String nome, String telefone) {
		this.nome = nome;
		this.telefone = telefone;
		this.status = StatusCliente.ATIVACAO_PENDENTE;
		this.dataAtualizacao = LocalDateTime.now();
		this.observacoes = new EnumMap<>(StatusCliente.class);
	}

	public Long getIdCliente() {
		return idCliente;
	}

	public void setIdCliente(Long idCliente) {
		this.idCliente = idCliente;
	}

	public Map<StatusCliente, StatusDet> getObservacoes() {
		return observacoes;
	}

	public void setObservacoes(Map<StatusCliente, StatusDet> observacoes) {
		this.observacoes = observacoes == null ? new EnumMap<>(StatusCliente.class) : observacoes;
	}

	public void setObservacaoParaStatus(StatusCliente status, String observacao) {
		if (this.observacoes == null) {
			this.observacoes = new EnumMap<>(StatusCliente.class);
		}
		StatusDet det = this.observacoes.get(status);
		if (det == null) {
			det = new StatusDet();
			det.setDataMudancaStatus(LocalDateTime.now());
		}
		det.setObservacao(observacao);
		det.setDataComentario(LocalDateTime.now());
		this.observacoes.put(status, det);
	}

	public String getObservacaoParaStatus(StatusCliente status) {
		if (this.observacoes == null) return null;
		StatusDet det = this.observacoes.get(status);
		return det != null ? det.getObservacao() : null;
	}

	@Override
	public int hashCode() {
		return Objects.hash(id);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Cliente other = (Cliente) obj;
		return Objects.equals(id, other.id);
	}
}
