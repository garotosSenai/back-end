# Destiny — Back-end

API REST de um aplicativo de relacionamento (estilo *match*). Pessoas criam conta e perfil, definem preferências de busca, curtem outros perfis e, quando existe um match, conversam por mensagens. Também há bloqueio e denúncia de usuários.

![Java](https://img.shields.io/badge/Java-25-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1-6DB33F)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36)

## Sumário

- [Tecnologias](#tecnologias)
- [Arquitetura](#arquitetura)
- [Diagrama de classes](#diagrama-de-classes)
- [Como rodar](#como-rodar)
- [Endpoints](#endpoints)
- [Regras de negócio](#regras-de-negócio)
- [Decisões de modelagem](#decisões-de-modelagem)
- [Testes realizados](#testes-realizados)
- [Melhorias previstas](#melhorias-previstas)
- [Equipe](#equipe)

## Tecnologias

| Item | Tecnologia |
|---|---|
| Linguagem | Java 25 |
| Framework | Spring Boot 4.1 (Spring Web) |
| Persistência | Spring Data JPA + Hibernate |
| Banco de dados | MySQL |
| Validação | Jakarta Bean Validation |
| Senha | BCrypt (`spring-security-crypto`) |
| Build | Maven |
| Testes manuais | Postman |

## Arquitetura

O projeto segue o padrão em camadas **Controller → Service → Repository**:

```mermaid
flowchart LR
    C[Cliente / Postman] --> CT[Controller]
    CT --> S[Service]
    S --> R[Repository]
    R --> DB[(MySQL)]
```

| Camada | Pasta | Responsabilidade |
|---|---|---|
| Controller | `controller` | Recebe a requisição HTTP, valida o JSON com `@Valid` e chama o service. |
| Service | `service` | Concentra as regras de negócio (existência de usuários, duplicidades, status). |
| Repository | `repository` | Acesso ao banco com `JpaRepository`. |
| Entity | `entity` | Classes mapeadas para tabelas, com as validações. |
| Config | `Config` | Configuração do BCrypt (`ConfigSenha`). |

### Estrutura de pastas

```text
back-end/
├── pom.xml
├── mvnw / mvnw.cmd
├── Prints/                      # prints dos testes
└── src/main/java/com/destiny/destiny/
    ├── DestinyApplication.java
    ├── Config/                  # ConfigSenha (BCrypt)
    ├── controller/              # Bloqueio, Denuncia, Foto, Hobby, Interacao,
    │                            # Match, Mensagem, Perfil, PreferenciaBusca, Usuario
    ├── entity/                  # entidades e enums/
    ├── repository/              # um repository por entidade
    └── service/                 # regras de negócio
```

![Estrutura do projeto no IntelliJ](Prints/02-estrutura-projeto.png)

*Estrutura do projeto: um controller, um service e um repository para cada entidade.*

## Diagrama de classes

As entidades **não usam** `@ManyToOne` nem `@OneToMany`: elas se ligam apenas por **ids**. As setas tracejadas abaixo indicam esse vínculo por id, com o nome do campo na seta.

```mermaid
classDiagram
    direction TB

    class Usuario {
        +Long idUsuario
        +String email
        +String senha
        +LocalDate dataNascimento
        +LocalDateTime criadoEm
        +boolean ativo
    }

    class Perfil {
        +Long idPerfil
        +Long idUsuario
        +String nome
        +Genero genero
        +String identidadeGenero
        +boolean mostrarIdentidadeGenero
        +String bio
        +Localizacao localizacao
        +Integer alturaCm
        +String signo
        +String escolaridade
        +String estadoProfissional
        +String orientacaoSexual
        +boolean mostrarOrientacao
        +String tipoRelacionamento
        +LocalDateTime criadoEm
    }

    class Localizacao {
        +String cidade
        +String estado
        +Double latitude
        +Double longitude
    }

    class PreferenciaBusca {
        +Long idPreferencia
        +Long idUsuario
        +Set~Genero~ generos
        +Integer idadeMinima
        +Integer idadeMaxima
        +Double distanciaMaximaKm
        +Integer alturaMinimaCm
        +Integer alturaMaximaCm
        +String signo
        +String escolaridade
        +String estadoProfissional
        +String tipoRelacionamento
    }

    class Foto {
        +Long idFoto
        +Long idPerfil
        +String url
        +LocalDateTime criadoEm
    }

    class Hobby {
        +Long idHobby
        +String nome
        +String categoria
        +String descricao
    }

    class Interacao {
        +Long idInteracao
        +Long idOrigem
        +Long idDestino
        +TipoInteracao tipo
        +LocalDateTime criadoEm
    }

    class Match {
        +Long idMatch
        +Long idUsuario1
        +Long idUsuario2
        +LocalDateTime criadoEm
        +boolean ativo
    }

    class Mensagem {
        +Long idMensagem
        +Long idMatch
        +Long idRemetente
        +String conteudo
        +LocalDateTime enviadaEm
        +LocalDateTime visualizadaEm
    }

    class Bloqueio {
        +Long idBloqueio
        +Long idBloqueador
        +Long idBloqueado
        +LocalDateTime criadoEm
    }

    class Denuncia {
        +Long idDenuncia
        +Long idDenunciante
        +Long idDenunciado
        +MotivoDenuncia motivo
        +String descricao
        +LocalDateTime criadoEm
        +StatusDenuncia status
    }

    class Genero {
        <<enumeration>>
        HOMEM
        MULHER
        NAO_BINARIO
    }

    class TipoInteracao {
        <<enumeration>>
        LIKE
        DISLIKE
        SUPERLIKE
    }

    class MotivoDenuncia {
        <<enumeration>>
        PERFIL_FALSO
        ASSEDIO
        CONTEUDO_IMPROPRIO
        SPAM
        MENOR_DE_IDADE
        OUTRO
    }

    class StatusDenuncia {
        <<enumeration>>
        PENDENTE
        EM_ANALISE
        PROCEDENTE
        IMPROCEDENTE
    }

    Perfil ..> Usuario : idUsuario
    PreferenciaBusca ..> Usuario : idUsuario
    Foto ..> Perfil : idPerfil
    Interacao ..> Usuario : idOrigem e idDestino
    Match ..> Usuario : idUsuario1 e idUsuario2
    Mensagem ..> Match : idMatch
    Mensagem ..> Usuario : idRemetente
    Bloqueio ..> Usuario : idBloqueador e idBloqueado
    Denuncia ..> Usuario : idDenunciante e idDenunciado

    Perfil *-- Localizacao : embutida

    Perfil ..> Genero
    PreferenciaBusca ..> Genero
    Interacao ..> TipoInteracao
    Denuncia ..> MotivoDenuncia
    Denuncia ..> StatusDenuncia
```

> **Observação:** `Hobby` ainda não está ligado a `Perfil`. O vínculo (entidade `PerfilHobby`) está nas melhorias previstas.

### Fluxo de uso da API

Cada etapa depende da anterior, porque as tabelas se ligam por id. O match é criado manualmente com `POST /matches`:

```mermaid
flowchart LR
    U[Usuário] --> P[Perfil]
    P --> PB[Preferências de busca]
    PB --> I[Interação: like / dislike]
    I -->|POST /matches| M[Match]
    M --> MS[Mensagens]
    U -.-> B[Bloqueio]
    U -.-> D[Denúncia]
```

## Como rodar

**Requisitos:** JDK 25, Maven (ou o `mvnw` do projeto) e MySQL.

**1. Crie o banco**

```sql
CREATE DATABASE destiny;
```

**2. Configure o `src/main/resources/application.properties`**

```properties
spring.application.name=destiny
spring.datasource.url=jdbc:mysql://localhost:3306/destiny
spring.datasource.username=root
spring.datasource.password=SUA_SENHA
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

**3. Rode**

```bash
./mvnw spring-boot:run        # Linux / macOS
mvnw.cmd spring-boot:run      # Windows
```

A API sobe em `http://localhost:8080`. Com `ddl-auto=update`, o Hibernate cria e atualiza as tabelas automaticamente:

![Hibernate criando as tabelas ao iniciar](Prints/01-hibernate-tabelas.png)

*Ao iniciar, o Hibernate aplica os `alter table` e o Tomcat sobe na porta 8080.*

## Endpoints

Envie `Content-Type: application/json` nas requisições com corpo. Datas no formato `yyyy-MM-dd`.

| Recurso | Rota base | Métodos |
|---|---|---|
| Usuários | `/usuario` | `GET`, `POST`, `PUT /{id}`, `DELETE /{id}` |
| Perfis | `/perfis` | `GET`, `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}` |
| Preferências de busca | `/preferencias` | `GET`, `POST`, `PUT /{id}`, `DELETE /{id}` |
| Hobbies | `/hobbies` | `GET`, `POST`, `PUT /{id}`, `DELETE /{id}` |
| Fotos | `/fotos` | `GET`, `POST`, `PUT /{id}`, `DELETE /{id}` |
| Interações | `/interacoes` | `GET`, `POST` |
| Matches | `/matches` | `GET`, `POST` |
| Mensagens | `/mensagens` | `GET`, `POST`, `PUT /{id}/visualizar`, `DELETE /{id}` |
| Bloqueios | `/bloqueios` | `GET`, `POST`, `DELETE /{id}` |
| Denúncias | `/denuncias` | `GET`, `POST`, `PUT /{id}`, `DELETE /{id}` |

### Exemplos de corpo

**Usuário** — `POST /usuario`

```json
{
  "email": "ana@email.com",
  "senha": "Senha@123",
  "dataNascimento": "2000-05-15"
}
```

**Perfil** — `POST /perfis`

```json
{
  "idUsuario": 1,
  "nome": "Ana",
  "genero": "MULHER",
  "bio": "Gosto de café e de trilhas",
  "localizacao": { "cidade": "São Paulo", "estado": "SP", "latitude": -23.55, "longitude": -46.63 },
  "alturaCm": 165,
  "tipoRelacionamento": "Namoro"
}
```

**Interação** — `POST /interacoes`

```json
{ "idOrigem": 1, "idDestino": 2, "tipo": "LIKE" }
```

**Match** — `POST /matches`

```json
{ "idUsuario1": 1, "idUsuario2": 2 }
```

**Mensagem** — `POST /mensagens` (e `PUT /mensagens/1/visualizar`, sem corpo, para marcar como lida)

```json
{ "idMatch": 1, "idRemetente": 1, "conteudo": "Olá, tudo bem?" }
```

**Denúncia** — `POST /denuncias`

```json
{ "idDenunciante": 1, "idDenunciado": 2, "motivo": "SPAM", "descricao": "Comportamento inadequado no chat" }
```

### Valores aceitos (enums)

| Campo | Valores |
|---|---|
| `genero` | `HOMEM`, `MULHER`, `NAO_BINARIO` |
| `tipo` (interação) | `LIKE`, `DISLIKE`, `SUPERLIKE` |
| `motivo` (denúncia) | `PERFIL_FALSO`, `ASSEDIO`, `CONTEUDO_IMPROPRIO`, `SPAM`, `MENOR_DE_IDADE`, `OUTRO` |
| `status` (denúncia) | `PENDENTE`, `EM_ANALISE`, `PROCEDENTE`, `IMPROCEDENTE` |

### Códigos de resposta

| Status | Quando |
|---|---|
| `200` | Operação realizada |
| `400` | Dado inválido (`@Valid`) |
| `404` | Rota inexistente |
| `405` | Verbo HTTP não existe naquela rota |
| `500` | Erro não tratado |

> **Limitação atual:** ainda não há um tratador global de erros (`@RestControllerAdvice`). Por isso, regras de negócio violadas (como duplicidade) retornam `500` com o corpo padrão do Spring. O tratador está nas [melhorias previstas](#melhorias-previstas).

## Regras de negócio

| Módulo | Regra |
|---|---|
| Usuário | E-mail válido, senha com no mínimo **8 caracteres** e data de nascimento no passado (`@Valid`). |
| Usuário | A senha é gravada com **BCrypt** e não é devolvida nas respostas. |
| Match | O service verifica antes de salvar e recusa o par repetido ("Match já existe"), mesmo informado em ordem invertida. O banco também barra a duplicidade (constraint). |
| Match | O menor id é sempre gravado em `idUsuario1`. |
| Match | É criado manualmente com `POST /matches`. A criação automática no like mútuo é uma melhoria prevista. |
| Interação | Não é permitido repetir a mesma interação (origem → destino). |
| Interação | A direção inversa é permitida: `(1 → 2)` e `(2 → 1)` coexistem. |
| Mensagem | O remetente precisa fazer parte do match. |
| Mensagem | Nasce não visualizada (`visualizadaEm` nulo). A data é gravada ao visualizar, só na primeira vez. |
| Denúncia | Nasce `PENDENTE`. Fora de `PENDENTE` (ex.: `EM_ANALISE`), não pode ser alterada nem excluída. |
| Geral | O service confere se o id existe antes de alterar ou excluir. |
| Geral | `criadoEm` é definido no service, e nunca alterado no `PUT`. |

## Decisões de modelagem

| Decisão | Motivo |
|---|---|
| Ids no lugar de `@ManyToOne` | Exigência da disciplina. A integridade (o id referenciado existe?) é garantida nos services. |
| `criadoEm` definido no service | O cliente não decide a data de criação, e o `PUT` nunca a altera. |
| Match com ids ordenados | O par 1-2 e o par 2-1 são o mesmo match; guardar o menor id primeiro evita duplicidade. |
| Sem `PUT` em bloqueio e interação | São registros de eventos. Para desfazer, remove-se o bloqueio. |
| `Localizacao` como `@Embeddable` | Cidade, estado e coordenadas pertencem ao perfil e não precisam de tabela própria. |
| BCrypt sem Spring Security completo | Protege a senha usando só `spring-security-crypto`, sem trancar os endpoints. |

## Testes realizados

Testes manuais feitos no Postman, conferindo o resultado no MySQL Workbench.

### 1. Cadastro de usuário com senha protegida

O cadastro retorna `200`:

![Cadastro de usuário](Prints/03-cadastro-usuario.png)

No banco, a senha é gravada como hash BCrypt (`$2a$`), nunca em texto puro:

![Senhas em hash BCrypt no MySQL](Prints/04-senha-bcrypt-myslq.png)

### 2. Validação recusando dado inválido

E-mail sem `@` e senha curta são recusados com `400 Bad Request`, o que mostra o `@Valid` funcionando:

![Validação de usuário inválido](Prints/05-validacao-usuario-invalido.png)

### 3. Match duplicado recusado

O primeiro `POST /matches` cria o match, e o `criado_em` é preenchido pelo service:

![Match criado](Prints/06-match-criado.png)

Repetir o mesmo par em **ordem invertida** (`idUsuario2: 2`, `idUsuario1: 1`) é recusado. Este print é de uma tentativa anterior à verificação no service: quem recusou foi a **constraint do banco**, o que mostra que a duplicidade é barrada em duas camadas (hoje o service verifica antes e responde "Match já existe"):

![Match duplicado recusado](Prints/7-match-duplicado-recusado.png)

O console mostra a causa nessa tentativa: o par é normalizado (menor id primeiro) e colide com o registro existente (`Duplicate entry`):

![Console com Duplicate entry](Prints/8-match-duplicado-console.png)

No banco, existe uma única linha para o par:

![Tabela matches com uma linha](Prints/9-matches-tabela.png)

### 4. Interação duplicada recusada e direção inversa aceita

`1 → 2` com `LIKE` é aceito:

![Interação 1 para 2](Prints/10-interacao-like-1para-2.png)

Repetir a mesma interação é recusado:

![Interação duplicada recusada](Prints/11-interacao-duplicada-recusada.png)

A direção inversa (`2 → 1`) é aceita:

![Interação 2 para 1](Prints/12-interacao-like-2-para-1.png)

No banco, `(1 → 2)` e `(2 → 1)` coexistem:

![Tabela interacao](Prints/13-interacoes-tabela.png)

Com likes dos dois lados, continua existindo um único match. O match deste teste foi criado manualmente com `POST /matches`, porque a criação automática no like mútuo ainda não foi implementada:

![Matches após like mútuo](Prints/14-matches-apos-like-mutuo.png)

### 5. Mensagens

Mensagem enviada por um participante do match nasce **não visualizada** (`visualizadaEm: null`):

![Mensagem válida](Prints/15-mensagem-valida.png)

`PUT /mensagens/1/visualizar` grava `visualizadaEm`:

![Mensagem visualizada](Prints/16-mensagem-visualizada.png)

<!--
PRINTS PENDENTES: apague os comentários e coloque a imagem na pasta Prints quando tiver.

### Match duplicado com a mensagem atual

POST /matches repetido, mostrando a mensagem "Match já existe".

![Match já existe](Prints/17-match-ja-existe.png)

### Remetente fora do match recusado

POST /mensagens com um idRemetente que não participa do match deve ser recusado.

![Remetente fora do match](Prints/18-mensagem-remetente-fora.png)

### Visualização grava a data só na primeira vez

Duas chamadas de PUT /mensagens/{id}/visualizar e um SELECT visualizada_em FROM mensagem mostrando que a data não mudou.

![Visualização só na primeira vez](Prints/19-visualizacao-primeira-vez.png)

### Denúncia em análise protegida

Uma denúncia em EM_ANALISE recusando PUT e DELETE.

![Denúncia em análise](Prints/20-denuncia-em-analise.png)

### Exclusão de registro inexistente

DELETE com id que não existe, devolvendo erro.

![Delete inexistente](Prints/21-delete-inexistente.png)
-->

### Resumo

| # | Cenário | Resultado | Print |
|---|---|---|---|
| 1 | Cadastro de usuário | `200`, senha gravada com BCrypt | 03, 04 |
| 2 | E-mail sem `@` / senha curta | `400` | 05 |
| 3 | Match duplicado (ordem invertida) | Recusado, uma única linha no banco | 06 a 09 |
| 4 | Interação repetida / direção inversa | Repetida recusada, inversa aceita | 10 a 14 |
| 5 | Mensagem e visualização | Nasce não visualizada; `PUT` grava a data | 15, 16 |

## Melhorias previstas

- **Tratamento centralizado de erros** (`@RestControllerAdvice`), devolvendo `400`, `404` ou `409` com mensagem clara, em vez de `500` nos casos de duplicidade e regra de negócio.
- **Criar o match automaticamente** quando houver like mútuo, no registro da interação.
- **Vincular hobbies a perfis** (entidade de ligação `PerfilHobby`, com `idPerfil` e `idHobby`).
- Autenticação com Spring Security e JWT, o que também resolve a privacidade do perfil.
- Trocar `findAll()` + `stream()` por consultas no repository e adicionar paginação.
- Testes automatizados e CORS para um front-end no navegador.

## Equipe

- Nohana Assis
- Isabella Chaves
- Pedro Henrique Soares
- Laraynny Dalylla
- Carlos Henrique
