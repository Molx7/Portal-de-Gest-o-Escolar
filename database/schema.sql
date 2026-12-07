-- =====================================================================
-- SISTEMA WEB DE GESTÃO E COMUNICAÇÃO ESCOLAR
-- SCRIPT DE CRIAÇÃO DO BANCO DE DADOS E ESTRUTURA COMPLETA
-- =====================================================================

SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

DROP DATABASE IF EXISTS sistema_escolar;
CREATE DATABASE sistema_escolar CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sistema_escolar;

-- ---------------------------------------------------------------------
-- 1. TABELA DE USUÁRIOS
-- ---------------------------------------------------------------------
CREATE TABLE usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    perfil ENUM('ADMINISTRADOR', 'DIRETORA', 'PROFESSOR') NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    data_criacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao DATETIME NULL ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_usuarios_email (email),
    INDEX idx_usuarios_perfil (perfil)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 2. TABELA DE SETORES
-- ---------------------------------------------------------------------
CREATE TABLE setores (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL UNIQUE,
    sigla VARCHAR(20) NOT NULL UNIQUE,
    descricao TEXT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    data_criacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_setores_nome (nome)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 3. TABELA DE PROFESSORES
-- ---------------------------------------------------------------------
CREATE TABLE professores (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NOT NULL UNIQUE,
    matricula VARCHAR(50) NOT NULL UNIQUE,
    telefone VARCHAR(30) NULL,
    formacao VARCHAR(150) NULL,
    data_admissao DATE NULL,
    data_criacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_professores_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE,
    INDEX idx_professores_matricula (matricula)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 4. TABELA RELACIONAL PROFESSOR_SETOR (Muitos para Muitos)
-- ---------------------------------------------------------------------
CREATE TABLE professor_setor (
    professor_id BIGINT NOT NULL,
    setor_id BIGINT NOT NULL,
    data_vinculo DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (professor_id, setor_id),
    CONSTRAINT fk_ps_professor FOREIGN KEY (professor_id) REFERENCES professores (id) ON DELETE CASCADE,
    CONSTRAINT fk_ps_setor FOREIGN KEY (setor_id) REFERENCES setores (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 5. TABELA DE ANEXOS (Armazenamento de Metadados e Caminhos)
-- ---------------------------------------------------------------------
CREATE TABLE anexos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome_original VARCHAR(255) NOT NULL,
    nome_arquivo VARCHAR(255) NOT NULL UNIQUE,
    caminho VARCHAR(500) NOT NULL,
    tipo_conteudo VARCHAR(100) NOT NULL,
    tamanho BIGINT NOT NULL,
    categoria ENUM('AVISO', 'RELATORIO', 'ATESTADO', 'FOLGA', 'MANUAL') NOT NULL,
    data_envio DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    enviado_por_usuario_id BIGINT NOT NULL,
    CONSTRAINT fk_anexos_usuario FOREIGN KEY (enviado_por_usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE,
    INDEX idx_anexos_categoria (categoria),
    INDEX idx_anexos_data (data_envio)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 6. TABELA DE AVISOS (Publicados pela Diretora)
-- ---------------------------------------------------------------------
CREATE TABLE avisos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(200) NOT NULL,
    conteudo MEDIUMTEXT NOT NULL,
    anexo_id BIGINT NULL,
    criado_por_usuario_id BIGINT NOT NULL,
    data_publicacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_avisos_anexo FOREIGN KEY (anexo_id) REFERENCES anexos (id) ON DELETE SET NULL,
    CONSTRAINT fk_avisos_usuario FOREIGN KEY (criado_por_usuario_id) REFERENCES usuarios (id) ON DELETE RESTRICT,
    INDEX idx_avisos_data (data_publicacao)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 7. TABELA DE REGISTRO DE LEITURA DOS AVISOS (Individual por Professor)
-- ---------------------------------------------------------------------
CREATE TABLE avisos_visualizacoes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    aviso_id BIGINT NOT NULL,
    professor_id BIGINT NOT NULL,
    data_visualizacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_aviso_professor (aviso_id, professor_id),
    CONSTRAINT fk_av_aviso FOREIGN KEY (aviso_id) REFERENCES avisos (id) ON DELETE CASCADE,
    CONSTRAINT fk_av_professor FOREIGN KEY (professor_id) REFERENCES professores (id) ON DELETE CASCADE,
    INDEX idx_av_data (data_visualizacao)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 8. TABELA DE SOLICITAÇÕES DE RELATÓRIOS (Diretora para Professores)
-- ---------------------------------------------------------------------
CREATE TABLE solicitacoes_relatorios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(200) NOT NULL,
    descricao MEDIUMTEXT NOT NULL,
    data_criacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    prazo_final DATETIME NOT NULL,
    criado_por_usuario_id BIGINT NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_sr_usuario FOREIGN KEY (criado_por_usuario_id) REFERENCES usuarios (id) ON DELETE RESTRICT,
    INDEX idx_sr_prazo (prazo_final)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 9. TABELA RELACIONAL SOLICITAÇÃO_RELATÓRIO_PROFESSORES (Destinatários)
-- ---------------------------------------------------------------------
CREATE TABLE solicitacao_relatorio_professores (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    solicitacao_id BIGINT NOT NULL,
    professor_id BIGINT NOT NULL,
    UNIQUE KEY uk_solic_prof (solicitacao_id, professor_id),
    CONSTRAINT fk_srp_solicitacao FOREIGN KEY (solicitacao_id) REFERENCES solicitacoes_relatorios (id) ON DELETE CASCADE,
    CONSTRAINT fk_srp_professor FOREIGN KEY (professor_id) REFERENCES professores (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 10. TABELA DE RELATÓRIOS (Entregues pelos Professores)
-- ---------------------------------------------------------------------
CREATE TABLE relatorios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    solicitacao_id BIGINT NULL,
    professor_id BIGINT NOT NULL,
    titulo VARCHAR(200) NOT NULL,
    descricao TEXT NULL,
    anexo_id BIGINT NOT NULL,
    data_envio DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status ENUM('ENTREGUE', 'ENTREGUE_COM_ATRASO') NOT NULL DEFAULT 'ENTREGUE',
    CONSTRAINT fk_rel_solicitacao FOREIGN KEY (solicitacao_id) REFERENCES solicitacoes_relatorios (id) ON DELETE SET NULL,
    CONSTRAINT fk_rel_professor FOREIGN KEY (professor_id) REFERENCES professores (id) ON DELETE CASCADE,
    CONSTRAINT fk_rel_anexo FOREIGN KEY (anexo_id) REFERENCES anexos (id) ON DELETE CASCADE,
    INDEX idx_rel_data (data_envio),
    INDEX idx_rel_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 11. TABELA DE ATESTADOS MÉDICOS (Dados Sensíveis)
-- ---------------------------------------------------------------------
CREATE TABLE atestados (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    professor_id BIGINT NOT NULL,
    data_envio DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_inicio DATE NOT NULL,
    dias_afastamento INT NOT NULL DEFAULT 1,
    crm_medico VARCHAR(50) NULL,
    motivo VARCHAR(255) NULL,
    anexo_id BIGINT NOT NULL,
    status ENUM('PENDENTE', 'APROVADO', 'REPROVADO') NOT NULL DEFAULT 'PENDENTE',
    data_decisao DATETIME NULL,
    avaliado_por_usuario_id BIGINT NULL,
    justificativa TEXT NULL,
    CONSTRAINT fk_atest_professor FOREIGN KEY (professor_id) REFERENCES professores (id) ON DELETE CASCADE,
    CONSTRAINT fk_atest_anexo FOREIGN KEY (anexo_id) REFERENCES anexos (id) ON DELETE CASCADE,
    CONSTRAINT fk_atest_avaliador FOREIGN KEY (avaliado_por_usuario_id) REFERENCES usuarios (id) ON DELETE SET NULL,
    INDEX idx_atest_status (status),
    INDEX idx_atest_data (data_envio)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 12. TABELA DE SOLICITAÇÕES DE FOLGA
-- ---------------------------------------------------------------------
CREATE TABLE solicitacoes_folgas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    professor_id BIGINT NOT NULL,
    data_solicitacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_desejada DATE NOT NULL,
    motivo TEXT NOT NULL,
    anexo_id BIGINT NULL,
    status ENUM('PENDENTE', 'APROVADA', 'REPROVADA') NOT NULL DEFAULT 'PENDENTE',
    data_decisao DATETIME NULL,
    avaliado_por_usuario_id BIGINT NULL,
    justificativa TEXT NULL,
    CONSTRAINT fk_folga_professor FOREIGN KEY (professor_id) REFERENCES professores (id) ON DELETE CASCADE,
    CONSTRAINT fk_folga_anexo FOREIGN KEY (anexo_id) REFERENCES anexos (id) ON DELETE SET NULL,
    CONSTRAINT fk_folga_avaliador FOREIGN KEY (avaliado_por_usuario_id) REFERENCES usuarios (id) ON DELETE SET NULL,
    INDEX idx_folga_status (status),
    INDEX idx_folga_data_desejada (data_desejada)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 13. TABELA DE MANUAIS
-- ---------------------------------------------------------------------
CREATE TABLE manuais (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(200) NOT NULL,
    descricao TEXT NULL,
    categoria VARCHAR(100) NULL DEFAULT 'Geral',
    anexo_id BIGINT NOT NULL,
    criado_por_usuario_id BIGINT NOT NULL,
    data_criacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao DATETIME NULL ON UPDATE CURRENT_TIMESTAMP,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_manual_anexo FOREIGN KEY (anexo_id) REFERENCES anexos (id) ON DELETE CASCADE,
    CONSTRAINT fk_manual_usuario FOREIGN KEY (criado_por_usuario_id) REFERENCES usuarios (id) ON DELETE RESTRICT,
    INDEX idx_manuais_categoria (categoria)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 14. TABELA RELACIONAL MANUAL_SETORES (Permissões de Acesso por Setor)
-- ---------------------------------------------------------------------
CREATE TABLE manual_setores (
    manual_id BIGINT NOT NULL,
    setor_id BIGINT NOT NULL,
    PRIMARY KEY (manual_id, setor_id),
    CONSTRAINT fk_ms_manual FOREIGN KEY (manual_id) REFERENCES manuais (id) ON DELETE CASCADE,
    CONSTRAINT fk_ms_setor FOREIGN KEY (setor_id) REFERENCES setores (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 15. TABELA DE NOTIFICAÇÕES
-- ---------------------------------------------------------------------
CREATE TABLE notificacoes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    titulo VARCHAR(150) NOT NULL,
    mensagem TEXT NOT NULL,
    tipo VARCHAR(50) NOT NULL DEFAULT 'INFO',
    lida BOOLEAN NOT NULL DEFAULT FALSE,
    link VARCHAR(255) NULL,
    data_criacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notif_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE,
    INDEX idx_notif_usuario_lida (usuario_id, lida),
    INDEX idx_notif_data (data_criacao)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================================
-- CARGA INICIAL DE DADOS (SEED DATA)
-- Senhas criptografadas com BCrypt para: senha123
-- Hash: $2a$10$wK1q7e8VbZ.x/tS7M17UqeFv2N6pvhJjN5G4wZ8K9Z8v4H6tM17Uq (ou padrão Spring Security)
-- =====================================================================

-- Inserindo Usuários Padrão (Hash BCrypt para 'senha123': $2a$10$Rrbne7DG5W01Kp39BQQ1Hep8MAdpbbVvlEdxJdpjumWFWpIyE1HBy)
INSERT INTO usuarios (id, nome, email, senha, perfil, ativo) VALUES
(1, 'Administrador do Sistema', 'admin@escola.com.br', '$2a$10$Rrbne7DG5W01Kp39BQQ1Hep8MAdpbbVvlEdxJdpjumWFWpIyE1HBy', 'ADMINISTRADOR', TRUE),
(2, 'Diretora Maria Helena Silva', 'diretora@escola.com.br', '$2a$10$Rrbne7DG5W01Kp39BQQ1Hep8MAdpbbVvlEdxJdpjumWFWpIyE1HBy', 'DIRETORA', TRUE),
(3, 'Prof. Carlos Eduardo Santos', 'carlos.santos@escola.com.br', '$2a$10$Rrbne7DG5W01Kp39BQQ1Hep8MAdpbbVvlEdxJdpjumWFWpIyE1HBy', 'PROFESSOR', TRUE),
(4, 'Profª. Ana Beatriz Lima', 'ana.lima@escola.com.br', '$2a$10$Rrbne7DG5W01Kp39BQQ1Hep8MAdpbbVvlEdxJdpjumWFWpIyE1HBy', 'PROFESSOR', TRUE),
(5, 'Prof. Roberto Ferreira', 'roberto.ferreira@escola.com.br', '$2a$10$Rrbne7DG5W01Kp39BQQ1Hep8MAdpbbVvlEdxJdpjumWFWpIyE1HBy', 'PROFESSOR', TRUE);

-- Inserindo Setores
INSERT INTO setores (id, nome, sigla, descricao, ativo) VALUES
(1, 'Ensino Fundamental I', 'EFI', 'Docentes e coordenadores do 1º ao 5º ano', TRUE),
(2, 'Ensino Fundamental II', 'EFII', 'Docentes e coordenadores do 6º ao 9º ano', TRUE),
(3, 'Ensino Médio', 'EM', 'Docentes e coordenadores do 1º ao 3º ano do Ensino Médio', TRUE),
(4, 'Coordenação Pedagógica', 'CPED', 'Setor responsável pelo planejamento e orientação pedagógica', TRUE),
(5, 'Laboratório de Ciências e Informática', 'LAB', 'Professores responsáveis por aulas práticas e laboratórios', TRUE);

-- Inserindo Detalhes dos Professores
INSERT INTO professores (id, usuario_id, matricula, telefone, formacao, data_admissao) VALUES
(1, 3, 'MAT-202301', '(11) 98765-4321', 'Licenciatura em Matemática', '2023-02-01'),
(2, 4, 'MAT-202302', '(11) 98765-4322', 'Licenciatura em Letras / Língua Portuguesa', '2023-02-15'),
(3, 5, 'MAT-202303', '(11) 98765-4323', 'Licenciatura em História e Geografia', '2024-01-10');

-- Vinculando Professores aos Setores (Relacionamento M:N)
-- Carlos: EFII (2) e EM (3)
INSERT INTO professor_setor (professor_id, setor_id) VALUES
(1, 2),
(1, 3),
-- Ana Beatriz: EFI (1) e Coordenação (4)
(2, 1),
(2, 4),
-- Roberto: EFII (2) e Laboratório (5)
(3, 2),
(3, 5);

-- Inserindo Anexos Iniciais de Exemplo (Documentos simulados no storage)
INSERT INTO anexos (id, nome_original, nome_arquivo, caminho, tipo_conteudo, tamanho, categoria, enviado_por_usuario_id) VALUES
(1, 'comunicado_reuniao_pais.pdf', 'anexo_aviso_1.pdf', 'uploads/avisos/anexo_aviso_1.pdf', 'application/pdf', 125400, 'AVISO', 2),
(2, 'manual_pedagogico_2026.pdf', 'manual_cped_2026.pdf', 'uploads/manuais/manual_cped_2026.pdf', 'application/pdf', 245000, 'MANUAL', 1),
(3, 'manual_regras_laboratorio.pdf', 'manual_lab_2026.pdf', 'uploads/manuais/manual_lab_2026.pdf', 'application/pdf', 189000, 'MANUAL', 1),
(4, 'manual_geral_docente.pdf', 'manual_docente_2026.pdf', 'uploads/manuais/manual_docente_2026.pdf', 'application/pdf', 312000, 'MANUAL', 1);

-- Inserindo Avisos da Diretora
INSERT INTO avisos (id, titulo, conteudo, anexo_id, criado_por_usuario_id, data_publicacao, ativo) VALUES
(1, 'Início do 2º Bimestre e Reunião Geral de Planejamento', 'Prezados professores, informamos que no próximo dia 28/11 realizaremos nossa Reunião Geral de Alinhamento Pedagógico às 14h no auditório principal. Favor consultar o documento anexo com as pautas e cronograma de fechamento de notas.', 1, 2, '2026-11-20 09:00:00', TRUE),
(2, 'Prazo de Entrega das Avaliações Trimestrais', 'Lembramos a todos os docentes que o sistema de lançamento de notas estará aberto até o dia 30/11. É fundamental que todos os relatórios de desempenho e notas sejam submetidos tempestivamente.', NULL, 2, '2026-11-22 14:30:00', TRUE);

-- Inserindo Leitura do Aviso 1 pelo Professor Carlos Eduardo
INSERT INTO avisos_visualizacoes (aviso_id, professor_id, data_visualizacao) VALUES
(1, 1, '2026-11-20 10:15:22');

-- Inserindo Solicitações de Relatório da Diretora
-- Solicitação 1: Prazo futuro (aberta)
INSERT INTO solicitacoes_relatorios (id, titulo, descricao, data_criacao, prazo_final, criado_por_usuario_id, ativo) VALUES
(1, 'Relatório de Desempenho e Frequência - Turmas 6º ao 9º Ano', 'Solicitamos o envio detalhado das planilhas de frequência e acompanhamento pedagógico dos alunos com dificuldades de aprendizagem.', '2026-11-20 08:00:00', '2026-11-30 23:59:59', 2, TRUE),
-- Solicitação 2: Prazo vencido (para testar controle de atraso e destaque visual)
(2, 'Planejamento Bimestral de Atividades Práticas', 'Envio obrigatório do plano de aulas práticas e atividades complementares do bimestre anterior.', '2026-11-10 08:00:00', '2026-11-18 18:00:00', 2, TRUE);

-- Destinatários da Solicitação 1 (Carlos e Roberto)
INSERT INTO solicitacao_relatorio_professores (solicitacao_id, professor_id) VALUES
(1, 1),
(1, 3);

-- Destinatários da Solicitação 2 (Carlos, Ana e Roberto)
INSERT INTO solicitacao_relatorio_professores (solicitacao_id, professor_id) VALUES
(2, 1),
(2, 2),
(2, 3);

-- Simulação de Entrega da Solicitação 2 por Carlos (entregou no prazo)
INSERT INTO anexos (id, nome_original, nome_arquivo, caminho, tipo_conteudo, tamanho, categoria, enviado_por_usuario_id) VALUES
(5, 'relatorio_atividades_carlos.pdf', 'relatorio_carlos_2026.pdf', 'uploads/relatorios/relatorio_carlos_2026.pdf', 'application/pdf', 154000, 'RELATORIO', 3);

INSERT INTO relatorios (id, solicitacao_id, professor_id, titulo, descricao, anexo_id, data_envio, status) VALUES
(1, 2, 1, 'Plano de Atividades Práticas - Matemática 6º e 7º Ano', 'Segue relatório completo conforme solicitado pela coordenação.', 5, '2026-11-15 14:20:00', 'ENTREGUE');

-- Note: Ana (prof 2) e Roberto (prof 3) não entregaram a Solicitação 2, cujo prazo venceu em 18/11/2026 -> constarão como ATRASADOS no painel!

-- Inserindo Manuais Cadastrados pelo Administrador
INSERT INTO manuais (id, titulo, descricao, categoria, anexo_id, criado_por_usuario_id, data_criacao, ativo) VALUES
(1, 'Manual de Diretrizes Pedagógicas 2026', 'Guia oficial de conduta, planejamento pedagógico e avaliação continuada.', 'Pedagógico', 2, 1, '2026-02-01 10:00:00', TRUE),
(2, 'Protocolo de Segurança e Uso dos Laboratórios', 'Normas de segurança, manipulação de equipamentos e agendamento dos laboratórios.', 'Operacional', 3, 1, '2026-02-01 11:00:00', TRUE),
(3, 'Manual Geral do Corpo Docente', 'Direitos, deveres, procedimentos administrativos e regimento escolar.', 'Institucional', 4, 1, '2026-02-01 12:00:00', TRUE);

-- Vinculando Manuais aos Setores:
-- Manual 1 (Pedagógico): EFI (1), EFII (2), EM (3), CPED (4)
INSERT INTO manual_setores (manual_id, setor_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4),
-- Manual 2 (Laboratório): EFII (2) e LAB (5)
(2, 2), (2, 5),
-- Manual 3 (Geral): Todos os setores
(3, 1), (3, 2), (3, 3), (3, 4), (3, 5);

-- Inserindo Atestados Médicos para Teste de Fluxo
INSERT INTO anexos (id, nome_original, nome_arquivo, caminho, tipo_conteudo, tamanho, categoria, enviado_por_usuario_id) VALUES
(6, 'atestado_medico_ana.pdf', 'atestado_ana_2026.pdf', 'uploads/atestados/atestado_ana_2026.pdf', 'application/pdf', 89000, 'ATESTADO', 4);

INSERT INTO atestados (id, professor_id, data_envio, data_inicio, dias_afastamento, crm_medico, motivo, anexo_id, status, data_decisao, avaliado_por_usuario_id, justificativa) VALUES
(1, 2, '2026-11-21 11:30:00', '2026-11-21', 2, 'CRM/SP 123456', 'Consulta médica emergencial e repouso', 6, 'PENDENTE', NULL, NULL, NULL);

-- Inserindo Solicitação de Folga para Teste de Fluxo
INSERT INTO solicitacoes_folgas (id, professor_id, data_solicitacao, data_desejada, motivo, anexo_id, status, data_decisao, avaliado_por_usuario_id, justificativa) VALUES
(1, 1, '2026-11-19 16:00:00', '2026-12-05', 'Participação em congresso acadêmico de Educação Matemática', NULL, 'PENDENTE', NULL, NULL, NULL);

-- Inserindo Notificações para os Usuários
INSERT INTO notificacoes (usuario_id, titulo, mensagem, tipo, lida, link) VALUES
(3, 'Novo Aviso Publicado', 'A diretora publicou: "Início do 2º Bimestre e Reunião Geral de Planejamento"', 'AVISO', FALSE, '/avisos'),
(3, 'Nova Solicitação de Relatório', 'Você foi incluído na solicitação: "Relatório de Desempenho e Frequência"', 'RELATORIO', FALSE, '/colaboracao?aba=relatorios'),
(4, 'Novo Aviso Publicado', 'A diretora publicou: "Início do 2º Bimestre e Reunião Geral de Planejamento"', 'AVISO', FALSE, '/avisos'),
(4, 'Relatório Atrasado', 'Atenção: O prazo para "Planejamento Bimestral de Atividades Práticas" expirou!', 'URGENTE', FALSE, '/colaboracao?aba=relatorios'),
(2, 'Novo Atestado Enviado', 'A Profª Ana Beatriz enviou um novo atestado médico para análise.', 'ATESTADO', FALSE, '/atestados'),
(2, 'Nova Solicitação de Folga', 'O Prof. Carlos Eduardo enviou uma nova solicitação de folga para 05/12/2026.', 'FOLGA', FALSE, '/folgas');
