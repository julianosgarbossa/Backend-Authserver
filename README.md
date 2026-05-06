# authserver

Servidor backend desenvolvido em Kotlin com Spring Boot. O projeto original da aula foi estendido com dois novos serviços: projetos e tarefas.

## Membro do trabalho

- Juliano Sgarbossa

## Video de apresentacao

- Link do video: https://www.youtube.com/watch?v=ITPc-DO7yY0

## Tecnologias utilizadas

- Kotlin
- Java 21
- Spring Boot
- Spring WebMVC
- Spring Data JPA
- Spring Security
- JWT
- H2 Database
- Bean Validation
- Springdoc OpenAPI / Swagger
- Gradle

## Funcionalidades originais

- Cadastro de usuarios
- Login com JWT
- Listagem e busca de usuarios
- Atualizacao e exclusao de usuarios
- Cadastro e listagem de roles
- Associacao de roles aos usuarios
- Autorizacao por role `ADMIN`

## Extensao implementada

Foram adicionadas duas novas classes:

- `Project`: representa um projeto.
- `Task`: representa uma tarefa.

A relacao entre elas e `one-to-many`: um projeto pode ter varias tarefas, e uma tarefa pode estar associada a um projeto.

## Endpoints de projetos

### Criar projeto

`POST /api/projects`

Requer autenticacao.

```json
{
  "name": "Projeto Final",
  "description": "Projeto da disciplina de backend",
  "status": "ACTIVE"
}
```

### Listar projetos

`GET /api/projects`

Permite filtragem e ordenacao por query params:

- `status`: filtra por `ACTIVE`, `PAUSED` ou `FINISHED`.
- `sortDir`: ordena pelo nome do projeto com `ASC` ou `DESC`.

Exemplo:

`GET /api/projects?status=ACTIVE&sortDir=ASC`

### Buscar projeto por ID

`GET /api/projects/{id}`

### Atualizar projeto

`PUT /api/projects/{id}`

Requer autenticacao.

```json
{
  "name": "Projeto Final Atualizado",
  "description": "Nova descricao",
  "status": "PAUSED"
}
```

### Excluir projeto

`DELETE /api/projects/{id}`

Requer autenticacao e role `ADMIN`.

## Endpoints de tarefas

### Criar tarefa

`POST /api/tasks`

Requer autenticacao.

```json
{
  "title": "Gravar video",
  "description": "Explicar a implementacao do backend",
  "status": "TODO"
}
```

### Listar tarefas

`GET /api/tasks`

## Endpoints de associacao

### Associar tarefa a um projeto

`PUT /api/projects/{projectId}/tasks/{taskId}`

Requer autenticacao.

### Remover tarefa de um projeto

`DELETE /api/projects/{projectId}/tasks/{taskId}`

Requer autenticacao e role `ADMIN`.

## Autenticacao

Para realizar login:

`POST /api/users/login`

```json
{
  "email": "juliano@gmail.com",
  "password": "teste123"
}
```

O token retornado deve ser enviado nas rotas protegidas:

```text
Authorization: Bearer seu-token-aqui
```

## Como executar

```bash
./gradlew bootRun
```

A API fica disponivel em:

```text
http://localhost:8080/api
```

O Swagger fica disponivel na raiz configurada pelo Springdoc:

```text
http://localhost:8080/api/swagger-ui.html
```

## Banco de dados

O projeto usa H2 em memoria.

Console H2:

```text
http://localhost:8080/api/h2-console
```

Credenciais:

- JDBC URL: `jdbc:h2:mem:db`
- Usuario: `sa`
- Senha: `sa`