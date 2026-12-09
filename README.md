# Destiny — Back-end

API REST de um aplicativo de relacionamento (estilo *match*). Pessoas criam conta e perfil, definem preferências de busca, registram interações (like, dislike ou superlike) e, quando há match, trocam mensagens. O projeto também permite bloquear e denunciar usuários.

![Java](https://img.shields.io/badge/Java-25-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1-6DB33F)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36)

## Sumário

- [Documentação por integrante](#documentação-por-integrante)
- [Tecnologias](#tecnologias)
- [Arquitetura](#arquitetura)
- [Diagrama de classes](#diagrama-de-classes)
- [Como rodar](#como-rodar)
- [Endpoints](#endpoints)
- [Regras de negócio](#regras-de-negócio)
- [Decisões de modelagem](#decisões-de-modelagem)
- [Limitações conhecidas](#limitações-conhecidas)
- [Melhorias previstas](#melhorias-previstas)
- [Equipe](#equipe)

## Documentação por integrante

Cada integrante descreve, no próprio arquivo, as partes do código que desenvolveu, com os testes e prints correspondentes:

- [Isabella Chaves](docs/isabella.md): usuário, perfil, preferências, interação, match, mensagem, bloqueio, denúncia, foto e hobby.
- [Nohana Assis](docs/nohana.md): usuário, perfil, preferências, interação, match, mensagem, bloqueio, denúncia, foto e hobby.

## Tecnologias

| Item | Tecnologia |
|---|---|
| Linguagem | Java 25 |
| Framework | Spring Boot 4.1.1 (Spring Web MVC) |
| Persistência | Spring Data JPA + Hibernate |
| Banco de dados | MySQL 8 (`mysql-connector-j`) |
| Validação | Jakarta Bean Validation (`spring-boot-starter-validation`) |
| Senha | BCrypt (`spring-security-crypto`) |
| Build | Maven |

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
| Controller | `controller` | Recebe a requisição HTTP, valida o corpo com `@Valid` e chama o service. |
| Service | `service` | Concentra as regras de negócio: existência de registros, duplicidades, status e ordenação dos ids. |
| Repository | `repository` | Acesso ao banco com `JpaRepository`. |
| Entity | `entity` | Classes mapeadas para tabelas, com as anotações de validação e persistência. |
| Config | `config` | Configuração do bean `BCryptPasswordEncoder` (`SegurancaConfig`). |

### Estrutura de pastas

```text
Destiny/
├── pom.xml
├── README.md
├── docs/
│   ├── isabella.md
│   ├── nohana.md
│   └── prints/                  # prints dos testes, por entidade
└── src/main/java/com/destiny/
    ├── DestinyApplication.java
    ├── config/                  # SegurancaConfig (BCrypt)
    ├── controller/              # um controller por entidade
    ├── entity/                  # entidades e enums/
    ├── repository/              # um repository por entidade
    └── service/                 # regras de negócio
```

## Diagrama de classes

As entidades **não usam** `@ManyToOne` nem `@OneToMany`: elas se ligam apenas por **ids**, e as setas tracejadas indicam esse vínculo. A exceção é `PreferenciaBusca.generos`, que usa `@ElementCollection` (tabela própria `preferencia_genero`, com chave estrangeira para a preferência).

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
        RESOLVIDA
        CANCELADA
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

## Como rodar

**Requisitos:** JDK 25, Maven (ou o `mvnw` do projeto) e MySQL 8.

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

Não versione a senha real. Use um valor de exemplo no repositório e mantenha o arquivo local com a senha verdadeira.

**3. Rode**

```bash
./mvnw spring-boot:run        # Linux / macOS
mvnw.cmd spring-boot:run      # Windows
```

A API sobe em `http://localhost:8080`. Com `ddl-auto=update`, o Hibernate cria e atualiza as tabelas automaticamente.

## Endpoints

Envie `Content-Type: application/json` nas requisições com corpo. As rotas não têm prefixo. Datas no formato `yyyy-MM-dd`.

| Recurso | Rota | Métodos |
|---|---|---|
| Usuário | `/usuarios` | `GET`, `POST`, `PUT /{idUsuario}`, `DELETE /{idUsuario}` |
| Perfil | `/perfis` | `GET`, `POST`, `PUT /{idPerfil}`, `DELETE /{idPerfil}` |
| Preferências de busca | `/preferencias` | `GET`, `POST`, `PUT /{idPreferencia}`, `DELETE /{idPreferencia}` |
| Fotos | `/fotos` | `GET`, `POST`, `PUT /{idFoto}`, `DELETE /{idFoto}` |
| Hobbies | `/hobbies` | `GET`, `POST`, `PUT /{idHobby}`, `DELETE /{idHobby}` |
| Interações | `/interacoes` | `GET`, `POST`, `DELETE /{idInteracao}` |
| Matches | `/matches` | `GET`, `POST`, `DELETE /{idMatch}` |
| Mensagens | `/mensagens` | `GET`, `POST`, `PUT /{idMensagem}/visualizar`, `DELETE /{idMensagem}` |
| Bloqueios | `/bloqueios` | `GET`, `POST`, `DELETE /{idBloqueio}` |
| Denúncias | `/denuncias` | `GET`, `POST`, `PUT /{idDenuncia}`, `DELETE /{idDenuncia}` |

Não há `PUT` em interações, matches e bloqueios, porque esses registros não são alterados depois de criados. Para desfazer, exclui-se e cria-se de novo.

### Valores aceitos (enums)

| Campo | Valores |
|---|---|
| `genero` | `HOMEM`, `MULHER`, `NAO_BINARIO` |
| `tipo` (interação) | `LIKE`, `DISLIKE`, `SUPERLIKE` |
| `motivo` (denúncia) | `PERFIL_FALSO`, `ASSEDIO`, `CONTEUDO_IMPROPRIO`, `SPAM`, `MENOR_DE_IDADE`, `OUTRO` |
| `status` (denúncia) | `PENDENTE`, `EM_ANALISE`, `PROCEDENTE`, `IMPROCEDENTE`, `RESOLVIDA`, `CANCELADA` |

Os campos `signo`, `escolaridade`, `estadoProfissional`, `tipoRelacionamento` e `identidadeGenero` são texto livre, limitado a 100 caracteres. As opções são definidas pelo front-end.

### Códigos de resposta

| Status | Quando |
|---|---|
| `200` | Operação realizada |
| `400` | Corpo recusado pela validação (`@Valid`), antes de chegar ao service |
| `404` | Rota inexistente |
| `405` | Método HTTP não permitido naquela rota |
| `500` | Erro de regra de negócio ou de banco (ex.: `Match já existe`, `Usuário não existe`). O tratador de erros ainda não foi implementado, então esses casos aparecem como `500` e a mensagem fica no console. |

## Regras de negócio

| Módulo | Regra |
|---|---|
| Usuário | E-mail válido e único (`@Email`, `unique`). Senha entre 8 e 100 caracteres. Data de nascimento no passado (`@Past`). |
| Usuário | A senha é gravada com **BCrypt**, no cadastro e na alteração, e não aparece nas respostas. |
| Perfil | Só é criado se o usuário existir. Nome obrigatório (até 150 caracteres); gênero obrigatório; altura entre 100 e 250 cm. |
| Preferência | Só é criada se o usuário existir. Idade entre 18 e 99; distância positiva; altura entre 100 e 250 cm. |
| Interação | Origem e destino devem existir. Não é permitido interagir consigo mesmo. Não é permitido repetir a mesma interação (origem → destino). A direção inversa é aceita. |
| Match | Os dois usuários devem existir. Não é permitido dar match consigo mesmo. Os ids são ordenados (menor em `idUsuario1`) **antes** da verificação de duplicidade, então `(1, 2)` e `(2, 1)` são o mesmo match. |
| Mensagem | O remetente deve existir e fazer parte do match. O conteúdo não pode ser vazio (até 1000 caracteres). A mensagem nasce com `visualizadaEm` nulo. |
| Mensagem | `PUT /{id}/visualizar` grava a data apenas na primeira vez. Chamadas seguintes não alteram a data. |
| Bloqueio | Os dois usuários devem existir. Não é permitido repetir o mesmo par (bloqueador → bloqueado). A direção inversa é aceita. |
| Denúncia | Os dois usuários devem existir. Nasce `PENDENTE`. Só pode ser alterada ou excluída enquanto estiver `PENDENTE`. |
| Foto | O perfil deve existir. A URL é obrigatória (até 500 caracteres). |
| Geral | Alteração e exclusão verificam se o id existe antes de agir. |
| Geral | `criadoEm` é definido no service, no cadastro. Nunca é alterado no `PUT`. |

## Decisões de modelagem

| Decisão | Motivo |
|---|---|
| Ids no lugar de `@ManyToOne` e `@OneToMany` | Escopo da disciplina. A existência do registro referenciado é garantida pelo service, não pelo banco. |
| `criadoEm` definido no service | O cliente não controla a data de criação, e o `PUT` não a altera. |
| Match com ids ordenados | `(1, 2)` e `(2, 1)` representam o mesmo match. Gravar sempre o menor id primeiro torna a verificação de duplicidade simples. |
| Sem `PUT` em interação, match e bloqueio | São registros de eventos. Para desfazer, exclui-se e cria-se de novo. |
| Mensagem sem `PUT` de conteúdo | Depois de enviada, a mensagem não deve ser editada. A única atualização é a visualização. |
| Denúncia alterável só em `PENDENTE` | Preserva o histórico da moderação. |
| `Localizacao` como `@Embeddable` | Cidade, estado e coordenadas pertencem ao perfil e não precisam de tabela própria. |
| `generos` como `@ElementCollection` | Um conjunto de valores simples, sem entidade própria, guardado na tabela `preferencia_genero`. |
| Validação em duas camadas | `@Valid` no controller recusa dados mal formados. O service mantém as checagens de nulo e de existência, porque ele pode ser chamado por outro código. |
| BCrypt com `spring-security-crypto` | Protege a senha sem configurar Spring Security completo, que ficaria para a etapa de autenticação. |

## Limitações conhecidas

- **Sem autenticação.** O `idUsuario` vem do corpo ou da URL, e qualquer cliente pode agir em nome de outro usuário. A autenticação com JWT é a próxima etapa.
- **Privacidade de perfil.** Os campos `mostrarIdentidadeGenero` e `mostrarOrientacao` são salvos, mas a ocultação não é aplicada pelo back-end, e a listagem devolve todos os campos. Fica como responsabilidade do front-end até existir autenticação.
- **Erros aparecem como `500`.** Regras de negócio violadas retornam `500`, e a mensagem só aparece no console. Um `@RestControllerAdvice` resolveria isso.
- **Cadastro de usuário sem corpo na resposta.** `POST /usuarios` e `PUT /usuarios/{id}` ainda retornam vazio.
- **Sem chaves estrangeiras no banco.** Excluir um perfil não apaga as fotos dele, que ficam órfãs. O mesmo vale para os demais vínculos por id.
- **Auto-bloqueio e auto-denúncia são aceitos.** Interação e match já recusam o próprio id, mas bloqueio e denúncia ainda não fazem essa checagem.
- **Foto sem `idPerfil`.** Enviar `idPerfil` nulo gera erro de servidor, porque o service não confere o nulo antes de consultar o perfil.
- **Campo `fotos` e `idHobbies` no perfil.** `fotos` ainda existe na entidade e não é usado, e `idHobbies` não é preenchido pelo JSON. Os hobbies e as fotos têm CRUD próprio, mas não estão ligados ao perfil.
- **Idade mínima não é validada.** A regra de 18 anos não foi implementada no cadastro de usuário.
- **Preferências sem checagem de intervalo.** `idadeMinima <= idadeMaxima` e `alturaMinimaCm <= alturaMaximaCm` não são verificadas.
- **Match não é criado automaticamente.** Um like mútuo não gera match. O match é criado com `POST /matches`.
- **Hobbies não estão ligados ao perfil.** O CRUD de hobbies existe, mas não há tabela de ligação com `Perfil`.

## Melhorias previstas

- Tratamento centralizado de erros (`@RestControllerAdvice`), devolvendo `400`, `404` e `409` com mensagem clara.
- Autenticação com Spring Security e JWT, que também permite que o back-end decida o que cada usuário pode ver.
- Criação automática de match quando houver like mútuo.
- Busca de candidatos com base em `PreferenciaBusca`, excluindo bloqueados, o próprio usuário e perfis já interagidos.
- Cálculo de distância pela fórmula de Haversine, com a latitude e a longitude de `Localizacao`.
- Vínculo entre perfil e hobbies, com entidade de ligação `PerfilHobby`.
- Verificação de idade mínima de 18 anos e de intervalos em `PreferenciaBusca`.
- Chaves estrangeiras no banco, com regras de exclusão em cascata.
- Consultas no repository no lugar de `findAll()` seguido de filtro em Java, com paginação.
- Testes automatizados e CORS para um front-end no navegador.

## Equipe

- Isabella Chaves
- Nohana Assis
