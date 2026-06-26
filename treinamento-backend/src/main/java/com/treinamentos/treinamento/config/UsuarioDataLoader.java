package com.treinamentos.treinamento.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.treinamentos.treinamento.domain.model.Usuario;
import com.treinamentos.treinamento.repository.UsuarioRepository;

@Configuration
public class UsuarioDataLoader {

	@Bean
	CommandLineRunner loadDefaultUser(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
		return args -> {
			if (usuarioRepository.findByEmail("admin@treinamento.com").isEmpty()) {
				Usuario usuario = new Usuario();
				usuario.setNome("Administrador");
				usuario.setEmail("admin@treinamento.com");
				usuario.setSenha(passwordEncoder.encode("123456"));
				usuarioRepository.save(usuario);
			}
		};
	}
}