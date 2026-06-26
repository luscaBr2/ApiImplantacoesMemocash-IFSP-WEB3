package com.treinamentos.treinamento.resource;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.treinamentos.treinamento.domain.model.Cliente;
import com.treinamentos.treinamento.domain.model.Contato;
import com.treinamentos.treinamento.service.ClienteService;
import com.treinamentos.treinamento.service.ContatoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/clientes/{clienteId}/contatos")
public class ContatoResource {

	@Autowired
	private ContatoService contatoService;

	@Autowired
	private ClienteService clienteService;

	@GetMapping
	public ResponseEntity<List<Contato>> listByCliente(@PathVariable Long clienteId) {
		Cliente cliente = clienteService.findClienteById(clienteId);
		return ResponseEntity.ok(cliente.getContatos());
	}

	@GetMapping("/{id}")
	public ResponseEntity<Contato> findById(@PathVariable Long clienteId, @PathVariable Long id) {
		clienteService.findClienteById(clienteId); // Validar que cliente existe
		Contato contato = contatoService.findContatoById(id);
		return ResponseEntity.ok(contato);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Contato create(@PathVariable Long clienteId, @Valid @RequestBody Contato contato) {
		return contatoService.save(clienteId, contato);
	}

	@PutMapping("/{id}")
	public ResponseEntity<Contato> update(@PathVariable Long clienteId, @PathVariable Long id, @Valid @RequestBody Contato contato) {
		clienteService.findClienteById(clienteId); // Validar que cliente existe
		Contato contatoUpdated = contatoService.update(id, contato);
		return ResponseEntity.ok(contatoUpdated);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long clienteId, @PathVariable Long id) {
		clienteService.findClienteById(clienteId); // Validar que cliente existe
		contatoService.delete(id);
	}
}
