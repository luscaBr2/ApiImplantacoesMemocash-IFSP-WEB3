package com.treinamentos.treinamento.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import com.treinamentos.treinamento.domain.model.Usuario;

@Service
public class TokenService {

	private final JwtEncoder encoder;
	private final JwtDecoder decoder;

	@Autowired
	private com.treinamentos.treinamento.repository.UsuarioRepository usuarioRepository;

	public TokenService(JwtEncoder encoder, JwtDecoder decoder) {
		this.encoder = encoder;
		this.decoder = decoder;
	}

	public String generateToken(Authentication authentication) {
		Instant now = Instant.now();
		String authorities = authentication.getAuthorities().stream()
				.map(GrantedAuthority::getAuthority)
				.collect(Collectors.joining(" "));

		String email = authentication.getName();
		Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(email);
		Long userId = usuarioOpt.map(Usuario::getId).orElse(null);
		String userName = usuarioOpt.map(Usuario::getNome).orElse("Usuário");

		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer("self")
				.issuedAt(now)
				.expiresAt(now.plus(1, ChronoUnit.HOURS))
				.subject(email)
				.claim("userId", userId)
				.claim("nome", userName)
				.claim("authorities", authorities)
				.build();

		return encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
	}

	public Optional<String> validateTokenAndGetSubject(String token) {
		try {
			Jwt jwt = decoder.decode(token);
			return Optional.of(jwt.getSubject());
		} catch (JwtException ex) {
			return Optional.empty();
		}
	}
}