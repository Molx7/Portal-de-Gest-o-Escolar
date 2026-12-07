# SISTEMA WEB DE GESTÃO E COMUNICAÇÃO ESCOLAR

Sistema completo e integrado para gerenciamento e comunicação interna entre a **Direção**, os **Professores** e a **Administração** de uma instituição de ensino.

---

## 1. TECNOLOGIAS UTILIZADAS

### Front-end
- **React 18** com componentes funcionais e hooks.
- **Vite** para build e execução ultrarrápida.
- **React Router DOM 6** com proteção de rotas por perfil de usuário.
- **Lucide React** para ícones modernos e intuitivos.
- **Axios** para comunicação assíncrona com a API REST.
- **Visualizador de PDF Integrado** com controles de zoom in/out, tela cheia e download.

### Back-end
- **Java 17** (Eclipse Adoptium OpenJDK).
- **Spring Boot 3.2.5** (Web, Data JPA, Security, Validation).
- **Spring Security** com autenticação JWT e senhas criptografadas com **BCrypt**.
- **Hibernate / JPA** com mapeamento relacional completo.
- **Maven** para gestão de dependências e build.

### Banco de Dados
- **MySQL 5.7+**.
- 15 tabelas relacionais normalizadas, com chaves primárias, estrangeiras e índices otimizados.
- Armazenamento físico de arquivos no servidor e persistência de metadados no MySQL.

---

## 2. ESTRUTURA DO PROJETO

```
sistema-escolar/
├── backend/                  # API REST em Spring Boot
│   ├── src/main/java/com/escola/
│   │   ├── config/          # CORS, propriedades e inicialização
│   │   ├── controller/      # Endpoints RESTful
│   │   ├── dto/             # Objetos de transferência de dados
│   │   ├── entity/          # Entidades JPA (15 entidades)
│   │   ├── exception/       # Handlers globais de exceção
│   │   ├── repository/      # Interfaces Spring Data JPA
│   │   ├── security/        # JWT, filtros e Spring Security
│   │   └── service/         # Regras de negócio e armazenamento de arquivos
│   ├── src/main/resources/  # application.properties
│   ├── uploads/             # Diretório de armazenamento físico de documentos
│   └── pom.xml
│
├── frontend/                 # Aplicação React com Vite
│   ├── src/
│   │   ├── components/      # Sidebar, Navbar, PdfViewerModal, NotificationDropdown, ProtectedRoute
│   │   ├── contexts/        # AuthContext (login, logout, perfil)
│   │   ├── pages/           # Login, Dashboard, Avisos, Colaboração, Relatórios, Atestados, Folgas, Manuais, Professores, Setores, Documentos
│   │   ├── services/        # Configuração do Axios e upload de arquivos
│   │   └── styles/          # Folha de estilos moderna e responsiva
│   ├── index.html
│   ├── vite.config.js
│   └── package.json
│
└── database/                 # Banco de Dados
    └── schema.sql           # Script DDL completo com dados iniciais (seed data)
```

---

## 3. CREDENCIAIS DE ACESSO (USUÁRIOS PADRÃO)

Todos os usuários abaixo possuem a senha padrão: **`senha123`**

| Perfil | Nome | E-mail | Senha |
|---|---|---|---|
| **DIRETORA** | Diretora Maria Helena Silva | `diretora@escola.com.br` | `senha123` |
| **PROFESSOR** | Prof. Carlos Eduardo Santos | `carlos.santos@escola.com.br` | `senha123` |
| **PROFESSOR** | Profª. Ana Beatriz Lima | `ana.lima@escola.com.br` | `senha123` |
| **PROFESSOR** | Prof. Roberto Ferreira | `roberto.ferreira@escola.com.br` | `senha123` |
| **ADMINISTRADOR** | Administrador do Sistema | `admin@escola.com.br` | `senha123` |

> Na tela de login, há botões de **preenchimento rápido em 1 clique** para agilizar a troca de perfis durante testes e avaliações.

---

## 4. FUNCIONALIDADES IMPLEMENTADAS

### 4.1. Autenticação e Segurança (Spring Security + JWT)
- Login seguro com token JWT emitido após validação de credenciais com hash BCrypt.
- Identificação automática do perfil (`ADMINISTRADOR`, `DIRETORA`, `PROFESSOR`).
- Proteção de rotas no front-end e autorização no back-end via `SecurityFilterChain` e `@PreAuthorize`.

### 4.2. Painel de Avisos & Registro Individual de Leitura
- A diretora publica comunicados com anexos em PDF.
- Notificação automática gerada para todos os professores ativos.
- **Registro de visualização:** quando o professor abre o aviso, o sistema registra data e horário da leitura no MySQL.
- **Relatório de leitura da Diretora:** botão *"Quem já leu?"* apresenta painel com total de leitores, lista de quem leu (com data/hora exata) e quem ainda está pendente.

### 4.3. Área de Colaboração (4 Categorias)
- **A) Relatórios:** envio de relatórios com upload de arquivos PDF.
- **B) Atestados Médicos:** submissão de atestados (início, dias, CRM, motivo e anexo). Dados sensíveis protegidos contra acesso público direto.
- **C) Solicitações de Folga:** pedido de folga com data desejada, justificativa e anexo opcional.
- **D) Manuais:** professores visualizam exclusivamente os manuais autorizados para os seus setores vinculados.

### 4.4. Controle Automático de Prazos e Relatórios Atrasados
- A diretora cria solicitações de relatórios com prazo final e múltiplos professores destinatários.
- Se o prazo vencer e o professor não tiver enviado, o sistema classifica individualmente como **`ATRASADO`** com destaque visual vermelho no painel da diretora e no dashboard do professor.
- Relatórios entregues no prazo são marcados como **`ENTREGUE`**, e após o prazo como **`ENTREGUE_COM_ATRASO`**.

### 4.5. Gestão de Atestados e Folgas pela Diretora
- Análise com decisão (**Aprovar** / **Reprovar**) e registro obrigatório de justificativa.
- Atualização em tempo real no banco de dados e notificação interna enviada ao professor.

### 4.6. Cadastros Administrativos (Admin)
- Gestão completa (CRUD) de professores e setores.
- Vinculação de professores aos setores (relacionamento muitos-para-muitos).
- Gestão de manuais e autorização por setor.

### 4.7. Visualizador de Arquivos PDF Integrado
- Permite abrir e visualizar arquivos PDF diretamente dentro do sistema sem download prévio.
- Ferramenta com navegação, ampliação (**Zoom +**), redução (**Zoom -**), tela cheia e botão de download.

### 4.8. Central de Filtros de Documentos
- Pesquisa real no banco de dados combinando múltiplos parâmetros:
  - Categoria (`RELATÓRIO`, `ATESTADO`, `FOLGA`, `MANUAL`, `AVISO`).
  - Professor.
  - Setor.
  - Intervalo de datas (data inicial e data final).
  - Palavra-chave.

### 4.9. Notificações Internas
- Central de notificações (ícone de sino com contador de não lidas) no cabeçalho.
- Avisa os usuários sobre novos avisos, solicitações de relatórios, aprovações de atestados e folgas.

---

## 5. COMO EXECUTAR O SISTEMA

### Pré-requisitos
1. **MySQL Server** em execução na porta `3306`.
2. **Java 17** ou superior.
3. **Node.js** v18+ e **npm**.

### 1º Passo: Banco de Dados
Execute o script SQL no MySQL:
```bash
mysql -u root -p < database/schema.sql
```

### 2º Passo: Back-end (Spring Boot)
Na pasta `backend/`:
```bash
mvn clean package -DskipTests
java -jar target/sistema-escolar-backend-1.0.0.jar
```
*O back-end iniciará na porta `8080` (`http://localhost:8080`).*

### 3º Passo: Front-end (React + Vite)
Na pasta `frontend/`:
```bash
npm install
npm run dev
```
*O front-end iniciará na porta `5173` (`http://localhost:5173`).*
