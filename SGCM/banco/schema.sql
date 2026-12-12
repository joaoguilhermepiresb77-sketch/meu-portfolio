-- Esquema de referência do SGCM para MariaDB.
-- Seguro para reaplicar: não apaga banco nem registros existentes.
CREATE DATABASE IF NOT EXISTS sgcm_clinica
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sgcm_clinica;

CREATE TABLE IF NOT EXISTS usuarios (
  id BIGINT NOT NULL AUTO_INCREMENT,
  nome VARCHAR(120) NOT NULL,
  usuario VARCHAR(60) NOT NULL,
  senha_hash VARCHAR(255) NOT NULL,
  perfil ENUM('ADMIN','ATENDENTE') DEFAULT 'ATENDENTE',
  ativo TINYINT(1) DEFAULT 1,
  PRIMARY KEY (id),
  UNIQUE KEY uk_usuarios_usuario (usuario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS medicos (
  id BIGINT NOT NULL AUTO_INCREMENT,
  nome VARCHAR(120) NOT NULL,
  crm VARCHAR(30) NOT NULL,
  especialidade VARCHAR(100) NOT NULL,
  telefone VARCHAR(20) DEFAULT NULL,
  email VARCHAR(120) DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_medicos_crm (crm)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS pacientes (
  id BIGINT NOT NULL AUTO_INCREMENT,
  nome VARCHAR(120) NOT NULL,
  cpf VARCHAR(14) NOT NULL,
  data_nascimento DATE DEFAULT NULL,
  telefone VARCHAR(20) DEFAULT NULL,
  email VARCHAR(120) DEFAULT NULL,
  endereco VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_pacientes_cpf (cpf)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS atendentes (
  id BIGINT NOT NULL AUTO_INCREMENT,
  nome VARCHAR(120) NOT NULL,
  cpf VARCHAR(14) NOT NULL,
  telefone VARCHAR(20) DEFAULT NULL,
  email VARCHAR(120) DEFAULT NULL,
  usuario_id BIGINT DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_atendentes_cpf (cpf),
  UNIQUE KEY uk_atendentes_usuario (usuario_id),
  CONSTRAINT fk_atendentes_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS consultas (
  id BIGINT NOT NULL AUTO_INCREMENT,
  paciente_id BIGINT NOT NULL,
  medico_id BIGINT NOT NULL,
  atendente_id BIGINT DEFAULT NULL,
  data_hora DATETIME NOT NULL,
  status ENUM('AGENDADA','REALIZADA','CANCELADA') DEFAULT 'AGENDADA',
  observacoes TEXT DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_consultas_paciente (paciente_id),
  KEY idx_consultas_medico (medico_id),
  KEY idx_consultas_atendente (atendente_id),
  CONSTRAINT fk_consultas_paciente FOREIGN KEY (paciente_id) REFERENCES pacientes (id),
  CONSTRAINT fk_consultas_medico FOREIGN KEY (medico_id) REFERENCES medicos (id),
  CONSTRAINT fk_consultas_atendente FOREIGN KEY (atendente_id) REFERENCES atendentes (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
