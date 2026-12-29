# Nechi — Controle de Entregas para Condomínios

Sistema full stack para organizar o recebimento e o acompanhamento de encomendas em condomínios. O projeto reúne uma API REST em Spring Boot e uma interface web em React.

> **Projeto pessoal finalizado:** Nechi é uma empresa fictícia criada como contexto e identidade visual do sistema. O projeto não foi desenvolvido para uma empresa ou cliente real.

## Funcionalidades

- Cadastro, consulta, edição e desativação de moradores.
- Registro e atualização de entregas, com suporte a fotos.
- Busca e filtros de entregas por morador, bloco, apartamento, status e período.
- Registro da retirada de encomendas.
- Consulta do histórico de entregas por morador.
- Dashboard com indicadores e movimentações de entregas.
- Relatórios por período.
- Cadastro e autenticação de usuários.
- Sessão autenticada por JWT em cookie `HttpOnly`.
- Limite de 5 tentativas inválidas de login; após atingir o limite, o acesso fica bloqueado por 30 minutos.

## Tecnologias

### Backend

- Java 21
- Spring Boot 4
- Spring Web MVC, Spring Security, Spring Data JPA e Bean Validation
- MySQL
- JWT
- MapStruct
- OpenAPI / Swagger UI

### Frontend

- React
- Vite
- Axios
- Tailwind CSS

Repositório do frontend: [nechi-entregas-frontend](https://github.com/chinagliadev/nechi-entregas-frontend).

## Requisitos

- Java 21
- MySQL
- Node.js e npm, para executar a interface

## Configuração do backend

1. Na pasta do backend, copie o arquivo de exemplo:

   ```powershell
   Copy-Item .env.example .env
   ```

2. Edite o `.env` e informe os dados do MySQL e um segredo forte para o JWT:

   ```env
   JWT_SECRET=seu_segredo_forte
   DB_URL=jdbc:mysql://localhost:3306/condtruck
   DB_USERNAME=seu_usuario
   DB_PASSWORD=sua_senha
   ```

   Crie o banco `condtruck` no MySQL antes de iniciar a aplicação. O arquivo `.env` contém informações privadas e não deve ser enviado ao Git.

3. Inicie a API na raiz do backend:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

   No Linux ou macOS, use `./mvnw spring-boot:run`.

A API fica disponível, por padrão, em `http://localhost:8081`.

## Configuração do frontend

Na pasta do frontend, instale as dependências e inicie o servidor de desenvolvimento:

```bash
npm install
npm run dev
```

A configuração atual do frontend aponta para a API em `http://localhost:8081`.

## Documentação da API

Com o backend em execução:

- Swagger UI: `http://localhost:8081/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8081/v3/api-docs`

## Principais rotas

| Método | Rota | Descrição |
| --- | --- | --- |
| `POST` | `/auth` | Cadastra um usuário |
| `POST` | `/auth/login` | Realiza login |
| `POST` | `/auth/logout` | Encerra a sessão |
| `GET` | `/auth/me` | Consulta o usuário autenticado |
| `GET`, `POST` | `/morador` | Lista ou cadastra moradores |
| `GET`, `PUT`, `PATCH` | `/morador/{id}` | Consulta, atualiza ou altera o status de um morador |
| `GET`, `POST` | `/entrega` | Lista ou registra entregas |
| `GET`, `PUT` | `/entrega/{id}` | Consulta ou atualiza uma entrega |
| `PATCH` | `/entrega/retirar/{id}` | Registra a retirada de uma entrega |
| `GET` | `/entrega/dashboard` | Consulta indicadores do dashboard |
| `GET` | `/relatorio` | Consulta relatório por período |

Consulte o Swagger UI para ver parâmetros, filtros e formatos dos dados de cada rota.

## Observações

- O bloqueio de login é mantido em memória pelo backend; reiniciar a aplicação limpa os bloqueios ativos.
- Em produção, configure as credenciais do banco e o segredo JWT por variáveis de ambiente seguras.
- Desative a documentação Swagger em produção caso ela não deva ficar pública.
