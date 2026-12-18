# Nota Certa API

API REST desenvolvida como solução para o desafio técnico **Escola de
Música Nota Certa**.

O sistema permite o gerenciamento de alunos, cursos e aulas de uma
escola de música, incluindo cadastro, consulta, atualização de
informações, agendamento de aulas, controle de status e aplicação de
regras de negócio para garantir a integridade dos dados.

## TECNOLOGIAS UTILIZADAS

-   Java 21
-   Spring Boot 4.1.2
-   Spring WebMVC
-   Spring Data JPA
-   Hibernate
-   Bean Validation
-   PostgreSQL 15
-   Maven
-   Docker e Docker Compose
-   JUnit 5
-   Mockito
-   Spring Security
-   JJWT (Java JWT)
-   BCrypt

## ARQUITETURA DO PROJETO

O projeto utiliza arquitetura em camadas, separando responsabilidades
para facilitar a manutenção e evolução da aplicação.

```text
src/main/java/
└── com/escola_musica/nota_certa/
    ├── controller/
    ├── dto/
    │   ├── filter/
    │   ├── request/
    │   └── response/
    ├── exception/
    ├── validation/
    ├── config/
    ├── entity/
    ├── enums/
    ├── repository/
    │   └── specification/
    ├── security/
    └── service/
```

### Responsabilidades

-   **Controller:** exposição dos endpoints REST.
-   **Service:** implementação das regras de negócio.
-   **Repository:** acesso e persistência dos dados.
-   **Specification:** construção de filtros dinâmicos.
-   **DTO:** transferência de dados entre API e cliente.
-   **Entity:** representação das tabelas do banco de dados.
-   **Enum:** definição de valores controlados do domínio.
-   **Exception:** tratamento centralizado de erros.
-   **Validation:** validações específicas da aplicação.
-   **Config:** configurações da aplicação.

## FUNCIONALIDADES

### ALUNOS

-   Cadastro de alunos.
-   Consulta por ID.
-   Atualização de dados.
-   Listagem paginada.
-   Filtros por nome e cidade.
-   Validação de e-mail único.

### CURSOS

-   Cadastro de cursos.
-   Consulta por ID.
-   Atualização de dados.
-   Listagem paginada.
-   Filtros por nome e instrumento.
-   Validação de código único.

### AULAS

-   Agendamento de aulas.
-   Consulta por ID.
-   Atualização de status.
-   Listagem paginada.
-   Filtros por:
    -   Status.
    -   Modalidade.
    -   Aluno.
    -   Curso.
    -   Período.

### AUTENTICAÇÃO E SEGURANÇA

- Cadastro de usuários.
- Login com e-mail e senha.
- Autenticação utilizando JWT.
- Validação da assinatura e expiração dos tokens.
- Proteção dos endpoints com Spring Security.
- Criptografia de senhas utilizando BCrypt.
- Consulta dos dados do usuário autenticado.
- Alteração de senha mediante confirmação da senha atual.
- Bloqueio de autenticação para usuários inativos.
- Rejeição de tokens de usuários desativados.

## MODELO DE DADOS

O relacionamento entre as entidades é estruturado da seguinte forma:

``` 
Aluno (1) -------- (N) Aula (N) -------- (1) Curso
```

Cada aula pertence a um aluno e a um curso.

Um aluno pode possuir várias aulas, assim como um curso pode estar
associado a várias aulas.

## REGRAS DE NEGÓCIO IMPLEMENTADAS

O sistema implementa regras para garantir a consistência e integridade
dos dados:

-   Não permite alunos com e-mail duplicado.
-   Não permite cursos com código duplicado.
-   Não permite aulas para alunos inativos.
-   Não permite aulas para cursos inativos.
-   Não permite duas aulas agendadas para o mesmo aluno no mesmo
    horário.
-   O valor da aula deve ser maior que zero.
-   O preço padrão do curso deve ser maior que zero.

### TRANSIÇÕES DE STATUS

São permitidas apenas as seguintes transições:

``` 
AGENDADA → REALIZADA
AGENDADA → CANCELADA
```

Aulas com status REALIZADA ou CANCELADA não podem ser alteradas
posteriormente.

### TRATAMENTO DE ERROS

-   Entidades inexistentes retornam HTTP 404.
-   Violações de regras de negócio retornam HTTP 409.

## ENDPOINTS

Todos os endpoints da API exigem autenticação, exceto `/auth/registro` e `/auth/login`.

### ALUNOS

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/alunos` | Cadastrar aluno |
| GET | `/alunos` | Listar alunos |
| GET | `/alunos/{id}` | Consultar aluno por ID |
| PUT | `/alunos/{id}` | Atualizar aluno |

### CURSOS

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/cursos` | Cadastrar curso |
| GET | `/cursos` | Listar cursos |
| GET | `/cursos/{id}` | Consultar curso por ID |
| PUT | `/cursos/{id}` | Atualizar curso |

### AULAS

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/aulas` | Agendar aula |
| GET | `/aulas` | Listar aulas |
| GET | `/aulas/{id}` | Consultar aula por ID |
| PATCH | `/aulas/{id}/status` | Atualizar status da aula |

### AUTENTICAÇÃO

| Método | Endpoint | Descrição | Acesso |
|---|---|---|---|
| POST | `/auth/registro` | Cadastrar usuário | Público |
| POST | `/auth/login` | Autenticar usuário | Público |
| GET | `/auth/me` | Consultar usuário autenticado | Autenticado |
| PATCH | `/auth/senha` | Alterar senha | Autenticado |

## PAGINAÇÃO

Os endpoints de listagem suportam paginação através dos parâmetros
`page` e `size`.

Exemplos:

``` 
GET /alunos?page=0&size=20
GET /cursos?page=0&size=20
GET /aulas?page=0&size=20
```

### Parâmetros

-   `page`: número da página, iniciando em zero.
-   `size`: quantidade de registros por página.

O tamanho máximo permitido é de 100 registros por página.

## FILTROS

As consultas permitem a utilização de filtros dinâmicos.

### ALUNOS

``` 
GET /alunos?nome=julia
GET /alunos?cidade=São Paulo
```

### CURSOS

``` 
GET /cursos?nome=piano
GET /cursos?instrumento=PIANO
```

### AULAS

``` 
GET /aulas?status=AGENDADA
GET /aulas?modalidade=ONLINE
GET /aulas?alunoId=1
GET /aulas?cursoId=2
GET /aulas?dataInicio=2026-01-01T00:00:00
GET /aulas?dataFim=2026-01-31T23:59:59
```

Os filtros podem ser utilizados individualmente ou combinados conforme a
necessidade da consulta.

## EXEMPLO DE USO

### Criar aluno

**Requisição:**

```http
POST /alunos
Content-Type: application/json
Authorization: Bearer SEU_TOKEN
```

**Corpo da requisição:**

```json
{
  "nome": "Alex Silva",
  "email": "alex@email.com",
  "telefone": "11999999999",
  "cidade": "São Paulo"
}
```

**Exemplo de resposta:**

```json
{
  "id": 1,
  "nome": "Alex Silva",
  "email": "alex@email.com",
  "telefone": "11999999999",
  "cidade": "São Paulo",
  "ativo": true
}
```

## CONFIGURAÇÃO DO AMBIENTE

### Pré-requisitos

Para executar o projeto, são necessários:

-   Java 21.
-   Maven.
-   Docker Desktop.
-   Docker Compose.

## BANCO DE DADOS

A aplicação utiliza PostgreSQL 15 como banco de dados relacional.

### Configurações

| Configuração | Valor |
|---|---|
| Banco de dados | `escola-musica` |
| Usuário | `postgres` |
| Senha de desenvolvimento | `postgres` |
| Porta externa PostgreSQL | `5433` |
| Porta interna PostgreSQL | `5432` |
| Porta da API | `8080` |

As configurações são definidas em `docker-compose.yml` e `application.properties`.
A API utiliza a porta interna `5432` na rede Docker; o acesso externo ao banco ocorre pela porta `5433`.

## AUTENTICAÇÃO JWT

A API utiliza JSON Web Token (JWT) para autenticação e autorização
das requisições.

Após realizar login com credenciais válidas, o usuário recebe um
token de acesso que deverá ser enviado nas requisições protegidas.

### Configuração da chave

A chave utilizada para assinatura dos tokens é definida através
da variável de ambiente `JWT_SECRET`.

Essa variável deve conter uma chave segura, codificada em Base64,
com tamanho mínimo de 256 bits.

A chave não deve ser armazenada diretamente no código-fonte
ou compartilhada no repositório.

### Expiração do token

O tempo de expiração do token JWT é configurado pela variável de ambiente `JWT_EXPIRATION`,
cujo valor é informado em milissegundos.

Por padrão, a duração é de 2 horas (7.200.000 milissegundos).

Para alterar o tempo de expiração no Windows PowerShell, defina a variável antes de iniciar a aplicação:

```powershell
$env:JWT_EXPIRATION = "3600000"
```

Tokens inválidos, expirados ou associados a usuários inativos
não permitem acesso aos endpoints protegidos.

### Utilização do token

Após realizar login, copie o valor de `accessToken` retornado
pela API.

Nas requisições autenticadas, envie o cabeçalho:

Authorization: Bearer SEU_TOKEN

## EXECUTANDO COM DOCKER

Execute os comandos na raiz do repositório clonado, no diretório que contém o arquivo docker-compose.yml.

### 1. Clonar o repositório

```bash
git clone https://github.com/ASoaresz/Escola-de-Musica-Nota-Certa.git
cd Escola-de-Musica-Nota-Certa
```

### 2. Configurar a chave JWT

A API utiliza a variável de ambiente JWT_SECRET para assinar e validar os tokens JWT.

No arquivo docker-compose.yml, essa variável é obrigatória e está configurada da seguinte forma:

JWT_SECRET: ${JWT_SECRET:?JWT_SECRET não definida}
Caso a variável não esteja definida ou esteja vazia, o Docker Compose impedirá a inicialização dos containers.

Para configurar a chave no Windows, execute no PowerShell:

```powershell
$env:JWT_SECRET = "SUA_CHAVE_BASE64_SEGURA"
```
Substitua o valor de exemplo por uma chave aleatória, codificada em Base64, com pelo menos 256 bits.

A chave não deve ser armazenada diretamente no código-fonte nem compartilhada no repositório.

Após configurar a variável, execute os comandos Docker no mesmo terminal.

### 3. Criar o volume persistente

O projeto utiliza o volume Docker externo `recursos_postgres_data`:

```bash
docker volume create recursos_postgres_data
```

### 4. Subir e verificar os containers

```bash
docker compose up -d --build
docker compose ps
```

### 5. Consultar os logs

```bash
docker compose logs -f api
```

Após a inicialização, a API estará disponível em `http://localhost:8080`.

## EXECUTANDO LOCALMENTE

Para executar a aplicação fora do Docker, disponibilize uma instância PostgreSQL na porta `5433` com as credenciais configuradas no projeto.

### 1. Criar o banco

```sql
CREATE DATABASE "escola-musica";
```

### 2. Configurar o banco

No arquivo `application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5433/escola-musica
spring.datasource.username=postgres
spring.datasource.password=postgres
```

Defina também a variável de ambiente `JWT_SECRET` antes de iniciar a API.

### 3. Executar a aplicação

Na raiz do repositório, no Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

A API estará disponível em `http://localhost:8080`.

## CARGA INICIAL DE DADOS

O projeto inclui o arquivo `data.sql`, localizado em
``src/main/resources/data.sql``, responsável pela carga inicial de dados
de alunos, cursos e aulas.

O script contém registros de exemplo com diferentes situações,
incluindo:

-   Alunos ativos e inativos.
-   Cursos ativos e inativos.
-   Aulas realizadas.
-   Aulas canceladas.
-   Aulas agendadas.

A inicialização dos scripts SQL é habilitada através da configuração:

``` 
spring.sql.init.mode=always
```

O script utiliza verificações para evitar a inserção de registros
duplicados.


### Usuários de demonstração

| Usuário | E-mail | Situação | Senha |
|---|---|---|---|
| Administrador | `admin@notacerta.com` | Ativo | !ROa%BeSdFpYV7HH_6vG |
| Usuário inativo | `inativo@notacerta.com` | Inativo | SgKFl4PLv$GwEtvfQP#o |

## TESTES

Foram implementados testes unitários utilizando:

-   JUnit 5.
-   Mockito.

### Serviços testados

-   AlunoService.
-   CursoService.
-   AulaService.

### Cenários cobertos

- Criação de registros.
- Atualizações.
- Consultas.
- Regras de negócio.
- Validações.
- Conflitos de agendamento.
- Alteração de status.
- Entidades inexistentes.
- Geração e validação de JWT.
- Rejeição de tokens inválidos e expirados.
- Autenticação com credenciais válidas e inválidas.
- Bloqueio de usuários inativos.
- Proteção dos endpoints.
- Consulta do usuário autenticado.
- Alteração de senha.
- Rejeição de tokens após desativação do usuário.

### Executar os testes

Na raiz do repositório, executar:

``` 
.\mvnw.cmd test
```

## DECISÕES TÉCNICAS

As principais decisões técnicas adotadas no desenvolvimento foram:

-   Utilização de Spring Data JPA para persistência de dados.
-   Hibernate como implementação de ORM.
-   Filtros dinâmicos implementados com Specifications.
-   DTOs para desacoplamento entre entidades e camada de apresentação.
-   Bean Validation para validação dos dados recebidos.
-   Tratamento centralizado de exceções.
-   Docker Compose para orquestração da API e do banco de dados.
-   PostgreSQL como banco de dados relacional.
-   JUnit e Mockito para testes unitários.
-   Spring Security para autenticação e proteção dos endpoints.
-   JJWT para geração, assinatura e validação dos tokens JWT.
-   BCrypt para armazenamento seguro das senhas.

## PERSISTÊNCIA DOS DADOS

Os dados são persistidos em PostgreSQL através do Spring Data JPA e
Hibernate.

O Docker Compose utiliza o volume externo:

``` text
recursos_postgres_data
```

Esse volume garante que os dados permaneçam armazenados mesmo após a
reinicialização ou recriação dos containers, desde que o volume não seja
removido.

## CÓDIGOS HTTP

| Código | Descrição |
|---|---|
| 200 | Operação realizada com sucesso |
| 201 | Recurso criado com sucesso |
| 400 | Dados inválidos |
| 401 | Não autenticado ou credenciais inválidas |
| 404 | Recurso não encontrado |
| 409 | Conflito com regra de negócio |

## AUTORIA

Desenvolvido por **Amanda Soares**.

- **GitHub:** [github.com/ASoaresz](https://github.com/ASoaresz)
- **LinkedIn:** [linkedin.com/in/amanda-soares-da-silva](https://www.linkedin.com/in/amanda-soares-da-silva-83356730b/)