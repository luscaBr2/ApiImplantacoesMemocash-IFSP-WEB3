package com.treinamentos.treinamento.domain.model;

public enum StatusCliente {
	ATIVACAO_PENDENTE("Ativação Pendente"),
	INSTALACAO("Instalação"),
	TREINAMENTO_AGENDADO("Treinamento Agendado"),
	TREINAMENTO_REALIZADO("Treinamento Realizado"),
	ACOMPANHAMENTO("Acompanhamento");

	private final String descricao;

	StatusCliente(String descricao) {
		this.descricao = descricao;
	}

	public String getDescricao() {
		return descricao;
	}
}
