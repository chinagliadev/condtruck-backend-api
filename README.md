# Nechi — Controle de Entregas para Condomínios

Sistema full stack para registrar e acompanhar encomendas recebidas em condomínios. A API REST foi desenvolvida com Java e Spring Boot; a interface web usa React.

> **Projeto pessoal finalizado:** Nechi é uma empresa fictícia criada como contexto e identidade visual. O sistema é um projeto de estudo, não foi desenvolvido para um cliente real e não representa um serviço comercial em produção. As imagens e os dados demonstrativos não representam moradores reais.

## Sumário

- [Funcionalidades](#funcionalidades)
- [Tecnologias](#tecnologias)
- [Arquitetura](#arquitetura)
- [Estrutura do código](#estrutura-do-código)
- [Executar localmente](#executar-localmente)
- [Configuração](#configuração)
- [Autenticação](#autenticação)
- [Documentação da API](#documentação-da-api)
- [Rotas da API](#rotas-da-api)
- [Filtros-e-paginação](#filtros-e-paginação)
- [Validações e erros](#validações-e-erros)
- [Testes](#testes)
- [Segurança e limitações](#segurança-e-limitações)

## Funcionalidades

- Cadastro, consulta, edição e remoção lógica de moradores.
- Registro e edição de encomendas, com foto opcional.
- Consulta de entregas com filtros por destinatário, bloco, apartamento, status e período.
- Registro da retirada e identificação de quem retirou a encomenda.
- Histórico de entregas por morador.
- Dashboard com indicadores, movimentações recentes, entregas por período e plataforma.
- Exportação de relatórios em Excel.
- Cadastro e autenticação de usuários com JWT.
- Proteção contra tentativas repetidas de login.

## Tecnologias

| Camada | Tecnologia |
| --- | --- |
| Backend | Java 21, Spring Boot 4.1.2, Spring Web MVC |
| Persistência | Spring Data JPA, Hibernate, MySQL |
| Migrações do banco | Flyway |
| Segurança | Spring Security, JWT (JJWT), cookie `HttpOnly` |
| Validação e mapeamento | Jakarta Bean Validation, MapStruct |
| Relatórios | Apache POI (Excel) |
| Documentação da API | OpenAPI / Swagger UI |
| Frontend | React, Vite, Axios e Tailwind CSS |

- [Repositório do frontend](https://github.com/chinagliadev/nechi-entregas-frontend)
- [Repositório do backend](https://github.com/chinagliadev/condtruck-backend-api)

## Arquitetura

O frontend React consome a API REST Spring Boot, que valida as requisições, aplica as regras de negócio e persiste os dados no MySQL. O Flyway executa as migrações do banco na inicialização.

```text
React / Vite
     │ HTTP + JSON / multipart
     ▼
Spring Boot REST API ─── JWT
     │
     ├── Spring Data JPA
     ├── Flyway
     └── MySQL
```

## Estrutura do código

| Diretório/arquivo | Responsabilidade |
| --- | --- |
| `src/main/java/.../controller` | Endpoints REST e contratos HTTP. |
| `src/main/java/.../service` | Regras de negócio e transações. |
| `src/main/java/.../repository` | Consultas e persistência com Spring Data JPA. |
| `src/main/java/.../model` | Entidades persistidas no banco. |
| `src/main/java/.../DTO` | Objetos de requisição e resposta da API. |
| `src/main/java/.../security` | Filtro JWT, autenticação e proteção contra tentativas de login. |
| `src/main/java/.../globalException` | Tratamento centralizado de erros da API. |
| `src/main/resources/db/migration` | Migrações SQL executadas pelo Flyway. |
| `src/main/resources/application.properties` | Configuração padrão da aplicação. |

## Executar localmente

### Pré-requisitos

- Java 21.
- MySQL disponível localmente.
- Node.js e npm, caso queira executar o frontend.

### 1. Criar o banco

Crie o banco antes de iniciar a API:

```sql
CREATE DATABASE condtruck
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

O Flyway aplica as migrações `V1` e `V2` automaticamente. O Hibernate valida o esquema existente; ele não cria nem atualiza tabelas automaticamente.

### 2. Configurar variáveis de ambiente

Na raiz do backend, copie o arquivo de exemplo:

```powershell
Copy-Item .env.example .env
```

No Linux ou macOS:

```bash
cp .env.example .env
```

Edite o `.env` com as credenciais locais do MySQL e um segredo forte e aleatório para assinar os tokens JWT:

```env
JWT_SECRET=troque-por-um-segredo-aleatorio-forte-com-pelo-menos-32-bytes
DB_URL=jdbc:mysql://localhost:3306/condtruck
DB_USERNAME=seu_usuario
DB_PASSWORD=sua_senha
```

Não versione o `.env` nem compartilhe segredos reais.

### 3. Iniciar o backend

No Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

No Linux ou macOS:

```bash
./mvnw spring-boot:run
```

A API fica disponível em `http://localhost:8081`.

### 4. Iniciar o frontend

Clone o [repositório do frontend](https://github.com/chinagliadev/nechi-entregas-frontend), instale as dependências e inicie o servidor:

```bash
npm install
npm run dev
```

Por padrão, o frontend consome a API em `http://localhost:8081`. Confira `src/service/ApiAxios.jsx` no repositório do frontend se precisar alterar esse endereço.

## Configuração

| Variável/propriedade | Padrão | Descrição |
| --- | --- | --- |
| `DB_URL` | — | URL JDBC do MySQL; obrigatória. |
| `DB_USERNAME` | — | Usuário do MySQL; obrigatório. |
| `DB_PASSWORD` | — | Senha do MySQL; obrigatória. |
| `JWT_SECRET` | — | Segredo de assinatura JWT; obrigatório. Use um valor aleatório forte. |
| `server.port` | `8081` | Porta HTTP da API. |
| `API_SECURITY_COOKIE_SECURE` | `false` | Use `true` quando servir por HTTPS em produção. |
| `APP_CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | Origem/origens permitidas para chamadas com credenciais. |
| `APP_SWAGGER` | `false` | Use `true` para habilitar Swagger UI e OpenAPI. |
| `app.upload.entregas-dir` | `uploads/entregas` | Diretório local para fotos das encomendas. |
| `spring.servlet.multipart.max-file-size` | `5MB` | Limite configurado para arquivo enviado. |

Para habilitar a documentação localmente, adicione ao `.env`:

```env
APP_SWAGGER=true
```

Em produção, configure as variáveis no ambiente de execução em vez de manter segredos em arquivos. Defina as origens CORS necessárias, use HTTPS e configure `API_SECURITY_COOKIE_SECURE=true`.

## Autenticação

O login emite um JWT no cookie `token`, configurado como `HttpOnly`, `SameSite=Lax` e com validade padrão de 60 minutos. O navegador envia o cookie nas requisições seguintes; o frontend usa chamadas com credenciais.

O filtro também aceita o token no cabeçalho:

```http
Authorization: Bearer <jwt>
```

Cadastro e login não exigem autenticação. A maioria das rotas de negócio exige uma sessão válida. O logout expira o cookie. Para testar com `curl`, mantenha o cookie entre as requisições:

```bash
curl -i \
  -H "Content-Type: application/json" \
  -d '{"nome":"Pessoa da Portaria","email":"porteiro@example.com","senha":"SenhaForte123"}' \
  http://localhost:8081/auth

curl -i -c cookies.txt -b cookies.txt \
  -H "Content-Type: application/json" \
  -d '{"email":"porteiro@example.com","senha":"SenhaForte123"}' \
  http://localhost:8081/auth/login

curl -i -b cookies.txt http://localhost:8081/auth/me
```

O login não retorna o JWT no corpo da resposta: ele é enviado pelo cabeçalho `Set-Cookie`.

## Documentação da API

Com `APP_SWAGGER=true` e a API em execução:

- Swagger UI: `http://localhost:8081/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8081/v3/api-docs`

Use o Swagger para inspecionar os esquemas e executar as operações. Para endpoints protegidos, autentique-se e autorize o JWT no Swagger, ou teste pelo frontend, que mantém o cookie de sessão.

### Convenções

- URL base local: `http://localhost:8081`.
- Corpos JSON usam `Content-Type: application/json`.
- Datas de filtro usam `yyyy-MM-dd`.
- Datas e horas retornadas são timestamps ISO-8601.
- Listagens paginadas usam a estrutura padrão do Spring Data (`content`, `totalElements`, `totalPages`, `size`, `number` e metadados de página).
- Operações sem conteúdo retornam `201 Created` ou `204 No Content`, conforme indicado abaixo.

## Rotas da API

### Autenticação e usuários — `/auth`

| Método | Rota | Autenticação | Sucesso | Descrição |
| --- | --- | --- | --- | --- |
| `GET` | `/auth` | Sim | `200 OK` | Retorna `Rota funcionando`. |
| `POST` | `/auth` | Não | `201 Created` | Cadastra um usuário. |
| `POST` | `/auth/login` | Não | `200 OK` | Autentica e define o cookie JWT. |
| `POST` | `/auth/logout` | Não | `204 No Content` | Expira o cookie de autenticação. |
| `GET` | `/auth/me` | Sim | `200 OK` | Consulta nome e e-mail da sessão atual. |

Cadastro (`POST /auth`):

```json
{
  "nome": "Pessoa da Portaria",
  "email": "porteiro@example.com",
  "senha": "SenhaForte123"
}
```

Login (`POST /auth/login`):

```json
{
  "email": "porteiro@example.com",
  "senha": "SenhaForte123"
}
```

Resposta de `GET /auth/me`:

```json
{
  "nome": "Pessoa da Portaria",
  "email": "porteiro@example.com"
}
```

### Moradores — `/morador`

Todas as rotas de moradores exigem autenticação.

| Método | Rota | Parâmetros/corpo | Sucesso | Descrição |
| --- | --- | --- | --- | --- |
| `GET` | `/morador` | `termo`, `bloco`, `apartamento`, paginação | `200 OK` | Lista moradores não removidos. |
| `POST` | `/morador` | JSON de morador | `201 Created` | Cadastra um morador. |
| `GET` | `/morador/blocos` | — | `200 OK` | Lista os blocos cadastrados. |
| `GET` | `/morador/{id}` | ID do morador | `200 OK` | Consulta um morador. |
| `PUT` | `/morador/{id}` | JSON completo de morador | `204 No Content` | Atualiza os dados do morador. |
| `PATCH` | `/morador/{id}/status` | ID do morador | `204 No Content` | Remove logicamente o morador. |
| `GET` | `/morador/{id}/entregas` | `termo`, paginação | `200 OK` | Consulta o histórico de entregas do morador. |

Exemplo de cadastro/atualização:

```json
{
  "nome": "Mariana Oliveira",
  "cpf": "52998224725",
  "telefone": "19987654321",
  "bloco": "A",
  "apartamento": "101"
}
```

O CPF do exemplo é fictício e válido para demonstração. O CPF enviado deve conter 11 dígitos e ser válido; o telefone deve conter DDD e número, apenas dígitos. CPF duplicado retorna `409 Conflict`. Moradores removidos logicamente não aparecem nas listagens usuais.

`GET /morador/{id}/entregas` retorna o morador e uma página de entregas:

```json
{
  "morador": {
    "id": 1,
    "nome": "Mariana Oliveira",
    "telefone": "19987654321",
    "apartamento": "101",
    "bloco": "A",
    "cpf": "52998224725"
  },
  "entregas": {
    "content": [],
    "totalElements": 0,
    "totalPages": 0,
    "size": 10,
    "number": 0
  }
}
```

### Entregas — `/entrega`

Todas as rotas de entregas exigem autenticação.

| Método | Rota | Parâmetros/corpo | Sucesso | Descrição |
| --- | --- | --- | --- | --- |
| `GET` | `/entrega` | Filtros e paginação | `200 OK` | Pesquisa entregas. |
| `POST` | `/entrega` | `multipart/form-data` | `201 Created` | Registra uma encomenda. |
| `GET` | `/entrega/{id}` | ID da entrega | `200 OK` | Consulta uma entrega aguardando retirada. |
| `PUT` | `/entrega/{id}` | `multipart/form-data` | `204 No Content` | Atualiza uma entrega aguardando retirada. |
| `GET` | `/entrega/{id}/foto` | ID da entrega | `200 OK` | Retorna a foto protegida da entrega. |
| `PATCH` | `/entrega/retirar/{id}` | JSON com `moradorId` | `204 No Content` | Registra a retirada e quem retirou. |

O `multipart/form-data` de criação e atualização contém:

- `entrega`: parte JSON obrigatória com `moradorId`, `plataforma` e `descricao` opcional.
- `foto`: arquivo opcional. São aceitas imagens JPEG, PNG ou GIF de até 5 MB.

Exemplo da parte JSON:

```json
{
  "moradorId": 1,
  "plataforma": "AMAZON",
  "descricao": "Caixa pequena"
}
```

Exemplo de envio com `curl` (a parte `entrega` deve ser `application/json`; a foto é opcional):

```bash
curl -i -b cookies.txt \
  -F 'entrega={"moradorId":1,"plataforma":"AMAZON","descricao":"Caixa pequena"};type=application/json' \
  -F 'foto=@./foto.jpg;type=image/jpeg' \
  http://localhost:8081/entrega
```

Ao atualizar, se uma nova foto não for enviada, a foto atual é mantida. Uma entrega só pode ser editada enquanto estiver aguardando retirada. `GET /entrega/{id}` também retorna apenas entregas que aguardam retirada.

Registro de retirada (`PATCH /entrega/retirar/{id}`):

```json
{
  "moradorId": 1
}
```

Resposta de `GET /entrega/{id}`:

```json
{
  "id": 105,
  "moradorId": 1,
  "destinatario": "Mariana Oliveira",
  "plataforma": "Amazon",
  "descricao": "Caixa pequena",
  "recebidoEm": "2026-12-28T17:32:00Z",
  "recebidoPor": "Pessoa da Portaria",
  "dataRetirada": null,
  "status": "Aguardando",
  "retiradaPor": null,
  "fotoUrl": null
}
```

Valores aceitos para `plataforma`:

`MERCADO_LIVRE`, `SHOPEE`, `AMAZON`, `SHEIN`, `ALIEXPRESS`, `TEMU`, `MAGALU`, `CASAS_BAHIA`, `AMERICANAS`, `NETSHOES`, `KABUM`, `LOJAS_MODA`, `IFOOD`, `RAPPI`, `SUPERMERCADO`, `FARMACIA`, `PETSHOP`, `CORREIOS_DIRETO`, `OUTROS`.

Valores aceitos para o filtro `status`:

`AGUARDANDO_RETIRADA`, `ENTREGUE`, `DEVOLVIDO`, `RECEBIDO`.

#### Dashboard e indicadores

| Método | Rota | Sucesso | Retorno |
| --- | --- | --- | --- |
| `GET` | `/entrega/dashboard` | `200 OK` | Contagens `chegaramHoje`, `entreguesHoje`, `pendentesMaisTresDias`, `pendentesAgora`. |
| `GET` | `/entrega/movimentacao` | `200 OK` | As 10 movimentações mais recentes. |
| `GET` | `/entrega/plataformas-entrega` | `200 OK` | Quantidade agrupada por plataforma. |
| `GET` | `/entrega/entrega-por-mes` | `200 OK` | Quantidade agrupada por mês no ano atual. |
| `GET` | `/entrega/entrega-por-dia` | `200 OK` | Quantidade por dia nos últimos 30 dias. |
| `GET` | `/entrega/entrega-parada-por-mais-tempo` | `200 OK` | Até 10 entregas aguardando retirada há mais tempo. |

Exemplos dos formatos retornados:

```json
{
  "chegaramHoje": 5,
  "entreguesHoje": 3,
  "pendentesMaisTresDias": 2,
  "pendentesAgora": 8
}
```

```json
[
  { "plataforma": "AMAZON", "quantidade": 4 },
  { "plataforma": "SHOPEE", "quantidade": 2 }
]
```

### Relatórios — `/relatorio`

| Método | Rota | Parâmetros | Sucesso | Descrição |
| --- | --- | --- | --- | --- |
| `GET` | `/relatorio` | `termo`, `bloco`, `apartamento`, `status`, `dataInicio`, `dataFim` | `200 OK` | Baixa `entregas.xlsx` com os resultados filtrados. |

O relatório considera o período local `America/Sao_Paulo`. Se as datas forem omitidas, usa o período padrão de até 366 dias anteriores até hoje. É necessário informar um período válido, de no máximo 366 dias entre a data inicial e a final. Se nenhum registro corresponder aos filtros, retorna `404 Not Found`.

## Filtros e paginação

### Entregas

Exemplo:

```text
GET /entrega?termo=Mariana&bloco=A&apartamento=101&status=AGUARDANDO_RETIRADA&dataInicio=2026-12-01&dataFim=2026-12-28&page=0&size=10
```

| Parâmetro | Opcional | Descrição |
| --- | --- | --- |
| `termo` | Sim | Busca por nome ou CPF do destinatário. |
| `bloco` | Sim | Filtra por bloco. |
| `apartamento` | Sim | Filtra por apartamento. |
| `status` | Sim | Enum de status, por exemplo `AGUARDANDO_RETIRADA`. |
| `dataInicio` | Sim | Data inicial (`yyyy-MM-dd`). |
| `dataFim` | Sim | Data final (`yyyy-MM-dd`). |
| `page` | Sim | Índice da página, começando em `0`. |
| `size` | Sim | Quantidade de itens por página; padrão `10`. |
| `sort` | Sim | Campo de ordenação, por exemplo `id,desc`. |

Se `termo` for informado sem datas, a busca textual não limita os resultados à data atual. Sem termo nem período, a listagem considera o dia atual. Se apenas uma data for informada, ela define os limites do período. Uma data final anterior à inicial retorna `400 Bad Request`.

### Moradores

Exemplo:

```text
GET /morador?termo=Mariana&bloco=A&apartamento=101&page=0&size=10&sort=nome,asc
```

`termo` busca por nome ou CPF. A listagem padrão usa página `0`, tamanho `10` e ordenação por `nome`.

### Histórico do morador

Exemplo:

```text
GET /morador/1/entregas?termo=Amazon&page=0&size=10
```

A ordenação padrão é pela data de chegada, da mais recente para a mais antiga.

## Validações e erros

As respostas de erro da aplicação usam um objeto semelhante a:

```json
{
  "success": false,
  "message": "Erro de validação nos dados enviados",
  "data": null,
  "errors": ["Informe o nome"],
  "errorCode": 400,
  "timestamp": 1798500000000,
  "path": "/morador"
}
```

| Código | Quando ocorre |
| --- | --- |
| `400 Bad Request` | Validação do corpo, enum inválido, datas inválidas ou período incorreto. |
| `401 Unauthorized` | Cookie/token ausente, inválido ou expirado. |
| `404 Not Found` | Morador/entrega/foto inexistente ou relatório sem resultados. |
| `409 Conflict` | E-mail ou CPF já cadastrado; operação de entrega não permitida para o status atual. |
| `429 Too Many Requests` | Limite de tentativas de login excedido. |
| `500 Internal Server Error` | Erro não tratado durante o processamento. |

O bloqueio de login é aplicado por combinação de e-mail e endereço IP: após cinco falhas, novas tentativas ficam bloqueadas por 30 minutos. A contagem fica em memória e é reiniciada quando a aplicação reinicia.

## Testes

Execute os testes automatizados com o Maven Wrapper:

```powershell
.\mvnw.cmd test
```

No Linux ou macOS:

```bash
./mvnw test
```

## Segurança e limitações

- O sistema usa uma autoridade comum (`ROLE_USER`); não há perfis separados de administrador e morador nesta implementação.
- A API não envia notificações por WhatsApp ou e-mail.
- As fotos são armazenadas no diretório local `uploads/entregas`; configure armazenamento persistente e backups ao publicar a aplicação.
- O JWT fica em cookie `HttpOnly`; em produção, use HTTPS e habilite o atributo `Secure`.
- Não publique credenciais, dados reais de moradores ou segredos no repositório.
- Restrinja Swagger em produção se a documentação não precisar ficar pública.
