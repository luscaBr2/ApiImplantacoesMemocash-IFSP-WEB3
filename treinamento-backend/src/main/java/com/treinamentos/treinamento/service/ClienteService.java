package com.treinamentos.treinamento.service;

import java.time.LocalDateTime;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;

import com.treinamentos.treinamento.domain.model.Cliente;
import com.treinamentos.treinamento.domain.model.StatusCliente;
import com.treinamentos.treinamento.domain.model.StatusDet;
import com.treinamentos.treinamento.repository.ClienteRepository;

import jakarta.validation.Valid;

@Service
public class ClienteService {

	@Autowired
	private ClienteRepository clienteRepository;

	public Cliente save(Cliente cliente) {
		cliente.setStatus(StatusCliente.ATIVACAO_PENDENTE);
		cliente.setDataAtualizacao(LocalDateTime.now());
		
		StatusDet det = new StatusDet();
		det.setDataMudancaStatus(LocalDateTime.now());
		cliente.getObservacoes().put(StatusCliente.ATIVACAO_PENDENTE, det);
		
		return clienteRepository.save(cliente);
	}

	public Cliente update(Long id, @Valid Cliente cliente) {
		Cliente clienteSaved = findClienteById(id);
		BeanUtils.copyProperties(cliente, clienteSaved, "id", "status", "dataAtualizacao", "contatos");
		return clienteRepository.save(clienteSaved);
	}

	public Cliente findClienteById(Long id) {
		return clienteRepository.findById(id).orElseThrow(() -> new EmptyResultDataAccessException(1));
	}

	public Cliente transicionarStatus(Long id, StatusCliente novoStatus, String observacao) {
		Cliente cliente = findClienteById(id);
		StatusCliente statusAtual = cliente.getStatus();

		// Validar transição de status (workflow)
		validarTransicaoStatus(statusAtual, novoStatus);

		cliente.setStatus(novoStatus);
		cliente.setDataAtualizacao(LocalDateTime.now());

		StatusDet det = cliente.getObservacoes().get(novoStatus);
		if (det == null) {
			det = new StatusDet();
			det.setDataMudancaStatus(LocalDateTime.now());
			cliente.getObservacoes().put(novoStatus, det);
		} else if (statusAtual != novoStatus) {
			det.setDataMudancaStatus(LocalDateTime.now());
		}

		if (observacao != null) {
			det.setObservacao(observacao);
			det.setDataComentario(LocalDateTime.now());
		}

		return clienteRepository.save(cliente);
	}

	private void validarTransicaoStatus(StatusCliente statusAtual, StatusCliente novoStatus) {
		if (statusAtual == novoStatus) {
			return; // Sempre válido atualizar observações do mesmo status
		}
		// Define as transições válidas no workflow
		boolean transicaoValida = false;
		
		switch (statusAtual) {
			case ATIVACAO_PENDENTE:
				transicaoValida = novoStatus == StatusCliente.INSTALACAO || novoStatus == StatusCliente.ATIVACAO_PENDENTE;
				break;
			case INSTALACAO:
				transicaoValida = novoStatus == StatusCliente.TREINAMENTO_AGENDADO || novoStatus == StatusCliente.ATIVACAO_PENDENTE;
				break;
			case TREINAMENTO_AGENDADO:
				transicaoValida = novoStatus == StatusCliente.TREINAMENTO_REALIZADO || novoStatus == StatusCliente.INSTALACAO;
				break;
			case TREINAMENTO_REALIZADO:
				transicaoValida = novoStatus == StatusCliente.ACOMPANHAMENTO || novoStatus == StatusCliente.TREINAMENTO_AGENDADO;
				break;
			case ACOMPANHAMENTO:
				transicaoValida = novoStatus == StatusCliente.ATIVACAO_PENDENTE;
				break;
		}
		
		if (!transicaoValida) {
			throw new IllegalArgumentException(
				String.format("Transição inválida de %s para %s", statusAtual, novoStatus));
		}
	}
}
