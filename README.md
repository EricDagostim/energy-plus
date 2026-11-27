# Energy+

API REST para monitoramento do consumo de energia elétrica de clientes e suas unidades consumidoras.

Projeto final da disciplina de Backend (2026.2).

## Tema

**Energia e Sustentabilidade ⚡**

## Aplicação

O Energy+ é um serviço backend que centraliza o cadastro de clientes, das suas unidades consumidoras (casas, comércios, indústrias, propriedades rurais) e das leituras periódicas do medidor de energia. A partir das leituras, a API calcula o consumo em kWh de cada período e o valor estimado da conta com base na tarifa aplicada à unidade.

A ideia é que qualquer cliente HTTP (um app, um painel web, um sistema de cooperativa) consiga consultar o histórico de consumo, filtrar por período e comparar unidades.

## Problema

Hoje o consumidor só descobre que gastou mais energia quando a fatura chega, ou seja, quando já não dá mais para fazer nada naquele mês. Quem tem mais de um imóvel (ou uma empresa com várias unidades) tem ainda mais dificuldade, porque as informações ficam espalhadas em contas diferentes.

O Energy+ resolve isso permitindo registrar leituras do medidor a qualquer momento (não só no dia do faturamento), acompanhar a evolução do consumo e saber quanto aquela energia deve custar antes da conta chegar. Isso ajuda a identificar desperdícios, equipamentos com problema e mudanças de hábito que reduzem o consumo.

## Integrantes

| Integrante | Papel |
|---|---|
| Éric Dagostim | Líder técnico: estrutura do projeto, configuração do banco de dados (PostgreSQL + Docker), camada Repository e revisão dos pull requests |
| Gabriel Dagostim | Entidades `Cliente` e `UnidadeConsumidora`: CRUD, DTOs de entrada e saída e validação dos dados |
| João Paulo Votri | Entidades `Leitura` e `Tarifa`: CRUD, paginação, filtros, ordenação e tratamento de erros HTTP |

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

**Tarifa**: valor cobrado por kWh para uma classe de consumo em um período de vigência.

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
| tarifa | Tarifa | Tarifa usada no cálculo do valor estimado |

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
- **Tarifa 1:N UnidadeConsumidora**: uma tarifa pode ser aplicada a várias unidades; cada unidade usa uma tarifa por vez.

### Diagrama UML inicial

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
    Tarifa "1" --> "0..*" UnidadeConsumidora : é aplicada a
```

### Regras de negócio iniciais

- Não podem existir dois clientes com o mesmo documento ou e-mail (409 Conflict).
- Não podem existir duas unidades com o mesmo código de instalação (409 Conflict).
- A tarifa de uma unidade deve ser da mesma classe de consumo da unidade (422 Unprocessable Entity).
- Uma unidade só pode ter uma leitura por data (409 Conflict).
- O valor do medidor não pode ser menor que o da leitura anterior da mesma unidade (422 Unprocessable Entity).
- O consumo da leitura é calculado pela API; na primeira leitura de uma unidade o consumo é zero.
- O valor estimado de um período é `consumoKwh × valorKwh` da tarifa da unidade.
- Não é possível excluir um cliente que ainda tem unidades, nem uma tarifa que está em uso (409 Conflict).

### Endpoints previstos

| Recurso | Rotas |
|---|---|
| Clientes | `GET /clientes`, `GET /clientes/{id}`, `POST /clientes`, `PUT /clientes/{id}`, `DELETE /clientes/{id}` |
| Unidades consumidoras | `GET /unidades`, `GET /unidades/{id}`, `POST /unidades`, `PUT /unidades/{id}`, `DELETE /unidades/{id}` |
| Leituras | `GET /leituras`, `GET /leituras/{id}`, `POST /leituras`, `PUT /leituras/{id}`, `DELETE /leituras/{id}` |
| Tarifas | `GET /tarifas`, `GET /tarifas/{id}`, `POST /tarifas`, `PUT /tarifas/{id}`, `DELETE /tarifas/{id}` |

As listagens terão paginação (`page`, `size`), ordenação (`sort=campo,asc|desc`) e filtros, por exemplo:

- `GET /clientes?nome=silva&tipo=PESSOA_FISICA&sort=nome,asc`
- `GET /unidades?cidade=Criciúma&classe=RESIDENCIAL&clienteId=1`
- `GET /leituras?unidadeId=3&dataInicio=2026-01-01&dataFim=2026-06-30&sort=dataLeitura,desc`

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

### Respostas esperadas

| Situação | Status |
|---|---|
| Cadastro, criação de unidade ou de leitura | 201 |
| Login, listagem, consulta e alteração dos próprios recursos | 200 |
| Requisição sem token ou com token inválido | 401 |
| Login com e-mail ou senha incorretos | 401 |
| Consultar, alterar ou lançar leitura em unidade de outro cliente | 403 |
| Unidade inexistente | 404 |
