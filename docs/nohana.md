# Nohana Assis — Back-end

Partes do back-end desenvolvidas por mim no projeto Destiny (branch `nohana`). O README geral, com arquitetura, endpoints e regras, está em [`README.md`](README.md).

GitHub: [@nohanaassis-ui](https://github.com/nohanaassis-ui)

## Escopo do meu trabalho

| Entidade | Controller | Service | Repository |
|---|---|---|---|
| Usuário | `UsuarioController` | `UsuarioService` | `UsuarioRepository` |
| Perfil | `PerfilController` | `PerfilService` | `PerfilRepository` |
| Preferência de busca | `PreferenciaBuscaController` | `PreferenciaBuscaService` | `PreferenciaBuscaRepository` |
| Interação | `InteracaoController` | `InteracaoService` | `InteracaoRepository` |
| Match | `MatchController` | `MatchService` | `MatchRepository` |
| Mensagem | `MensagemController` | `MensagemService` | `MensagemRepository` |
| Bloqueio | `BloqueioController` | `BloqueioService` | `BloqueioRepository` |
| Denúncia | `DenunciaController` | `DenunciaService` | `DenunciaRepository` |
| Foto | `FotoController` | `FotoService` | `FotoRepository` |
| Hobby | `HobbyController` | `HobbyService` | `HobbyRepository` |

Além disso, desenvolvi a configuração de senha (`ConfigSenha`) e as validações de entrada das entidades.

## Decisões que tomei

- **Ids no lugar de `@ManyToOne`.** Por exigência da disciplina, as entidades se ligam só por id. A integridade (o id referenciado existe?) é conferida nos services.
- **`criadoEm` definido no service.** O cliente não decide a data de criação, e o `PUT` nunca a altera.
- **Ordenação dos ids no match.** O menor id sempre vai para `idUsuario1`, e a verificação de duplicidade acontece **depois** da ordenação. Assim, os pares `(5, 2)` e `(2, 5)` são tratados como o mesmo match.
- **Duplicidade em interação** é verificada pela ordem da origem e do destino. Ao contrário do match, a direção importa: `(1 → 2)` e `(2 → 1)` são registros diferentes.
- **Mensagem com visualização separada.** A leitura é um endpoint próprio, `PUT /mensagens/{id}/visualizar`, que grava a data só na primeira vez.
- **Denúncia travada por status.** Só é alterada ou excluída enquanto estiver `PENDENTE`, para preservar o histórico da moderação.
- **Validação em duas camadas.** `@Valid` no controller recusa dados mal formados. O service mantém as checagens de nulo e de existência, porque pode ser chamado por outro código.
- **BCrypt sem Spring Security completo.** Usei só o `spring-security-crypto`, para proteger a senha sem configurar autenticação, que fica para a próxima etapa.

## Testes realizados

Testes manuais no Postman, com o resultado conferido no MySQL Workbench. Os prints estão na pasta [`prints/`](prints/).

### Ambiente

Ao iniciar, o Hibernate cria e atualiza as tabelas, e o Tomcat sobe na porta 8080:

![Hibernate criando as tabelas](prints/01-hibernate-tabelas.png)

Estrutura do projeto no IntelliJ:

![Estrutura do projeto](prints/02-estrutura-projeto.png)

### Usuário

O cadastro retorna `200`:

![Cadastro de usuário](prints/03-cadastro-usuario.png)

No MySQL, a senha está gravada como hash BCrypt (`$2a$10$`), e não em texto puro:

![Senhas em hash BCrypt no MySQL](prints/04-senha-bcrypt-myslq.png)

E-mail sem `@` e senha curta são recusados com `400`:

![Validação recusando dado inválido](prints/05-validacao-usuario-invalido.png)

### Match

O match é criado com os ids ordenados, e o `criado_em` é preenchido pelo service:

![Match criado](prints/06-match-criado.png)

O par em ordem invertida (`idUsuario2: 2`, `idUsuario1: 1`) é recusado (`500`). Este print é de uma tentativa anterior à verificação no service, em que quem recusou foi a constraint do banco. Hoje o service verifica antes de salvar e responde "Match já existe":

![Match duplicado recusado](prints/7-match-duplicado-recusado.png)
![Console com Duplicate entry](prints/8-match-duplicado-console.png)

No banco, existe uma única linha para o par:

![Tabela matches](prints/9-matches-tabela.png)

### Interação

`1 → 2` com `LIKE` é aceito:

![Interação criada](prints/10-interacao-like-1para-2.png)

Repetir a mesma interação é recusado (`500`):

![Interação repetida recusada](prints/11-interacao-duplicada-recusada.png)

A direção inversa (`2 → 1`) é aceita:

![Interação 2 para 1](prints/12-interacao-like-2-para-1.png)

No banco, `(1 → 2)` e `(2 → 1)` coexistem:

![Tabela interacao](prints/13-interacoes-tabela.png)

Com likes dos dois lados, continua existindo um único match. O match deste teste foi criado manualmente com `POST /matches`, porque a criação automática no like mútuo ainda não foi implementada:

![Matches após like mútuo](prints/14-matches-apos-like-mutuo.png)

### Mensagem

A mensagem enviada por um participante do match nasce com `visualizadaEm: null`:

![Mensagem válida](prints/15-mensagem-valida.png)

`PUT /mensagens/1/visualizar` grava `visualizadaEm`:

![PUT de visualização](prints/16-mensagem-visualizada.png)

<!--
PRINTS PENDENTES: tire as capturas, salve na pasta Prints com estes nomes e descomente o bloco.

### Match duplicado com a mensagem atual
![Match já existe](prints/17-match-ja-existe.png)

### Mensagem: remetente fora do match recusado
![Remetente fora do match](prints/18-mensagem-remetente-fora.png)

### Mensagem: visualização só na primeira vez (segunda chamada do PUT + SELECT visualizada_em)
![Visualização só na primeira vez](prints/19-visualizacao-primeira-vez.png)

### Perfil
Criado com sucesso, e criação com idUsuario inexistente recusada.
![Perfil criado](prints/20-perfil-criado.png)
![Perfil com usuário inexistente](prints/21-perfil-usuario-inexistente.png)

### Preferência de busca
Criada, com os gêneros na tabela auxiliar preferencia_genero.
![Preferência criada](prints/22-preferencia-criada.png)
![Tabela preferencia_genero](prints/23-preferencia-genero-tabela.png)

### Bloqueio
Criado, repetição recusada e tabela no banco.
![Bloqueio criado](prints/24-bloqueio-criado.png)
![Bloqueio repetido recusado](prints/25-bloqueio-repetido.png)

### Denúncia
Nasce PENDENTE; em EM_ANALISE, PUT e DELETE são recusados.
![Denúncia criada](prints/26-denuncia-criada.png)
![Denúncia em análise: DELETE recusado](prints/27-denuncia-delete-recusado.png)
![Denúncia em análise: PUT recusado](prints/28-denuncia-put-recusado.png)

### Foto e hobby
Criação, exclusão e exclusão com id inexistente.
![Foto criada](prints/29-foto-criada.png)
![Foto inexistente](prints/30-foto-delete-inexistente.png)
![Hobby criado](prints/31-hobby-criado.png)
![Hobby inexistente](prints/32-hobby-delete-inexistente.png)
-->

## Resumo dos testes

| # | Cenário | Resultado | Prints |
|---|---|---|---|
| 1 | Cadastro e validação de usuário | `200`, senha em hash; `400` para dado inválido | 03, 04, 05 |
| 2 | Match duplicado (ordem invertida) | Recusado, uma única linha no banco | 06 a 09 |
| 3 | Interação repetida / direção inversa | Repetida recusada, inversa aceita | 10 a 14 |
| 4 | Mensagem e visualização | Nasce não visualizada; `PUT` grava a data | 15, 16 |

## Limitações do meu trabalho

- **Erros aparecem como `500`**, com o corpo padrão do Spring e sem mensagem, porque o tratador global de erros (`@RestControllerAdvice`) ainda não existe.
- **O match não é criado automaticamente no like mútuo.** Hoje ele é criado com `POST /matches`.
- **Auto-denúncia é aceita:** um usuário consegue denunciar a si mesmo.
- **Resposta de `POST /usuario` vazia.** O cadastro é concluído, mas o corpo da resposta não mostra o usuário criado.
- **Fotos órfãs:** ao excluir um perfil, as fotos dele continuam no banco, porque não há chave estrangeira.
- **`Hobby` não está ligado a `Perfil`.** O vínculo (entidade `PerfilHobby`) fica para a próxima etapa.

wq
