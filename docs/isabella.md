# Isabella Chaves — Back-end

Partes do back-end desenvolvidas por mim no projeto Destiny. O README geral, com arquitetura, endpoints e regras, está em [`../README.md`](README.md).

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

Além disso, desenvolvi a configuração de senha (`SegurancaConfig`) e as validações de entrada das entidades.

## Decisões que tomei

- **Ordenação dos ids no match.** O menor id sempre vai para `idUsuario1`, e a verificação de duplicidade acontece **depois** da ordenação. Antes de corrigir, o par `(5, 2)` passava pela checagem e era gravado como `(2, 5)` duplicado.
- **Duplicidade em interação e bloqueio** é verificada pela ordem da origem e do destino. Ao contrário do match, a direção importa: `(1 → 2)` e `(2 → 1)` são registros diferentes.
- **Mensagem com visualização separada.** A mensagem não é editável. A única alteração é `PUT /mensagens/{id}/visualizar`, que grava a data só na primeira leitura.
- **Denúncia travada por status.** Só é alterada ou excluída enquanto estiver `PENDENTE`, para preservar o histórico da moderação.
- **Validação em duas camadas.** `@Valid` no controller recusa dados mal formados. O service mantém as checagens de nulo e de existência, porque pode ser chamado por outro código.
- **BCrypt sem Spring Security completo.** Usei só o `spring-security-crypto`, para proteger a senha sem configurar autenticação, que fica para a próxima etapa.

## Testes realizados

Testes manuais no Postman, com o resultado conferido no MySQL Workbench. Os prints estão em [`prints/`](prints/), separados por entidade.

### Usuário

Cadastro da Ana, João e Carla, todos com `200`:

![Cadastro da Ana](prints/usuario/post1.png)
![Cadastro do João](prints/usuario/post2.png)
![Cadastro da Carla](prints/usuario/post3.png)

E-mail sem `@`, senha curta e data no futuro são recusados com `400`:

![Validação recusando dado inválido](prints/usuario/dado_invalido.png)

No MySQL, as senhas estão gravadas como hash BCrypt (`$2a$10$`), e não em texto puro:

![Senhas em hash BCrypt no MySQL](prints/usuario/select.png)

### Perfil

Perfil criado com sucesso:

![Perfil criado](prints/perfil/post.png)

Com `idUsuario` inexistente, a criação é recusada (`500`):

![Resposta 500 para idUsuario inexistente](prints/perfil/dado_invalido.png)
![Console com Usuário não existe](prints/perfil/resposta_erro.png)

### Preferência de busca

![Preferência criada](prints/preferencia_busca/post.png)

Os gêneros ficam na tabela auxiliar `preferencia_genero`:

![Gêneros em preferencia_genero](prints/preferencia_busca/select_genero.png)

![Tabela preferencia_busca](prints/preferencia_busca/select_preferencia.png)

### Interação

`1 → 2` com `LIKE` é aceito:

![Interação criada](prints/interacao/post.png)

Repetir a mesma interação é recusado (`500`):

![Interação repetida recusada](prints/interacao/post_repetido.png)
![Console com Interação já registrada](prints/interacao/resposta_erro.png)

No banco, a interação está gravada:

![Tabela interacao](prints/interacao/select.png)

### Match

O match é criado com os ids ordenados:

![Match criado](prints/match/post.png)

O par em ordem invertida é recusado (`500`):

![Match duplicado recusado](prints/match/post_repetido.png)
![Console com Match já existe](prints/match/resposta_erro.png)

### Mensagem

A mensagem enviada por um participante do match nasce com `visualizadaEm: null`:

![Mensagem válida](prints/mensagem/post.png)

Um remetente fora do match é recusado (`500`):

![Remetente fora do match recusado](prints/mensagem/usuario_erro.png)
![Console com O remetente não faz parte do match](prints/mensagem/resposta_erro.png)

No banco, `enviada_em` está preenchido:

![enviada_em no banco](prints/mensagem/select.png)

`PUT /mensagens/1/visualizar` grava `visualizadaEm`:

![PUT de visualização](prints/mensagem/visualizar.png)

No banco, `visualizada_em` aparece preenchido:

![visualizada_em no banco](prints/mensagem/select_visualizar.png)

<!--
PRINT PENDENTE: segunda chamada de PUT /mensagens/1/visualizar, mostrando que visualizada_em não muda.
Quando tiver a captura, salve como prints/mensagem/visualizar_segunda_chamada.png e descomente:

![Visualização só na primeira vez](prints/mensagem/visualizar_segunda_chamada.png)
-->

### Bloqueio

`1 → 3` é criado, e a tabela confirma o registro:

![Bloqueio criado](prints/bloqueio/post.png)
![Tabela bloqueio](prints/bloqueio/select.png)

Repetir o mesmo par é recusado (`500`):

![Bloqueio repetido recusado](prints/bloqueio/post_repetido.png)
![Console com Bloqueio já existe](prints/bloqueio/resposta_erro.png)

### Denúncia

A denúncia nasce com `status: PENDENTE`:

![Denúncia criada](prints/denuncia/post.png)

Depois de mudar o status para `EM_ANALISE` no MySQL, `DELETE` e `PUT` são recusados (`500`):

![Status EM_ANALISE no banco](prints/denuncia/update.png)
![DELETE recusado](prints/denuncia/delete_erro.png)
![PUT recusado](prints/denuncia/put_erro.png)

As mensagens da regra aparecem no console:

![Console com as mensagens da regra](prints/denuncia/resposta_erro.png)

### Foto e hobby

Foto criada, excluída, e exclusão com id inexistente (`500`):

![Foto criada](prints/foto/post.png)
![Foto excluída](prints/foto/delete.png)
![Foto inexistente recusada](prints/foto/delete_erro.png)
![Console com Foto não encontrada](prints/foto/resposta_erro.png)

Hobby criado, excluído, e exclusão com id inexistente (`500`):

![Hobby criado](prints/hobby/post.png)
![Hobby excluído](prints/hobby/delete.png)
![Hobby inexistente recusado](prints/hobby/delete_erro.png)
![Console com Hobby não encontrado](prints/hobby/resposta_erro.png)

## Resumo dos testes

| # | Cenário | Resultado | Pasta |
|---|---|---|---|
| 1 | Cadastro e validação de usuário | `200`, senha em hash; `400` para dado inválido | `usuario` |
| 2 | Perfil com usuário inexistente | `500`, regra no console | `perfil` |
| 3 | Preferência com gêneros | Criada, gêneros na tabela auxiliar | `preferencia_busca` |
| 4 | Interação repetida | `500` na repetição, direção inversa aceita | `interacao` |
| 5 | Match duplicado (ordem invertida) | `500`, uma única linha no banco | `match` |
| 6 | Mensagem e visualização | Remetente de fora recusado; `PUT` grava a data | `mensagem` |
| 7 | Bloqueio repetido | `500`, uma única linha no banco | `bloqueio` |
| 8 | Denúncia em análise | `DELETE` e `PUT` recusados | `denuncia` |
| 9 | Fotos e hobbies | CRUD funcionando; exclusão inexistente recusada | `foto`, `hobby` |

## Limitações do meu trabalho

- **Duplicidade de bloqueio e denúncia por auto-referência** ainda não é recusada: um usuário pode se bloquear ou se denunciar.
- **Resposta de `POST /usuarios` vazia.** O cadastro é concluído, mas o corpo da resposta não mostra o usuário criado.
- **Foto sem `idPerfil`** gera erro de servidor, porque o service não confere o nulo antes de consultar o perfil.
- **Campo `fotos` e `idHobbies` em `Perfil`** não são usados, e os hobbies não estão ligados ao perfil.
- **Erros aparecem como `500`**, e a mensagem só aparece no console, porque o tratador de erros ainda não existe.