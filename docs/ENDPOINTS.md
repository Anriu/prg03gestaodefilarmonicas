# Referência dos endpoints

Todos os endpoints ficam em `http://localhost:8080`. Corpos de requisição e de resposta usam JSON. Nenhum endpoint exige autenticação.

Este documento detalha cada recurso. A visão geral das camadas está em [ARQUITETURA.md](ARQUITETURA.md), e as entidades e tabelas em [DOMINIO_E_DADOS.md](DOMINIO_E_DADOS.md).

## Padrão comum

Os onze recursos seguem as mesmas rotas de CRUD:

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
| `matricula` | texto | — | todos |
| `instrumentoId` | número | ID de um instrumento existente | todos |
| `monitorId` | número | ID de uma pessoa do tipo Monitor | todos |
| `naipe` | texto | — | Musico e Monitor |
| `bolsa` | número | maior ou igual a 0 | Monitor |
| `contrato` | texto | — | Maestro |
| `salario` | número | maior ou igual a 0 | Maestro |

Todos os tipos herdam de `Aluno` no modelo, por isso `matricula`, `instrumentoId` e `monitorId` valem para qualquer tipo.

```json
{ "tipo": "Aluno", "nome": "Maria Souza", "cpf": "123.456.789-09", "dataNascimento": "21/05/2010", "matricula": "2026-001", "instrumentoId": 1, "monitorId": 3 }
```

Na resposta, `instrumento` e `monitor` vêm resumidos (`id`, `nome`, `tipo`).

**Regras**
- `tipo` inválido ou alterado no `update`: `400`.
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
