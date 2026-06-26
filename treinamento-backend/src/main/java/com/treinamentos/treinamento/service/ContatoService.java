package com.treinamentos.treinamento.service;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;

import com.treinamentos.treinamento.domain.model.Cliente;
import com.treinamentos.treinamento.domain.model.Contato;
import com.treinamentos.treinamento.repository.ContatoRepository;

import jakarta.validation.Valid;

@Service
public class ContatoService {

	@Autowired
	private ContatoRepository contatoRepository;

	@Autowired
	private ClienteService clienteService;

	public Contato save(Long clienteId, Contato contato) {
		Cliente cliente = clienteService.findClienteById(clienteId);
		contato.setCliente(cliente);
		return contatoRepository.save(contato);
	}

	public Contato update(Long id, @Valid Contato contato) {
		Contato contatoSaved = findContatoById(id);
		BeanUtils.copyProperties(contato, contatoSaved, "id", "cliente");
		return contatoRepository.save(contatoSaved);
	}

	public Contato findContatoById(Long id) {
		return contatoRepository.findById(id).orElseThrow(() -> new EmptyResultDataAccessException(1));
	}

	public void delete(Long id) {
		contatoRepository.deleteById(id);
	}
}
