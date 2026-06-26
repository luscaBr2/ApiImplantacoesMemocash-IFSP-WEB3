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

import com.treinamentos.treinamento.domain.model.Usuario;
import com.treinamentos.treinamento.repository.UsuarioRepository;
import com.treinamentos.treinamento.service.UsuarioService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/usuarios")
public class UsuarioResource {

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private UsuarioService usuarioService;

	@GetMapping
	public List<Usuario> list() {
		return usuarioRepository.findAll();
	}

	@GetMapping("/{id}")
	public ResponseEntity<Usuario> findById(@PathVariable Long id) {
		return ResponseEntity.ok(usuarioService.findUsuarioById(id));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Usuario create(@Valid @RequestBody Usuario usuario) {
		return usuarioService.save(usuario);
	}

	@PutMapping("/{id}")
	public ResponseEntity<Usuario> update(@PathVariable Long id, @RequestBody Usuario usuario) {
		if (usuario.getNome() == null || usuario.getNome().isBlank()) {
			throw new IllegalArgumentException("Nome é obrigatório");
		}
		if (usuario.getEmail() == null || usuario.getEmail().isBlank()) {
			throw new IllegalArgumentException("E-mail é obrigatório");
		}
		return ResponseEntity.ok(usuarioService.update(id, usuario));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		usuarioRepository.deleteById(id);
	}
}