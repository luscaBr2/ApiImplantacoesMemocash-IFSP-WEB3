package com.treinamentos.treinamento.domain.model;

import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class StatusDet {

	@Column(name = "observacao")
	private String observacao;

	@Column(name = "data_comentario")
	private LocalDateTime dataComentario;

	@Column(name = "data_mudanca_status")
	private LocalDateTime dataMudancaStatus;

	public StatusDet() {
	}

	public StatusDet(String observacao, LocalDateTime dataComentario, LocalDateTime dataMudancaStatus) {
		this.observacao = observacao;
		this.dataComentario = dataComentario;
		this.dataMudancaStatus = dataMudancaStatus;
	}

	public String getObservacao() {
		return observacao;
	}

	public void setObservacao(String observacao) {
		this.observacao = observacao;
	}

	public LocalDateTime getDataComentario() {
		return dataComentario;
	}

	public void setDataComentario(LocalDateTime dataComentario) {
		this.dataComentario = dataComentario;
	}

	public LocalDateTime getDataMudancaStatus() {
		return dataMudancaStatus;
	}

	public void setDataMudancaStatus(LocalDateTime dataMudancaStatus) {
		this.dataMudancaStatus = dataMudancaStatus;
	}
}
