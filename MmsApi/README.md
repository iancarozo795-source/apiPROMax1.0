# MmsApi

API REST para gerenciamento de usuários e seus endereços, desenvolvida com *Spring Boot 3*, *JPA/Hibernate*, *PostgreSQL* e *Flyway*.

---

## Tecnologias

- Java 21
- Spring Boot 3.4.5
- Spring Data JPA
- PostgreSQL
- Flyway (migrations)
- Lombok
- Swagger / OpenAPI (SpringDoc)
- Maven

---

## Pré-requisitos

- Java 21+
- Maven 3.8+
- PostgreSQL rodando localmente na porta `5432`

---

## Configuração do banco de dados

Crie o banco antes de rodar a aplicação:

```sql
CREATE DATABASE "MMsAPI";
```

As tabelas `usuario` e `endereco` são criadas automaticamente pelo Flyway na primeira execução.

---

## Variáveis de ambiente

As credenciais do banco são lidas via variáveis de ambiente. Configure antes de rodar:

| Variável | Valor |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/MMsAPI` |
| `DB_USERNAME` | `postgres` |
| `DB_PASSWORD` | sua senha do PostgreSQL |

No IntelliJ: **Run > Edit Configurations > Modify options > Environment variables**

---

## Como executar

```bash
# Clonar o repositório
git clone <url-do-repositorio>
cd MmsApi

# Compilar e rodar
./mvnw spring-boot:run
```

A API ficará disponível em `http://localhost:8080`.

---

## Documentação (Swagger)

Com a aplicação rodando, acesse:

```
http://localhost:8080/swagger-ui.html
```

---

## Endpoints

### Usuários

#### Criar usuário
```
POST /usuarios
```
**Body:**
```json
{
  "name": "João Silva",
  "cpf": "123.456.789-00"
}
```
**Resposta:** `201 Created` com o usuário criado (incluindo `id` gerado).

> `name` e `cpf` são obrigatórios. O CPF aceita os formatos `12345678900` ou `123.456.789-00`, mas é sempre **normalizado e armazenado apenas com dígitos** antes de salvar — ou seja, cadastrar o mesmo CPF com ou sem máscara é tratado como o mesmo valor. O CPF deve ser único — tentar cadastrar um CPF já existente retorna `409 Conflict`.

---

#### Buscar usuário por ID
```
GET /usuarios/{id}
```
**Resposta:** `200 OK`
```json
{
  "id": 1,
  "name": "João Silva",
  "cpf": "123.456.789-00"
}
```

---

#### Atualizar usuário
```
PUT /usuarios/{id}
```
**Body** (somente os campos que deseja alterar):
```json
{
  "name": "João Souza"
}
```
**Resposta:** `200 OK` com o usuário atualizado.

> Campos não enviados no body não são apagados — a atualização parcial é suportada. Tentar atualizar o CPF para um já cadastrado em outro usuário retorna `409 Conflict`. O CPF enviado também é normalizado (apenas dígitos) antes de ser comparado e salvo.

---

#### Deletar usuário
```
DELETE /usuarios/{id}
```
**Resposta:** `204 No Content`

---

### Endereços

Cada usuário pode ter múltiplos endereços. Os endereços são sempre associados a um usuário existente.

#### Criar endereço para um usuário
```
POST /usuarios/{id}/enderecos
```
**Body:**
```json
{
  "logradouro": "Rua das Flores",
  "numero": "123",
  "complemento": "Apto 4B",
  "bairro": "Centro",
  "cidade": "São Paulo",
  "estado": "SP",
  "cep": "01001-000"
}
```
**Resposta:** `201 Created` com o endereço criado (incluindo `id` e `usuarioId`).

> `logradouro`, `cidade`, `estado` e `cep` são obrigatórios (correspondem às colunas `NOT NULL` do banco). `estado` deve ter exatamente 2 letras (sigla da UF) e `cep` deve seguir o formato `00000-000` ou `00000000`. Body inválido ou incompleto retorna `400 Bad Request` com o detalhe de cada campo.

---

#### Listar endereços de um usuário
```
GET /usuarios/{id}/enderecos
```
**Resposta:** `200 OK` com lista de endereços do usuário.

---

#### Buscar endereço por ID
```
GET /enderecos/{id}
```
**Resposta:** `200 OK`
```json
{
  "id": 1,
  "logradouro": "Rua das Flores",
  "numero": "123",
  "complemento": "Apto 4B",
  "bairro": "Centro",
  "cidade": "São Paulo",
  "estado": "SP",
  "cep": "01001-000",
  "usuarioId": 1
}
```

---

#### Atualizar endereço
```
PUT /enderecos/{id}
```
**Body:** somente os campos que deseja alterar.

**Resposta:** `200 OK` com o endereço atualizado.

> Assim como em usuários, a atualização é parcial: campos não enviados (ou enviados em branco) permanecem com o valor atual, evitando gravar `null` em colunas obrigatórias do banco.

---

#### Deletar endereço
```
DELETE /enderecos/{id}
```
**Resposta:** `204 No Content`

---

## Erros

| Situação | Status |
|---|---|
| Usuário ou endereço não encontrado | `404 Not Found` |
| CPF já cadastrado | `409 Conflict` |
| Erro de validação / body inválido (campo obrigatório ausente, formato incorreto, etc.) | `400 Bad Request` |
| Violação de restrição do banco (ex.: excluir usuário que ainda possui endereços vinculados) | `409 Conflict` |
| Erro interno não mapeado | `500 Internal Server Error` |

---

## Estrutura do projeto

```
src/
├── main/
│   ├── java/com/pratica/MmsApi/
│   │   ├── config/         # Configuração do Swagger (OpenApiConfig)
│   │   ├── controller/     # Camada REST (UsuarioController, EnderecoController, GlobalExceptionHandler)
│   │   ├── service/        # Regras de negócio (UsuarioService, EnderecoService)
│   │   ├── repository/     # Acesso ao banco (UsuarioRepository, EnderecoRepository)
│   │   ├── entities/       # Entidades JPA (Usuario, Endereco)
│   │   └── dto/            # DTOs de transferência de dados
│   └── resources/
│       ├── application.properties
│       └── db/migration/   # Scripts Flyway (V1 usuario, V2 endereco)
└── test/
```

---

## Executando os testes

```bash
./mvnw test
```

---

## Observações

- O campo `cpf` é validado por tamanho e formato (11 dígitos, com ou sem máscara) e normalizado antes de ser salvo. Ainda não valida o dígito verificador real do CPF — considere adicionar a anotação `@CPF` (biblioteca Hibernate Validator BR) caso essa checagem seja necessária.
- O campo `estado` em endereço agora exige exatamente 2 letras, mas ainda não é validado contra a lista real de UFs brasileiras (ex.: "XX" passa na validação) — considere validar com um enum/lista de UFs se isso for importante.
- A exclusão de um usuário com endereços vinculados agora retorna `409 Conflict` de forma controlada (em vez de erro interno), mas o endereço vinculado ainda precisa ser removido manualmente antes de excluir o usuário — não há cascade delete implementado.
- Este projeto ainda não inclui o Maven Wrapper (`mvnw` / `mvnw.cmd` / `.mvn/wrapper/`). Antes de subir para o GitHub, gere-o localmente (com Maven já instalado) rodando:
  ```bash
  mvn -N wrapper:wrapper -Dmaven=3.9.9
  ```
  Isso cria os arquivos necessários para quem clonar o projeto poder rodar `./mvnw` sem precisar ter o Maven instalado globalmente.
