CREATE DATABASE IF NOT EXISTS treinamentos_workflow CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE treinamentos_workflow;

-- facilita recriacao local
SET FOREIGN_KEY_CHECKS=0;

-- Limpeza
DROP TABLE IF EXISTS contato;
DROP TABLE IF EXISTS cliente;
DROP TABLE IF EXISTS usuario;

CREATE TABLE IF NOT EXISTS usuario (
	id BIGINT(20) PRIMARY KEY AUTO_INCREMENT,
	nome VARCHAR(100) NOT NULL,
	email VARCHAR(150) NOT NULL UNIQUE,
	senha VARCHAR(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS cliente (
	id BIGINT(20) PRIMARY KEY AUTO_INCREMENT,
	id_cliente BIGINT(20) NOT NULL UNIQUE,
	nome VARCHAR(100) NOT NULL,
	telefone VARCHAR(20) NOT NULL,
	status VARCHAR(50) NOT NULL,
	data_atualizacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS contato (
	id BIGINT(20) PRIMARY KEY AUTO_INCREMENT,
	nome VARCHAR(100) NOT NULL,
	email VARCHAR(150),
	telefone VARCHAR(20),
	cliente_id BIGINT(20) NOT NULL,
	CONSTRAINT fk_contato_cliente FOREIGN KEY (cliente_id) REFERENCES cliente(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS cliente_observacoes (
	cliente_id BIGINT(20) NOT NULL,
	status VARCHAR(50) NOT NULL,
	observacao TEXT,
	PRIMARY KEY (cliente_id, status),
	CONSTRAINT fk_cliente_observacoes FOREIGN KEY (cliente_id) REFERENCES cliente(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Dados de exemplo
INSERT INTO cliente (id, id_cliente, nome, telefone, status, data_atualizacao) VALUES
	(1, 100001, 'Mercado Primavera', '11999990001', 'ATIVACAO_PENDENTE', CURRENT_TIMESTAMP),
	(2, 100002, 'Farmacia Boa Vida', '11999990002', 'INSTALACAO', CURRENT_TIMESTAMP),
	(3, 100003, 'Padaria Trigo Real', '11999990003', 'TREINAMENTO_AGENDADO', CURRENT_TIMESTAMP),
	(4, 100004, 'Loja Centro Tech', '11999990004', 'TREINAMENTO_REALIZADO', CURRENT_TIMESTAMP),
	(5, 100005, 'Acougue Bom Corte', '11999990005', 'ACOMPANHAMENTO', CURRENT_TIMESTAMP);

INSERT INTO contato (nome, email, telefone, cliente_id) VALUES
	('Ana Silva', 'ana.silva@primavera.com', '11991110001', 1),
	('Rafael Souza', 'rafael.souza@primavera.com', '11992220001', 1),
	('Carla Mendes', 'carla.mendes@boavida.com', '11993330002', 2),
	('Bruno Lima', 'bruno.lima@trigoreal.com', '11994440003', 3),
	('Fernanda Costa', 'fernanda.costa@centrotech.com', '11995550004', 4),
	('Diego Alves', 'diego.alves@bomcorte.com', '11996660005', 5);

-- Reabilitar verificacao de chaves estrangeiras
SET FOREIGN_KEY_CHECKS=1;