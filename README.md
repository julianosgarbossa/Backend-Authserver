# Backend Authserver - Avatares Avançados

Servidor backend desenvolvido em Kotlin com Spring Boot para o projeto final da disciplina. O tema escolhido foi **Avatares avancados**.

## Membro do trabalho

- Juliano Sgarbossa

## Video de apresentacao

- Link do video: https://www.youtube.com/watch?v=QzHWJxkh8C8

## Objetivo do projeto

O objetivo da implementação atual é garantir que nenhum usuário fique sem avatar.

Ao cadastrar um usuario, o servidor executa automaticamente o seguinte fluxo:

1. Procura um avatar global no Gravatar usando o e-mail do usuario.
2. Se nao encontrar avatar no Gravatar, usa o UI Avatars para gerar uma imagem PNG com as iniciais do nome.
3. Baixa a imagem encontrada ou gerada.
4. Envia a imagem para um bucket S3.
5. Salva no usuario apenas o caminho do arquivo armazenado no S3.
6. Retorna na API a URL publica do avatar.

O projeto não grava diretamente links do Gravatar ou do UI Avatars no usuário. A imagem final sempre é armazenada no S3.

## Tecnologias utilizadas

- Kotlin
- Java 21
- Spring Boot
- Spring WebMVC
- Spring Data JPA
- Spring Security
- JWT
- H2 Database
- AWS S3
- AWS SDK for Java
- Gravatar
- UI Avatars
- Springdoc OpenAPI / Swagger
- Gradle

## Configuracao AWS

Foi utilizado um bucket S3 publico para armazenar os avatares:

```text
juliano-authserver-avatars
```

Os arquivos sao salvos no seguinte padrao:

```text
avatars/{id}/avatar.png
```

Exemplo de URL publica:

```text
https://juliano-authserver-avatars.s3.us-east-1.amazonaws.com/avatars/1/avatar.png
```

Para executar o projeto com envio real para S3, configure as seguintes variaveis de ambiente:

```text
AWS_ACCESS_KEY_ID=...
AWS_SECRET_ACCESS_KEY=...
AWS_REGION=us-east-1
AWS_S3_BUCKET=juliano-authserver-avatars
AWS_S3_PUBLIC_PREFIX=https://juliano-authserver-avatars.s3.us-east-1.amazonaws.com
```

## Implementacao dos avatares

A implementacao foi separada em camadas:

- `FileStorage`: interface que define como salvar arquivos e gerar URLs.
- `S3Storage`: implementacao que envia os bytes da imagem para o bucket S3.
- `AvatarService`: regra principal dos avatares avancados.
- `UserService`: integra a criacao e regeneracao de avatar ao fluxo de usuarios.
- `UserResponse`: retorna a URL publica do avatar na resposta da API.

## Endpoint opcional implementado

Tambem foi implementado o endpoint opcional do enunciado:

```http
DELETE /api/users/{id}/avatar
```

Esse endpoint refaz o processo de avatar para um usuário existente:

1. Tenta buscar novamente no Gravatar.
2. Se nao encontrar, gera novamente pelo UI Avatars.
3. Salva a nova imagem no mesmo caminho do S3.
4. Atualiza o usuario.

Como o caminho do arquivo é o mesmo, o upload substitui o avatar anterior:

```text
avatars/{id}/avatar.png
```

O endpoint exige autenticacao. Apenas o proprio usuario ou um administrador pode resetar o avatar.

## Endpoints principais

### Criar usuario

```http
POST /api/users
```

Exemplo de corpo:

```json
{
  "name": "Juliano Sgarbossa",
  "email": "juliano@email.com",
  "password": "teste123"
}
```

Exemplo de resposta:

```json
{
  "id": 1,
  "name": "Juliano Sgarbossa",
  "email": "juliano@email.com",
  "avatar": "https://juliano-authserver-avatars.s3.us-east-1.amazonaws.com/avatars/1/avatar.png"
}
```

### Login

```http
POST /api/users/login
```

Exemplo:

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

### Listar usuarios

```http
GET /api/users
```

### Buscar usuario por ID

```http
GET /api/users/{id}
```

### Atualizar usuario

```http
PATCH /api/users/{id}
```

### Resetar avatar

```http
DELETE /api/users/{id}/avatar
```

## Outras funcionalidades existentes

O projeto tambem possui funcionalidades de:

- cadastro e login de usuarios;
- autenticacao com JWT;
- controle de acesso por role `ADMIN`;
- cadastro e listagem de roles;
- cadastro e gerenciamento de projetos;
- cadastro e gerenciamento de tarefas;
- associacao entre projetos e tarefas.

## Como executar

Execute o projeto com:

```bash
./gradlew bootRun
```

A API fica disponivel em:

```text
http://localhost:8080/api
```

O Swagger fica disponivel em:

```text
http://localhost:8080/api/swagger-ui.html
```

## Banco de dados

O projeto usa H2 em memoria:

```text
jdbc:h2:mem:db
```

Console H2:

```text
http://localhost:8080/api/h2-console
```

Credenciais:

- Usuario: `sa`
- Senha: `sa`

Como o banco e em memoria, os usuários são apagados ao reiniciar a aplicação. Mas os arquivos enviados ao S3 permanecem no bucket.
