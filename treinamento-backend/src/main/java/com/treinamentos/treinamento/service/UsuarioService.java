package com.treinamentos.treinamento.service;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.treinamentos.treinamento.domain.model.Usuario;
import com.treinamentos.treinamento.repository.UsuarioRepository;

import jakarta.validation.Valid;

@Service
public class UsuarioService {

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	public Usuario save(Usuario usuario) {
		usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
		return usuarioRepository.save(usuario);
	}

	public Usuario update(Long id, @Valid Usuario usuario) {
		Usuario usuarioSaved = findUsuarioById(id);
		BeanUtils.copyProperties(usuario, usuarioSaved, "id", "senha");
		if (usuario.getSenha() != null && !usuario.getSenha().isBlank()) {
			usuarioSaved.setSenha(passwordEncoder.encode(usuario.getSenha()));
		}
		return usuarioRepository.save(usuarioSaved);
	}

	public Usuario findUsuarioById(Long id) {
		return usuarioRepository.findById(id).orElseThrow(() -> new EmptyResultDataAccessException(1));
	}

	public Usuario findByEmail(String email) {
		return usuarioRepository.findByEmail(email).orElseThrow(() -> new EmptyResultDataAccessException(1));
	}
}