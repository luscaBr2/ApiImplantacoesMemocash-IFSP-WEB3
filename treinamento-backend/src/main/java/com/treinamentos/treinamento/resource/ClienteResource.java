package com.treinamentos.treinamento.resource;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.treinamentos.treinamento.domain.model.Cliente;
import com.treinamentos.treinamento.domain.model.StatusCliente;
import com.treinamentos.treinamento.repository.ClienteRepository;
import com.treinamentos.treinamento.service.ClienteService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/clientes")
public class ClienteResource {

	@Autowired
	private ClienteRepository clienteRepository;

	@Autowired
	private ClienteService clienteService;

	@GetMapping
	public List<Cliente> list(@RequestParam(required = false) StatusCliente status) {
		if (status != null) {
			return clienteRepository.findByStatus(status);
		}
		return clienteRepository.findAll();
	}

	@GetMapping("/{id}")
	public ResponseEntity<Cliente> findById(@PathVariable Long id) {
		return ResponseEntity.ok(clienteService.findClienteById(id));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Cliente create(@Valid @RequestBody Cliente cliente) {
		return clienteService.save(cliente);
	}

	@PutMapping("/{id}")
	public ResponseEntity<Cliente> update(@PathVariable Long id, @Valid @RequestBody Cliente cliente) {
		Cliente clienteUpdated = clienteService.update(id, cliente);
		return ResponseEntity.ok(clienteUpdated);
	}

	@PutMapping("/{id}/status")
	public ResponseEntity<Cliente> transicionarStatus(@PathVariable Long id, @RequestBody StatusTransicaoDTO statusTransicao) {
		Cliente clienteUpdated = clienteService.transicionarStatus(id, statusTransicao.getStatus(), statusTransicao.getObservacao());
		return ResponseEntity.ok(clienteUpdated);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		clienteRepository.deleteById(id);
	}

	// DTO para transição de status
	public static class StatusTransicaoDTO {
		private StatusCliente status;
		private String observacao;

		public StatusCliente getStatus() {
			return status;
		}

		public void setStatus(StatusCliente status) {
			this.status = status;
		}

		public String getObservacao() {
			return observacao;
		}

		public void setObservacao(String observacao) {
			this.observacao = observacao;
		}
	}
}
