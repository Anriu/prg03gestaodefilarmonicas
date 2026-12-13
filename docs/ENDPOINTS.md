# Referência dos endpoints

Todos os endpoints ficam em `http://localhost:8080`. Corpos de requisição e de resposta usam JSON. Todos exigem login, menos o `POST /auth/login` e a trilha pública de teoria (`GET /teoria/listarlicoes` e `GET /teoria/abrirlicao/{id}`).

Este documento detalha cada recurso. A visão geral das camadas está em [ARQUITETURA.md](ARQUITETURA.md), e as entidades e tabelas em [DOMINIO_E_DADOS.md](DOMINIO_E_DADOS.md).

## Login

```
POST /auth/login
{ "login": "admin@f25.com", "senha": "<valor de APP_ADMIN_SENHA no .env>" }
```

Resposta:

```json
{ "token": "eyJhbGciOiJIUzI1NiJ9...", "tipo": "Bearer", "expiraEm": "2026-12-12T18:00:00Z", "usuarioId": 1, "perfil": "ADMIN", "pessoaId": null }
```

Nas outras requisições, mande o cabeçalho `Authorization: Bearer <token>`. No Postman: aba **Authorization** → tipo **Bearer Token** → cole o token.

| Situação | Resposta |
|---|---|
| Login ou senha errados, ou usuário inativo | `401` |
| Requisição sem token ou com token vencido | `401` |
| Token emitido antes de o usuário trocar a senha, mudar de perfil, ser desativado ou excluído | `401` |
| Perfil sem permissão para a rota | `403` |

### Quem acessa o quê

| Área | ADMIN | MAESTRO | MONITOR | MUSICO | ALUNO |
|---|---|---|---|---|---|
| Usuários (`/usuarios`) | tudo | — | — | — | — |
| Pessoas (`/pessoas`) | tudo | consultar e editar | — (seus alunos em `/minhaconta/alunos`) | — | — |
| Instrumentos, estantes, materiais, fardamento | tudo | consultar | consultar | — | — |
| Partituras (`/partituras`) | tudo | tudo, inclusive a grade | consultar (sem a grade) | — | — |
| Partes (`/partesinstrumentais`) | tudo | tudo | liberar para os alunos | — | — |
| Apresentações (`/apresentacoes`) | tudo | tudo | consultar | — | — |
| Entregas de material (`/entregasmaterial`) | tudo | consultar | consultar e registrar para o seu naipe | — | — |
| Aulas e chamada (`/aulas`) | tudo | consultar | as próprias aulas e a chamada da sua turma | — | — |
| Observações e diagnósticos (`/observacoes`, `/diagnosticos`) | tudo | registrar e consultar | só dos alunos que acompanha | — | — |
| Opiniões (`/opinioes`) | ler, responder e excluir | ler e responder | ler e responder as do seu naipe | — | enviar (pode ser anônima) |
| Lições e questões (`/licoes`, `/questoes`) | tudo | tudo | consultar | — | — |
| Trilha de teoria (`/teoria`) | listar, abrir e ver progresso de alunos | igual ao ADMIN | progresso só dos seus alunos | listar e abrir | listar, abrir, responder e ver o próprio progresso |
| Minha conta (`/minhaconta`) | sim | sim | sim | sim | sim |

Pelo `/minhaconta`, cada perfil vê só o que é dele:

| Rota | O que devolve |
|---|---|
| `GET /minhaconta/conta` | login e perfil |
| `GET /minhaconta/perfil` | cadastro da pessoa (o aluno vê o instrumento e o monitor dele) |
| `PUT /minhaconta/senha` | troca a própria senha (`senhaAtual`, `novaSenha`); os tokens antigos deixam de valer e a resposta traz um token novo |
| `GET /minhaconta/partes` | músico e monitor: partes do seu naipe; aluno: partes liberadas para estudo; maestro e admin: todas |
| `GET /minhaconta/downloadparte/{id}` | abre o PDF, só se a parte estiver na lista acima (senão `403`) |
| `GET /minhaconta/apresentacoes` | músico e monitor: as que foram escalados; demais: as próximas |
| `GET /minhaconta/entregasmaterial` e `/entregasfarda` | o que o músico recebeu |
| `GET /minhaconta/alunos` | alunos do monitor logado (outros perfis: `403`) |
| `GET /minhaconta/musicosdonaipe` | músicos e monitores do mesmo naipe do monitor logado (outros perfis: `403`) |
| `GET /minhaconta/aulas` | aluno: próximas aulas do seu monitor; monitor: as próprias próximas aulas; demais: lista vazia |

## Padrão comum

Os doze recursos (incluindo `/usuarios`) seguem as mesmas rotas de CRUD:

| Método | Rota | Corpo | Sucesso | Erros possíveis |
|---|---|---|---|---|
| `GET` | `/{recurso}/findall` | — | `200` com uma página | — |
| `GET` | `/{recurso}/findbyid/{id}` | — | `200` | `404` |
| `POST` | `/{recurso}/save` | `XPostRequestDto` | `201` | `400` (validação ou regra), `404` (ID de relacionamento) |
| `PUT` | `/{recurso}/update` | `XPutRequestDto` | `200` | `400`, `404` |
| `DELETE` | `/{recurso}/delete/{id}` | — | `200` sem corpo | `404`, `400` (regra), `409` (registro em uso) |

No `PUT`, o corpo é o mesmo do `POST` com o campo `id` a mais. Campos que não forem enviados ficam vazios no registro.

### Paginação

O `findall` aceita três parâmetros na URL, todos opcionais:

| Parâmetro | Padrão | Exemplo |
|---|---|---|
| `page` | `0` | `?page=2` |
| `size` | `20` | `?size=5` |
| `sort` | sem ordenação | `?sort=nome,desc` |

Dá para combinar: `/pessoas/findall?page=0&size=5&sort=nome,asc`. O `sort` precisa usar o nome de um campo da entidade (`id`, `nome`, `modelo`...). Um campo que não existe gera erro `500`.

A resposta traz os registros em `content`. Os outros campos descrevem a página:

```json
{
  "content": [ { "id": 1, "modelo": "Dobrável", "observacoes": null } ],
  "pageable": { "pageNumber": 0, "pageSize": 20, "offset": 0, "paged": true },
  "totalElements": 1,
  "totalPages": 1,
  "number": 0,
  "size": 20,
  "first": true,
  "last": true,
  "empty": false
}
```

### Formato dos erros

```json
{
  "timestamp": "2026-12-08T09:00:00",
  "status": 400,
  "message": "Cheque o(s) campo(s) com erro(s).",
  "errors": ["nome: O nome do instrumento é obrigatório."]
}
```

O campo `errors` só aparece quando algum campo do DTO falha na validação. Nos outros erros vêm apenas `timestamp`, `status` e `message`.

---

## Instrumentos — `/instrumentos`

| Rota extra | Descrição |
|---|---|
| `GET /instrumentos/listardisponiveis` | Instrumentos que nenhum aluno está usando, em ordem de nome. Devolve lista, sem paginação. |

**Campos do corpo (`POST`/`PUT`)**

| Campo | Tipo | Regras | Vale para |
|---|---|---|---|
| `tipo` | texto | obrigatório: `"Madeira"`, `"Metal"` ou `"Percussão"` | todos |
| `nome` | texto | obrigatório, até 255 caracteres | todos |
| `numSerie` | texto | até 255 caracteres | todos |
| `marca`, `modelo`, `estadoConservacao` | texto | — | todos |
| `tonalidade` | texto | `"Dó"`, `"Si Bemol"`, `"Mi Bemol"` ou `"Fá"` | Madeira e Metal |
| `tipoPalheta` | texto | — | Madeira |
| `qtdPistoes` | número | maior ou igual a 0 | Metal |
| `possuiRotor` | booleano | se não vier, fica `false` | Metal |
| `tipoPele`, `tipoBaqueta` | texto | — | Percussão |

```json
{ "tipo": "Metal", "nome": "Trompete", "marca": "Yamaha", "estadoConservacao": "Funcionando", "tonalidade": "Si Bemol", "qtdPistoes": 3 }
```

A resposta tem os mesmos campos, mais o `id`. Campos que não pertencem ao tipo não aparecem.

**Regras**
- `tipo` diferente dos três valores aceitos: `400`.
- O `tipo` não pode mudar no `update`: `400`. Para trocar, exclua e cadastre de novo.
- Não exclui instrumento que está com algum aluno: `400`.

---

## Pessoas — `/pessoas`

**Campos do corpo (`POST`/`PUT`)**

| Campo | Tipo | Regras | Vale para |
|---|---|---|---|
| `tipo` | texto | obrigatório: `"Aluno"`, `"Musico"`, `"Monitor"` ou `"Maestro"` | todos |
| `nome` | texto | obrigatório, até 255 caracteres | todos |
| `cpf` | texto | 11 dígitos, com ou sem pontuação | todos |
| `dataNascimento` | texto | livre (ex.: `"21/05/2010"`) | todos |
| `anoEntrada` | número | opcional, de 1900 até o ano atual (sem ele, vale o ano atual) | todos |
| `instrumentoId` | número | ID de um instrumento existente | todos |
| `monitorId` | número | ID de uma pessoa do tipo Monitor | todos |
| `naipe` | texto | — | Musico e Monitor |
| `bolsa` | número | maior ou igual a 0 | Monitor |
| `contrato` | texto | — | Maestro |
| `salario` | número | maior ou igual a 0 | Maestro |

Todos os tipos herdam de `Aluno` no modelo, por isso `anoEntrada`, `instrumentoId` e `monitorId` valem para qualquer tipo.

```json
{ "tipo": "Aluno", "nome": "Maria Souza", "cpf": "123.456.789-09", "dataNascimento": "21/05/2010", "anoEntrada": 2024, "instrumentoId": 1, "monitorId": 3 }
```

Na resposta, `instrumento` e `monitor` vêm resumidos (`id`, `nome`, `tipo`).

**Matrícula:** gerada pelo sistema no `save`, no formato ano de entrada + `F25` + sequência de 3 dígitos (`2024F25001`). A sequência recomeça a cada ano. No `update`, a matrícula e o `anoEntrada` não mudam, mesmo que o corpo traga outros valores. Ao subir, a aplicação gera matrícula para quem estava sem.

**Regras**
- `tipo` inválido: `400`.
- O `tipo` pode mudar no `update` (ex.: Aluno → Musico → Monitor). A pessoa mantém o mesmo `id`, o login e o histórico, e o perfil do usuário dela acompanha o tipo novo (quem é ADMIN continua ADMIN). Com o perfil trocado, os tokens antigos dessa pessoa deixam de valer.
- Deixar de ser Monitor com aulas registradas, ou deixar de ser Musico/Monitor com entregas de material, de farda ou apresentações: `400`. Os alunos de um monitor que deixa de ser monitor ficam sem monitor.
- `instrumentoId` ou `monitorId` inexistente: `404`.
- `monitorId` de uma pessoa que não é Monitor, ou a própria pessoa como monitora: `400`.

---

## Partituras — `/partituras`

| Rota extra | Descrição |
|---|---|
| `GET /partituras/findbynome?nome=` | Partituras cujo nome contém o trecho (ignora maiúsculas). |
| `GET /partituras/findbycompositor?compositor=` | Partituras do compositor (trecho do nome). |
| `GET /partituras/findbytipo?tipo=` | Partituras de um formato (`MUSICA_UNICA`, `POT_POURRI`, `MEDLEY` ou `FANTASIA`). |
| `POST /partituras/uploadgrade/{id}` | Envia o PDF da grade do maestro (`form-data`, campo `arquivo`). |
| `GET /partituras/downloadgrade/{id}` | Abre o PDF da grade. |

| Campo | Tipo | Regras |
|---|---|---|
| `nome` | texto | obrigatório, até 255 caracteres |
| `compositor`, `arranjador` | texto | até 255 caracteres |
| `anoPublicacao` | número | entre 1000 e 2100 |
| `estilo` | texto | — |
| `tipo` | texto | `MUSICA_UNICA`, `POT_POURRI`, `MEDLEY` ou `FANTASIA` |

```json
{ "nome": "Dois Corações", "compositor": "Pedro Salgado", "anoPublicacao": 1952, "estilo": "Dobrado", "tipo": "MUSICA_UNICA" }
```

Na resposta vêm também `gradeMaestro` (nome do PDF, ou `null` se ainda não foi enviado) e `partes`, a lista resumida das partes (`id`, `voz`, `naipe`, `arquivo`).

**Regras**
- O `PUT` mantém a grade e as partes já cadastradas.
- Excluir a partitura apaga as partes e os PDFs. Se ela estiver no repertório de alguma apresentação, o banco recusa: `409`.
- Upload de arquivo que não é PDF: `400`. Download sem PDF enviado: `404`.

---

## Partes instrumentais — `/partesinstrumentais`

Cada parte é a música para uma voz (ex.: "Clarinete 1"), com o PDF que o músico abre.

| Rota extra | Descrição |
|---|---|
| `GET /partesinstrumentais/findbypartitura?partituraId=` | Partes de uma partitura, em ordem de voz. Devolve lista. |
| `GET /partesinstrumentais/findbynaipe?naipe=` | Partes de um naipe em todas as partituras (ignora maiúsculas). |
| `POST /partesinstrumentais/uploadarquivo/{id}` | Envia o PDF da parte (`form-data`, campo `arquivo`). |
| `GET /partesinstrumentais/downloadarquivo/{id}` | Abre o PDF da parte. |

| Campo | Tipo | Regras |
|---|---|---|
| `partituraId` | número | obrigatório; ID de uma partitura existente |
| `voz` | texto | obrigatório, até 100 caracteres |
| `naipe` | texto | até 100 caracteres |
| `paginaInicial`, `paginaFinal` | número | maiores que zero; a final não pode ser menor que a inicial. Use quando o PDF tem a obra inteira. |

```json
{ "partituraId": 5, "voz": "Clarinete 1", "naipe": "Clarinetes" }
```

Na resposta, `partitura` vem resumida (`id`, `nome`, `compositor`) e `arquivo` traz o nome do PDF. O `PUT` mantém o PDF já enviado, e excluir a parte apaga o arquivo.

---

## Estantes — `/estantes`

| Rota extra | Descrição |
|---|---|
| `GET /estantes/findbymodelo?modelo=` | Estantes cujo modelo contém o trecho. |

| Campo | Tipo | Regras |
|---|---|---|
| `modelo` | texto | obrigatório, até 255 caracteres |
| `observacoes` | texto | até 255 caracteres |

```json
{ "modelo": "Dobrável", "observacoes": "Sala de ensaio" }
```

---

## Peças de fardamento — `/pecasfardamento`

| Rota extra | Descrição |
|---|---|
| `GET /pecasfardamento/findbytipopeca?tipoPeca=` | Peças de um tipo (ex.: `BLUSA`). |
| `GET /pecasfardamento/findbytamanho?tamanho=` | Peças de um tamanho exato (ex.: `M`). |

| Campo | Tipo | Regras |
|---|---|---|
| `tipoPeca` | texto | obrigatório: `BLAZER`, `BLUSA`, `CALCA`, `CORDAO`, `GRAVATA`, `QUEPE` ou `SAIA` |
| `tamanho` | texto | obrigatório, até 20 caracteres |
| `quantidadeEstoque` | número | maior ou igual a 0 |
| `statusFarda` | texto | `DISPONIVEL`, `OCUPADA`, `EM_MANUTENCAO`, `DANIFICADA` ou `INATIVADA` |
| `observacoes` | texto | até 255 caracteres |

```json
{ "tipoPeca": "BLUSA", "tamanho": "M", "quantidadeEstoque": 10, "statusFarda": "DISPONIVEL" }
```

Peça usada em alguma farda ou entrega não pode ser excluída: `409`.

---

## Fardas — `/fardas`

| Rota extra | Descrição |
|---|---|
| `GET /fardas/findbytipofarda?tipoFarda=` | Fardas `MASCULINA` ou `FEMININA`. |
| `GET /fardas/findbynome?nome=` | Fardas cujo nome contém o trecho. |

| Campo | Tipo | Regras |
|---|---|---|
| `nome` | texto | obrigatório, até 255 caracteres |
| `tipoFarda` | texto | `MASCULINA` ou `FEMININA` |
| `pecaIds` | lista de números | IDs de peças existentes |

```json
{ "nome": "Farda de gala", "tipoFarda": "MASCULINA", "pecaIds": [2, 3] }
```

Na resposta, `pecas` traz as peças completas.

---

## Entregas de farda — `/entregasfarda`

| Rota extra | Descrição |
|---|---|
| `GET /entregasfarda/findbymusico?musicoId=` | Entregas feitas a um músico. |
| `GET /entregasfarda/listardevolucoesatrasadas` | Entregas com devolução prevista antes de hoje. |

| Campo | Tipo | Regras |
|---|---|---|
| `musicoId` | número | obrigatório; precisa ser uma pessoa do tipo Musico ou Monitor |
| `dataEntrega` | data `AAAA-MM-DD` | não pode ser no futuro; se não vier, usa a data de hoje |
| `dataDevolucaoPrevista` | data `AAAA-MM-DD` | não pode ser antes da entrega |
| `pecaIds` | lista de números | IDs de peças existentes |

```json
{ "musicoId": 4, "dataEntrega": "2026-11-29", "dataDevolucaoPrevista": "2026-12-15", "pecaIds": [2] }
```

**Regras**
- `musicoId` de uma pessoa que não é músico: `400`.
- Devolução prevista antes da entrega: `400`.

Na resposta, `musico` vem resumido e `pecasEntregues` traz as peças completas.

---

## Apresentações — `/apresentacoes`

| Rota extra | Descrição |
|---|---|
| `GET /apresentacoes/listarproximas` | Apresentações de hoje em diante, da mais próxima para a mais distante. |

| Campo | Tipo | Regras |
|---|---|---|
| `data` | data `AAAA-MM-DD` | obrigatório |
| `horario` | hora `HH:mm` | — |
| `local` | texto | obrigatório, até 255 caracteres |
| `descricao` | texto | até 1000 caracteres |
| `musicoIds` | lista de números | IDs de pessoas do tipo Musico ou Monitor |
| `partituraIds` | lista de números | IDs de partituras, na ordem em que serão tocadas |

```json
{ "data": "2026-12-24", "horario": "19:30", "local": "Praça da Matriz", "descricao": "Concerto de Natal", "musicoIds": [4, 7], "partituraIds": [5, 6] }
```

Na resposta, `musicos` e `repertorio` vêm resumidos, e o repertório mantém a ordem enviada.

**Regras**
- ID de pessoa que não é músico da banda: `400`.
- ID de músico ou de partitura inexistente: `404`.

---

## Materiais avulsos — `/materiais`

Palhetas, óleos de lubrificação, baquetas, peles e bocais, todos com estoque.

| Rota extra | Descrição |
|---|---|
| `GET /materiais/findbytipo?tipo=` | Materiais de um tipo (ex.: `Palheta`). |
| `GET /materiais/listarestoquebaixo?limite=` | Materiais com estoque menor ou igual ao limite (padrão 5), do menor para o maior. |

| Campo | Tipo | Regras | Vale para |
|---|---|---|---|
| `tipo` | texto | obrigatório: `"Palheta"`, `"OleoLubrificante"`, `"Baqueta"`, `"Pele"` ou `"Bocal"` | todos |
| `marca`, `modelo` | texto | até 255 caracteres | todos |
| `quantidadeEstoque` | número | maior ou igual a 0; se não vier, começa em 0 (no `PUT`, mantém o atual) | todos |
| `tipoPalheta`, `numeracao`, `instrumentoIndicado` | texto | — | Palheta |
| `tipoOleo` | texto | — | OleoLubrificante |
| `volumeMl` | número | maior que 0 | OleoLubrificante |
| `tipoBaqueta` | texto | — | Baqueta |
| `tipoPele`, `diametro` | texto | — | Pele |
| `tamanho`, `instrumentoIndicado` | texto | — | Bocal |

```json
{ "tipo": "Palheta", "marca": "Vandoren", "tipoPalheta": "simples", "numeracao": "2.5", "instrumentoIndicado": "Clarinete", "quantidadeEstoque": 20 }
```

Campos que não pertencem ao tipo não aparecem na resposta. O `tipo` não pode mudar no `update` (`400`), e um material que já foi entregue não pode ser excluído (`409`).

---

## Entregas de material — `/entregasmaterial`

| Rota extra | Descrição |
|---|---|
| `GET /entregasmaterial/findbymusico?musicoId=` | Entregas feitas a um músico. |

| Campo | Tipo | Regras |
|---|---|---|
| `musicoId` | número | obrigatório; pessoa do tipo Musico ou Monitor |
| `materialId` | número | obrigatório; ID de um material existente |
| `quantidade` | número | obrigatório, maior que 0 |
| `dataEntrega` | data `AAAA-MM-DD` | não pode ser no futuro; se não vier, usa a data de hoje |

```json
{ "musicoId": 4, "materialId": 9, "quantidade": 2 }
```

**Estoque**
- Ao salvar, a quantidade sai do estoque do material. Se não houver o suficiente: `400`, com o disponível na mensagem.
- No `update`, a quantidade antiga volta ao estoque e a nova é descontada (também vale se trocar o material).
- Ao excluir, a quantidade volta ao estoque.

Na resposta, `musico` e `material` vêm resumidos.

---

## Usuários — `/usuarios` (só ADMIN)

| Campo | Tipo | Regras |
|---|---|---|
| `login` | texto | obrigatório, e-mail válido, único |
| `senha` | texto | obrigatório, de 6 a 72 caracteres; guardada com BCrypt. No `PUT`, a senha enviada substitui a atual. |
| `perfil` | texto | `ADMIN`, `MAESTRO`, `MONITOR`, `MUSICO` ou `ALUNO`. Com `pessoaId` pode ficar vazio: o perfil vem do tipo da pessoa. |
| `pessoaId` | número | ID da pessoa; sem ele, o perfil precisa ser `ADMIN` |
| `ativo` | booleano | se não vier, o usuário fica ativo |

```json
{ "login": "maria@f25.com", "senha": "senha123", "pessoaId": 3 }
```

A resposta traz `id`, `login`, `perfil`, `ativo` e `pessoa` resumida. A senha nunca aparece.

**Regras**
- Login repetido: `400`.
- Perfil que não combina com o tipo da pessoa: `400` (a exceção é `ADMIN`, que pode ser dado a qualquer pessoa, como o maestro).
- Excluir ou rebaixar o único administrador: `400`.
- Uma pessoa só pode ter um usuário: `409`.

---

## Minha conta — `/minhaconta` (qualquer perfil logado)

Veja a tabela de rotas na seção *Quem acessa o quê*. Para o monitor liberar uma parte para os alunos: `PUT /partesinstrumentais/liberar/{id}?liberada=true`.

---

## Aulas — `/aulas`

| Método | Rota | Quem | O que faz |
|---|---|---|---|
| `GET` | `/aulas/findall` | ADMIN, MAESTRO | todas as aulas, paginadas |
| `GET` | `/aulas/minhas` | MONITOR | aulas do monitor logado, da mais recente |
| `GET` | `/aulas/findbyid/{id}` | ADMIN, MAESTRO, MONITOR | uma aula (monitor só as próprias: senão `403`) |
| `POST` | `/aulas/save` | ADMIN, MONITOR | cadastra |
| `PUT` | `/aulas/update` | ADMIN, MONITOR | atualiza o plano |
| `DELETE` | `/aulas/delete/{id}` | ADMIN, MONITOR | exclui a aula e a chamada dela |
| `GET` | `/aulas/chamada/{id}` | ADMIN, MAESTRO, MONITOR | chamada da aula, por nome |
| `PUT` | `/aulas/chamada/{id}` | ADMIN, MONITOR | registra ou corrige a chamada |

| Campo | Tipo | Regras |
|---|---|---|
| `monitorId` | número | só a administração informa; o monitor cadastra sempre para si |
| `titulo` | texto | obrigatório, até 255 |
| `data` | data | obrigatória |
| `horarioInicio`, `horarioFim` | hora | opcionais; o término precisa ser depois do início |
| `objetivo` | texto | até 500 |
| `materialApoio` | texto | até 255 |
| `atividades` | lista | cada item: `descricao` (obrigatória), `minutos`, `concluida` |
| `observacaoGeral` | texto | até 2000 |

```json
{ "titulo": "Aula 14 · Leitura em 2/4", "data": "2026-12-11", "horarioInicio": "15:00", "horarioFim": "16:30",
  "objetivo": "Ler semínimas e colcheias em 2/4",
  "atividades": [ { "descricao": "Aquecimento com notas longas", "minutos": 10, "concluida": true } ] }
```

Chamada (`PUT /aulas/chamada/{id}`):

```json
{ "presencas": [
  { "alunoId": 7, "situacao": "PRESENTE" },
  { "alunoId": 8, "situacao": "JUSTIFICADA", "justificativa": "Atestado" } ] }
```

**Regras**
- `situacao`: `PRESENTE`, `FALTA` ou `JUSTIFICADA`. Para `PRESENTE`, a justificativa é descartada.
- Só entram alunos acompanhados pelo monitor da aula; outro aluno: `400`. Aluno repetido na mesma chamada: `400`.
- Quem já estava na chamada tem a situação substituída; os demais são acrescentados.
- O monitor não pode trocar o monitor da aula; a administração pode, mandando `monitorId` no `PUT`.

---

## Observações — `/observacoes` e diagnósticos — `/diagnosticos`

| Método | Rota | O que faz |
|---|---|---|
| `GET` | `/{recurso}/findall` | ADMIN e MAESTRO: todos, paginados |
| `GET` | `/{recurso}/findbyaluno/{alunoId}` | lista do aluno, da mais recente |
| `POST` | `/{recurso}/save` | registra; o usuário logado vira o autor/avaliador |
| `PUT` | `/{recurso}/update` | só quem registrou ou a administração |
| `DELETE` | `/{recurso}/delete/{id}` | só quem registrou ou a administração |
| `GET` | `/diagnosticos/listarprontosparabanda` | ADMIN e MAESTRO: alunos indicados como prontos para a banda |

O monitor só acessa os alunos que acompanha (`Aluno.monitor`); outro aluno: `403`.

Observação: `alunoId` (obrigatório), `data` (padrão: hoje), `tipo` (`AULA`, `COMPORTAMENTO`, `MATERIAL`, `OUTRO`), `texto` (obrigatório, até 1000).

Diagnóstico: `alunoId`, `data`, notas de 1 a 5 em `leitura`, `ritmo`, `afinacao`, `sonoridade`, `postura` e `disciplina` (todas obrigatórias), `proximosPassos` (até 1000) e `prontoParaBanda` (padrão: não).

```json
{ "alunoId": 7, "leitura": 4, "ritmo": 3, "afinacao": 3, "sonoridade": 4, "postura": 5, "disciplina": 5,
  "proximosPassos": "Trabalhar subdivisão em colcheias.", "prontoParaBanda": true }
```

---

## Opiniões — `/opinioes`

| Método | Rota | Quem | O que faz |
|---|---|---|---|
| `POST` | `/opinioes/enviar` | ALUNO | envia uma opinião |
| `GET` | `/opinioes/minhas` | ALUNO | opiniões identificadas que enviou |
| `GET` | `/opinioes/findall?tipo=` | ADMIN, MAESTRO, MONITOR | lista paginada; o monitor vê só as do seu naipe |
| `GET` | `/opinioes/findbyid/{id}` | ADMIN, MAESTRO, MONITOR | uma opinião (monitor de outro naipe: `403`) |
| `PUT` | `/opinioes/marcarlida/{id}` | ADMIN, MAESTRO, MONITOR | marca como lida |
| `PUT` | `/opinioes/responder/{id}` | ADMIN, MAESTRO, MONITOR | responde (`{"resposta": "..."}`) |
| `GET` | `/opinioes/mediasrepertorio` | ADMIN, MAESTRO, MONITOR | média das notas de cada música |
| `DELETE` | `/opinioes/delete/{id}` | ADMIN | exclui |

```json
{ "tipo": "AVALIACAO_REPERTORIO", "texto": "Gostei, mas o 2º clarinete está difícil.", "nota": 4, "partituraId": 3, "anonima": true }
```

**Regras**
- `tipo`: `SUGESTAO`, `RECLAMACAO`, `ELOGIO` ou `AVALIACAO_REPERTORIO`. A avaliação exige `partituraId` e `nota` (1 a 5); nos outros tipos, nota e música são descartadas.
- Opinião anônima não grava o autor: ninguém consegue ver quem escreveu, nem a administração. Por isso ela também não aparece em `/opinioes/minhas`.
- O naipe vem do aluno (do próprio cadastro, se já for músico, ou do monitor que o acompanha).

---

## Teoria musical — `/teoria`, `/licoes`, `/questoes`

Trilha pública e exercícios:

| Método | Rota | Quem | O que faz |
|---|---|---|---|
| `GET` | `/teoria/listarlicoes` | qualquer pessoa, sem login | lições publicadas, na ordem |
| `GET` | `/teoria/abrirlicao/{id}` | qualquer pessoa, sem login | conteúdo e questões, **sem gabarito** |
| `POST` | `/teoria/responder/{id}` | ALUNO | corrige, grava a tentativa e devolve nota e correção |
| `GET` | `/teoria/meuprogresso` | ALUNO | tentativas e melhor nota em cada lição |
| `GET` | `/teoria/progressoaluno/{alunoId}` | ADMIN, MAESTRO, MONITOR | progresso de um aluno (monitor: só dos seus) |

```json
POST /teoria/responder/3
{ "respostas": [1, 0, 2, null, 1] }
```

As respostas seguem a ordem das questões e começam em 0; `null` conta como em branco. A nota vai de 0 a 10, com uma casa. Quantidade de respostas diferente da de questões: `400`.

Cadastro (com gabarito), feito pela equipe:

| Recurso | Rotas | Campos |
|---|---|---|
| `/licoes` | `findall`, `findbyid`, `save`, `update`, `delete` | `ordem` (única, a partir de 1), `titulo`, `nivel` (`INICIANTE`, `BASICO`, `INTERMEDIARIO`), `minutosLeitura`, `conteudo` (até 10000), `publicada` |
| `/questoes` | `findall`, `findbylicao/{licaoId}`, `findbyid`, `save`, `update`, `delete` | `licaoId`, `ordem`, `enunciado`, `alternativas` (2 a 6), `respostaCorreta` (posição, começa em 0), `explicacao` |

Lição em posição já ocupada: `400`. Resposta correta fora das alternativas: `400`. Lição com questões ou tentativas não pode ser excluída: `409`.


## Cadastro pelo site e recuperação de senha

Rotas públicas (não pedem token):

| Método | Rota | Corpo | O que faz |
|---|---|---|---|
| POST | `/auth/cadastro` | `{ "nome", "login", "senha" }` | Cria um pedido de conta. A pessoa só entra depois da aprovação. |
| POST | `/auth/esqueciasenha` | `{ "login" }` | Manda por e-mail um link para criar senha nova (vale 30 min, uso único). A resposta é sempre a mesma, exista a conta ou não. |
| POST | `/auth/redefinirsenha` | `{ "token", "novaSenha" }` | Troca a senha com o código do link e derruba as sessões abertas. |

Pedidos de cadastro (ADMIN e MAESTRO):

| Método | Rota | O que faz |
|---|---|---|
| GET | `/pedidoscadastro/findall` | Lista os pedidos aguardando. |
| PUT | `/pedidoscadastro/aprovar/{id}` | Corpo `{ "pessoaId" }`. Cria o usuário ligado à pessoa (perfil vem do tipo dela) e apaga o pedido. |
| DELETE | `/pedidoscadastro/delete/{id}` | Recusa o pedido. |

Quem tenta entrar com um pedido ainda não aprovado recebe 403 com a mensagem "Sua conta ainda está aguardando aprovação da coordenação."

Em `PUT /usuarios/update`, a senha é opcional: sem ela, a senha atual é mantida.
