package com.treinamentos.treinamento.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.treinamentos.treinamento.domain.model.Contato;

public interface ContatoRepository extends JpaRepository<Contato, Long> {

}
