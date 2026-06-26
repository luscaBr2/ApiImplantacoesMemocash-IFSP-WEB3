package com.treinamentos.treinamento.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.treinamentos.treinamento.domain.model.Cliente;
import com.treinamentos.treinamento.domain.model.StatusCliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

	java.util.List<Cliente> findByStatus(StatusCliente status);

}
