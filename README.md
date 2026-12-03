# Energy+

API REST para monitoramento do consumo de energia elétrica de clientes e suas unidades consumidoras.

Projeto final da disciplina de Backend (2026.2).

## Tema

**Energia e Sustentabilidade ⚡**

## Aplicação

O Energy+ é um serviço backend que centraliza o cadastro de clientes, das suas unidades consumidoras (casas, comércios, indústrias, propriedades rurais) e das leituras periódicas do medidor de energia. A partir das leituras, a API calcula o consumo em kWh de cada período. A API também mantém o cadastro das tarifas de energia por classe de consumo e período de vigência.

A ideia é que qualquer cliente HTTP (um app, um painel web, um sistema de cooperativa) consiga consultar o histórico de consumo, filtrar por período e comparar unidades.

## Problema

Hoje o consumidor só descobre que gastou mais energia quando a fatura chega, ou seja, quando já não dá mais para fazer nada naquele mês. Quem tem mais de um imóvel (ou uma empresa com várias unidades) tem ainda mais dificuldade, porque as informações ficam espalhadas em contas diferentes.

O Energy+ resolve isso permitindo registrar leituras do medidor a qualquer momento (não só no dia do faturamento), acompanhar a evolução do consumo e consultar a tarifa vigente da sua classe de consumo antes de a conta chegar. Isso ajuda a identificar desperdícios, equipamentos com problema e mudanças de hábito que reduzem o consumo.

## Integrantes

| Integrante | Papel |
|---|---|
| Éric Dagostim | Líder técnico: estrutura do projeto, configuração do banco de dados (PostgreSQL + Docker), camada Repository, autenticação JWT, entidade `Tarifa`, listagem de clientes e revisão dos pull requests |
| Gabriel Dagostim | Entidades `Cliente` e `UnidadeConsumidora`: CRUD, DTOs de entrada e saída e validação dos dados |
| João Paulo Votri | Entidade `Leitura`: CRUD, paginação, filtros, ordenação e tratamento de erros HTTP |

A documentação (README) e a carta-desafio são divididas entre os três.

## Tecnologias

- Java 21
- Spring Boot (Spring Web, Spring Data JPA, Bean Validation)
- Spring Security com OAuth2 Resource Server (autenticação por JWT)
- PostgreSQL
- Docker e Docker Compose (para subir o banco localmente)
- Maven
- Postman/Insomnia para testes das requisições

## Domínio

### Entidades

**Cliente**: pessoa física ou jurídica titular de uma ou mais unidades consumidoras.

| Atributo | Tipo | Observação |
|---|---|---|
| id | Long | Identificador gerado pelo banco |
| nome | String | Obrigatório |
| documento | String | CPF ou CNPJ, obrigatório e único |
| tipo | TipoCliente | `PESSOA_FISICA` ou `PESSOA_JURIDICA` |
| email | String | Obrigatório e único |
| telefone | String | Opcional |
| dataCadastro | LocalDateTime | Preenchida automaticamente |

**Tarifa**: valor cobrado por kWh para uma classe de consumo em um período de vigência. É uma tabela de referência independente: nesta versão ela não fica vinculada às unidades.

| Atributo | Tipo | Observação |
|---|---|---|
| id | Long | Identificador gerado pelo banco |
| nome | String | Ex.: "Residencial B1 2026" |
| classe | ClasseConsumo | Classe de consumo a que a tarifa se aplica |
| valorKwh | BigDecimal | Maior que zero |
| vigenciaInicio | LocalDate | Obrigatório |
| vigenciaFim | LocalDate | Opcional; quando informado, deve ser posterior ao início |

**UnidadeConsumidora**: imóvel com medidor de energia (casa, loja, fábrica, propriedade rural).

| Atributo | Tipo | Observação |
|---|---|---|
| id | Long | Identificador gerado pelo banco |
| codigoInstalacao | String | Código do medidor/instalação, obrigatório e único |
| logradouro | String | Obrigatório |
| numero | String | Obrigatório |
| cidade | String | Obrigatório |
| uf | String | Sigla com 2 letras |
| cep | String | 8 dígitos |
| classe | ClasseConsumo | `RESIDENCIAL`, `COMERCIAL`, `INDUSTRIAL` ou `RURAL` |
| tipoLigacao | TipoLigacao | `MONOFASICA`, `BIFASICA` ou `TRIFASICA` |
| ativa | Boolean | Indica se a unidade está ligada |
| cliente | Cliente | Titular da unidade |

**Leitura**: registro do valor exibido no medidor em uma data.

| Atributo | Tipo | Observação |
|---|---|---|
| id | Long | Identificador gerado pelo banco |
| dataLeitura | LocalDate | Não pode ser uma data futura |
| valorMedidor | BigDecimal | Valor acumulado mostrado no medidor (kWh) |
| consumoKwh | BigDecimal | Calculado pela API: diferença para a leitura anterior da mesma unidade |
| tipo | TipoLeitura | `REAL` (feita no medidor) ou `ESTIMADA` |
| observacao | String | Opcional |
| unidadeConsumidora | UnidadeConsumidora | Unidade a que a leitura pertence |

### Relacionamentos

- **Cliente 1:N UnidadeConsumidora**: um cliente pode ter várias unidades consumidoras; cada unidade pertence a um único cliente.
- **UnidadeConsumidora 1:N Leitura**: uma unidade possui o histórico de leituras do seu medidor; cada leitura pertence a uma única unidade.
- **Tarifa**: entidade independente, consultada por classe de consumo e data de vigência.

### Diagrama UML

A imagem `docs/uml-inicial.png` é a primeira versão, entregue na E1. O diagrama abaixo reflete o código atual.

```mermaid
classDiagram
    direction LR

    class Cliente {
        Long id
        String nome
        String documento
        TipoCliente tipo
        String email
        String telefone
        LocalDateTime dataCadastro
    }

    class UnidadeConsumidora {
        Long id
        String codigoInstalacao
        String logradouro
        String numero
        String cidade
        String uf
        String cep
        ClasseConsumo classe
        TipoLigacao tipoLigacao
        Boolean ativa
    }

    class Leitura {
        Long id
        LocalDate dataLeitura
        BigDecimal valorMedidor
        BigDecimal consumoKwh
        TipoLeitura tipo
        String observacao
    }

    class Tarifa {
        Long id
        String nome
        ClasseConsumo classe
        BigDecimal valorKwh
        LocalDate vigenciaInicio
        LocalDate vigenciaFim
    }

    class TipoCliente {
        <<enumeration>>
        PESSOA_FISICA
        PESSOA_JURIDICA
    }

    class ClasseConsumo {
        <<enumeration>>
        RESIDENCIAL
        COMERCIAL
        INDUSTRIAL
        RURAL
    }

    class TipoLigacao {
        <<enumeration>>
        MONOFASICA
        BIFASICA
        TRIFASICA
    }

    class TipoLeitura {
        <<enumeration>>
        REAL
        ESTIMADA
    }

    Cliente "1" --> "0..*" UnidadeConsumidora : possui
    UnidadeConsumidora "1" --> "0..*" Leitura : registra
```

### Regras de negócio

- Não podem existir dois clientes com o mesmo documento ou e-mail (409 Conflict).
- Não podem existir duas unidades com o mesmo código de instalação (409 Conflict).
- Uma unidade só pode ter uma leitura por data (409 Conflict).
- O valor do medidor não pode ser menor que o da leitura anterior da mesma unidade (422 Unprocessable Entity).
- O valor do medidor também não pode ser maior que o da leitura seguinte da mesma unidade (422 Unprocessable Entity).
- Ao criar, alterar ou excluir uma leitura, o consumo da leitura seguinte é recalculado pela API.
- A leitura não pode ser transferida para outra unidade consumidora (422 Unprocessable Entity).
- O consumo da leitura é calculado pela API; na primeira leitura de uma unidade o consumo é zero.
- Não é possível excluir um cliente que ainda tem unidades (409 Conflict).
- Quando a tarifa tem fim de vigência, ele deve ser posterior ao início (422 Unprocessable Entity).
- O valor do kWh da tarifa deve ser maior que zero (400 Bad Request).

## Endpoints

| Recurso | Rotas |
|---|---|
| Autenticação | `POST /auth/register`, `POST /auth/login` |
| Clientes | `GET /clientes`, `GET /clientes/{id}`, `PUT /clientes/{id}`, `DELETE /clientes/{id}` |
| Unidades consumidoras | `GET /unidades`, `GET /unidades/{id}`, `POST /unidades`, `PUT /unidades/{id}`, `DELETE /unidades/{id}` |
| Leituras | `GET /leituras`, `GET /leituras/{id}`, `POST /leituras`, `PUT /leituras/{id}`, `DELETE /leituras/{id}` |
| Tarifas | `GET /tarifas`, `GET /tarifas/{id}`, `POST /tarifas`, `PUT /tarifas/{id}`, `DELETE /tarifas/{id}` |

O cliente é criado pelo `POST /auth/register`. Todas as outras rotas exigem o token (ver [Autenticação](#autenticação)).

- Cada cliente só lê e altera o próprio cadastro, as próprias unidades e as leituras delas.
- `GET /clientes` lista todos os clientes, mas devolve só `id`, `nome` e `tipo`. Documento, e-mail e telefone aparecem apenas em `GET /clientes/{id}`, para o próprio cliente.
- As tarifas são uma tabela de referência: qualquer cliente autenticado pode consultar e manter.

## Paginação, filtros e ordenação

Todas as listagens são paginadas com `page` (começa em 0) e `size`, e aceitam `sort=campo,asc|desc`.

| Listagem | Filtros | Ordenação padrão |
|---|---|---|
| `GET /clientes` | `nome` (parte do nome, sem diferenciar maiúsculas), `tipo` | `nome` crescente |
| `GET /unidades` | (apenas as unidades do cliente autenticado) | `id` crescente |
| `GET /leituras` | `unidadeId` | `dataLeitura` decrescente |
| `GET /tarifas` | `classe`, `vigenteEm` (data dentro da vigência) | `vigenciaInicio` decrescente |

Exemplos:

```bash
curl "http://localhost:8080/clientes?nome=silva&tipo=PESSOA_FISICA&sort=nome,asc" -H "Authorization: Bearer $TOKEN"
curl "http://localhost:8080/tarifas?classe=RESIDENCIAL&vigenteEm=2026-11-01" -H "Authorization: Bearer $TOKEN"
curl "http://localhost:8080/leituras?unidadeId=1&page=0&size=5&sort=dataLeitura,desc" -H "Authorization: Bearer $TOKEN"
```

Formato da resposta paginada (`GET /tarifas?classe=RESIDENCIAL&vigenteEm=2026-11-01`):

```json
{
  "content": [
    {
      "id": 1,
      "nome": "Residencial B1 2026",
      "classe": "RESIDENCIAL",
      "valorKwh": 0.7865,
      "vigenciaInicio": "2026-01-01",
      "vigenciaFim": "2026-12-31"
    }
  ],
  "page": { "size": 10, "number": 0, "totalElements": 1, "totalPages": 1 }
}
```

## DTOs, validação e erros

Cada entidade tem um DTO de entrada (`XRequestDto`) e um de saída (`XResponseDto`), escritos como `record`. A entrada é validada com Bean Validation e a conversão entre entidade e DTO fica em um mapper (`@Component`). Nenhum DTO de saída tem a senha ou o hash.

Os erros são tratados em um `@RestControllerAdvice` e seguem o formato `ProblemDetail`.

Campo inválido (`POST /tarifas` com nome vazio, valor zero e sem início de vigência):

```json
{
  "type": "about:blank",
  "title": "Dados inválidos",
  "status": 400,
  "detail": "Um ou mais campos são inválidos",
  "instance": "/tarifas",
  "erros": {
    "valorKwh": "deve ser maior que 0",
    "nome": "não deve estar em branco",
    "vigenciaInicio": "não deve ser nulo"
  }
}
```

Regra de negócio violada (`POST /tarifas` com o fim da vigência antes do início):

```json
{
  "type": "about:blank",
  "title": "Regra de negócio violada",
  "status": 422,
  "detail": "O fim da vigência deve ser posterior ao início",
  "instance": "/tarifas"
}
```

| Status | Quando |
|---|---|
| 200 / 201 / 204 | Consulta ou alteração, criação e exclusão bem-sucedidas |
| 400 | Dados inválidos no corpo |
| 401 | Sem token, token inválido ou login incorreto |
| 403 | Recurso de outro cliente |
| 404 | Recurso inexistente |
| 409 | Documento, e-mail, código de instalação ou data de leitura repetidos |
| 422 | Regra de negócio violada |

## Carta-desafio

A carta sorteada para a equipe foi **autenticação e autorização** ([issue #1](https://github.com/EricDagostim/energy-plus/issues/1)).

> Como cliente de uma distribuidora, quero acessar apenas as minhas unidades consumidoras e as leituras delas.

Critérios de aceite:

- O cadastro e o login devolvem uma credencial; sem ela, ou com ela inválida, a resposta é 401.
- O cliente só lista, lê e altera as próprias unidades e leituras; acessar a unidade de outro cliente retorna 403.
- A senha nunca aparece em texto puro, em log ou no corpo da resposta, e o README explica como obter e usar a credencial.

A implementação usa JWT assinado com HS256 (Spring Security com OAuth2 Resource Server) e senha guardada com BCrypt. O uso está descrito em [Autenticação](#autenticação).

## Entregas

| Entrega | Data | Situação |
|---|---|---|
| E1: repositório, tema, integrantes, domínio e UML inicial | 19/11 | Entregue |
| E2: API base com CRUD e requisitos obrigatórios | 26/11 | Em andamento |
| E3: carta-desafio, extras, documentação final e apresentação | 03/12 | Pendente |

## Como executar

Pré-requisitos: Java 21 e Docker.

1. Suba o banco de dados:

```bash
docker compose up -d
```

2. Gere um segredo para assinar os tokens (mínimo de 256 bits, em Base64) e inicie a API:

```bash
export JWT_SECRET=$(openssl rand -base64 32)
./mvnw spring-boot:run
```

A API sobe em `http://localhost:8080`. Sem a variável `JWT_SECRET` a aplicação não inicia.

### Variáveis de ambiente

| Variável | Padrão | Descrição |
|---|---|---|
| `JWT_SECRET` | (obrigatória) | Segredo usado para assinar e validar os tokens JWT (HS256), em Base64 |
| `JWT_EXPIRACAO_SEGUNDOS` | `3600` | Tempo de validade do token |
| `DB_URL` | `jdbc:postgresql://localhost:5432/energyplus` | URL do banco |
| `DB_USERNAME` | `energyplus` | Usuário do banco |
| `DB_PASSWORD` | `energyplus` | Senha do banco |

## Autenticação

Todas as rotas exigem um token JWT, exceto `POST /auth/register` e `POST /auth/login`.

- Sem token, ou com token inválido/expirado, a resposta é **401 Unauthorized**.
- Cada cliente só enxerga e altera as próprias unidades consumidoras e as leituras delas. Acessar uma unidade de outro cliente retorna **403 Forbidden**.
- A senha é armazenada apenas como hash BCrypt e nunca é devolvida nas respostas.

### 1. Cadastrar e receber o token

```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"nome":"Ana Souza","documento":"12345678901","tipo":"PESSOA_FISICA","email":"ana@email.com","senha":"senhaForte123"}'
```

Resposta `201 Created`:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tipo": "Bearer",
  "expiraEmSegundos": 3600,
  "cliente": { "id": 1, "nome": "Ana Souza", "email": "ana@email.com", "...": "..." }
}
```

### 2. Fazer login (quando o token expirar)

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"ana@email.com","senha":"senhaForte123"}'
```

Devolve `200 OK` com o mesmo formato. E-mail ou senha errados retornam `401`.

### 3. Usar o token

Envie o token no cabeçalho `Authorization` com o prefixo `Bearer`:

```bash
TOKEN="eyJhbGciOiJIUzI1NiJ9..."

curl http://localhost:8080/unidades -H "Authorization: Bearer $TOKEN"
```

A unidade é vinculada automaticamente ao cliente do token, então o corpo não leva `clienteId`:

```bash
curl -X POST http://localhost:8080/unidades \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"codigoInstalacao":"INST-001","logradouro":"Rua A","numero":"10","cidade":"Criciúma","uf":"SC","cep":"88800000","classe":"RESIDENCIAL","tipoLigacao":"MONOFASICA","ativa":true}'

curl -X POST http://localhost:8080/leituras \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"unidadeId":1,"dataLeitura":"2026-11-01","valorMedidor":1185.5,"tipo":"REAL"}'

curl "http://localhost:8080/leituras?unidadeId=1" -H "Authorization: Bearer $TOKEN"
```

O cliente também consulta, corrige e exclui o próprio cadastro, e exclui as unidades dele. O `PUT` do cliente não aceita senha:

```bash
curl http://localhost:8080/clientes/1 -H "Authorization: Bearer $TOKEN"

curl -X PUT http://localhost:8080/clientes/1 \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"nome":"Ana Souza","documento":"12345678901","tipo":"PESSOA_FISICA","email":"ana@email.com","telefone":"48999999999"}'

curl -X DELETE http://localhost:8080/unidades/1 -H "Authorization: Bearer $TOKEN"

curl -X DELETE http://localhost:8080/clientes/1 -H "Authorization: Bearer $TOKEN"
```

### Respostas esperadas

| Situação | Status |
|---|---|
| Cadastro, criação de unidade ou de leitura | 201 |
| Login, listagem, consulta e alteração dos próprios recursos | 200 |
| Requisição sem token ou com token inválido | 401 |
| Login com e-mail ou senha incorretos | 401 |
| Consultar, alterar ou lançar leitura em unidade de outro cliente | 403 |
| Unidade inexistente | 404 |
| Exclusão de leitura | 204 |
| Data de leitura repetida na mesma unidade | 409 |
| Valor do medidor fora do intervalo entre leituras | 422 |

### 4. Consultar, alterar e excluir leituras

As rotas de leitura operam apenas sobre as unidades do cliente autenticado:

| Rota | Descrição | Respostas |
|---|---|---|
| `GET /leituras/{id}` | Consulta uma leitura | 200, 403, 404 |
| `PUT /leituras/{id}` | Corrige data, valor do medidor, tipo e observação | 200, 400, 403, 404, 409, 422 |
| `DELETE /leituras/{id}` | Exclui uma leitura | 204, 403, 404 |

- O `unidadeId` é obrigatório no corpo do `PUT`, mas deve ser igual ao da leitura; a leitura não pode ser transferida para outra unidade.
- Ao criar uma leitura entre duas existentes, o consumo da leitura seguinte é recalculado.
- Ao alterar uma leitura, o consumo dela e o da seguinte são recalculados. Ao excluir, o consumo da seguinte é recalculado.
- O valor do medidor deve ficar entre o da leitura anterior e o da seguinte; caso contrário, a resposta é 422.

### 5. Respostas de erro de autenticação e autorização

As respostas 401 e 403 usam `ProblemDetail` e `Content-Type: application/problem+json`. O 401 mantém o cabeçalho `WWW-Authenticate: Bearer`.

Requisição sem token:

```bash
curl -i http://localhost:8080/leituras
```

```http
HTTP/1.1 401
Content-Type: application/problem+json
WWW-Authenticate: Bearer

{
  "type": "about:blank",
  "title": "Não autorizado",
  "status": 401,
  "detail": "Autenticação necessária",
  "instance": "/leituras"
}
```

Token inválido ou expirado:

```json
{
  "type": "about:blank",
  "title": "Não autorizado",
  "status": 401,
  "detail": "Token inválido ou expirado",
  "instance": "/leituras"
}
```

Leitura de outro cliente:

```json
{
  "type": "about:blank",
  "title": "Acesso negado",
  "status": 403,
  "detail": "A leitura não pertence ao cliente autenticado",
  "instance": "/leituras/1"
}
```
| Consultar, alterar ou excluir o cadastro de outro cliente | 403 |
| Excluir unidade de outro cliente | 403 |
| Cliente inexistente | 404 |
| Excluir o próprio cliente ou uma unidade sem impedimentos | 204 |
| Alterar cliente com e-mail ou documento de outro cliente | 409 |
| Excluir cliente que ainda tem unidades | 409 |
| Excluir unidade que já tem leituras | 409 |
