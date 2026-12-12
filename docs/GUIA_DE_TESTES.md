# Guia de execução e testes

## Rodando a aplicação

1. Abra o projeto no IntelliJ IDEA e espere o Maven baixar as dependências. Se o `pom.xml` mudou, recarregue com **Ctrl+Shift+O**.
2. Rode a classe `br.com.ifba.Application` pelo botão ▶.
3. Quando aparecer `Contexto Spring inicializado com sucesso` no console, a API está no ar em `http://localhost:8080`.

Pelo terminal também funciona: `mvnw.cmd spring-boot:run` no Windows ou `./mvnw spring-boot:run` no Linux/macOS.

O banco é o PostgreSQL do Supabase configurado no `application.properties`. Se o projeto do Supabase estiver pausado, a aplicação não sobe: reative o projeto pelo painel do Supabase.

## Teste automatizado

```bash
mvnw.cmd test
```

O `DemoApplicationTests` só verifica se o contexto do Spring sobe. Ele usa o banco de verdade, então precisa do Supabase ativo.

## Login no Postman

Todas as rotas, menos o login, pedem token.

1. `POST http://localhost:8080/auth/login` com `{"login":"admin@f25.com","senha":"<APP_ADMIN_SENHA do .env>"}`.
2. Copie o `token` da resposta.
3. Nas outras requisições: aba **Authorization** → **Bearer Token** → cole o token. Para não repetir, configure isso na coleção ou na pasta, e as requisições de dentro herdam.

| Requisição | Esperado |
|---|---|
| Qualquer rota sem token | `401` |
| Login com senha errada | `401` |
| `POST /usuarios/save` com `{"login":"musico@f25.com","senha":"senha123","pessoaId":<id de um músico>}` | `201`, com `perfil: MUSICO` |
| Login como esse músico e `GET /instrumentos/findall` | `403` |
| `GET /minhaconta/partes` como músico | só as partes do naipe dele |
| `GET /minhaconta/downloadparte/{id}` de outro naipe | `403` |
| `PUT /partesinstrumentais/liberar/{id}?liberada=true` como monitor, depois `GET /minhaconta/partes` como aluno | a parte aparece para o aluno |
| `POST /entregasmaterial/save` como monitor para músico de outro naipe | `403` |
| `DELETE /usuarios/delete/<id do admin>` sendo o único admin | `400` |
| `PUT /minhaconta/senha` e depois qualquer rota com o token antigo | `401`; o token novo da resposta funciona |
| Desativar um usuário (`PUT /usuarios/update` com `"ativo": false`) e usar o token que ele já tinha | `401` |

## Roteiro no Postman

Os passos abaixo usam o token do administrador.


Os testes abaixo seguem uma ordem, porque os cadastros dependem uns dos outros. Use os IDs que a API devolver em cada `save`.

### 1. Cadastros básicos

| # | Requisição | Corpo | Esperado |
|---|---|---|---|
| 1 | `POST /instrumentos/save` | `{"tipo":"Madeira","nome":"Clarinete","tonalidade":"Si Bemol"}` | `201` |
| 2 | `POST /pessoas/save` | `{"tipo":"Monitor","nome":"Carlos Lima","naipe":"Clarinetes","bolsa":300}` | `201` |
| 3 | `POST /pessoas/save` | `{"tipo":"Aluno","nome":"Maria Souza","instrumentoId":1,"monitorId":2}` | `201`, com `instrumento` e `monitor` resumidos |
| 4 | `POST /estantes/save` | `{"modelo":"Dobrável"}` | `201` |
| 5 | `POST /partituras/save` | `{"nome":"Dois Corações","tipo":"MUSICA_UNICA"}` | `201` |
| 5b | `POST /partesinstrumentais/save` | `{"partituraId":5,"voz":"Clarinete 1","naipe":"Clarinetes"}` | `201`, com `arquivo` nulo |
| 5c | `POST /apresentacoes/save` | `{"data":"2026-12-24","local":"Praça da Matriz","musicoIds":[2],"partituraIds":[5]}` | `201` |
| 5d | `POST /materiais/save` | `{"tipo":"Palheta","marca":"Vandoren","quantidadeEstoque":10}` | `201` |
| 5e | `POST /entregasmaterial/save` | `{"musicoId":2,"materialId":<id da palheta>,"quantidade":3}` | `201`; a palheta passa a ter 7 em estoque |
| 6 | `POST /pecasfardamento/save` | `{"tipoPeca":"BLUSA","tamanho":"M","quantidadeEstoque":5}` | `201` |
| 7 | `POST /fardas/save` | `{"nome":"Farda de gala","tipoFarda":"MASCULINA","pecaIds":[1]}` | `201` |
| 8 | `POST /entregasfarda/save` | `{"musicoId":2,"pecaIds":[1]}` | `201`, com `dataEntrega` igual a hoje |

### 2. Validações (`400` com a lista `errors`)

| Requisição | Corpo | Mensagem esperada em `errors` |
|---|---|---|
| `POST /estantes/save` | `{}` | `modelo: O modelo da estante é obrigatório.` |
| `POST /instrumentos/save` | `{"qtdPistoes":-1}` | erros de `tipo`, `nome` e `qtdPistoes` |
| `POST /pessoas/save` | `{"tipo":"Aluno","nome":"Ana","cpf":"123"}` | `cpf: O CPF deve ter 11 dígitos (com ou sem pontuação).` |
| `PUT /estantes/update` | `{"modelo":"Fixa"}` | `id: O id é obrigatório para atualizar.` |
| `POST /entregasfarda/save` | `{"musicoId":2,"dataEntrega":"2099-01-01"}` | `dataEntrega: A data de entrega não pode estar no futuro.` |

### 3. Regras de negócio

| Requisição | Esperado |
|---|---|
| `POST /instrumentos/save` com `"tipo":"Corda"` | `400`, tipo inválido |
| `PUT /instrumentos/update` trocando `"tipo"` de um instrumento existente | `400`, o tipo não pode mudar |
| `DELETE /instrumentos/delete/1` com o instrumento ainda usado pela aluna | `400` |
| `POST /pessoas/save` com `monitorId` de um Aluno | `400`, a pessoa não é monitor |
| `POST /entregasfarda/save` com `musicoId` de um Aluno | `400`, a pessoa não é músico |
| `POST /entregasfarda/save` com `dataDevolucaoPrevista` antes da `dataEntrega` | `400` |
| `GET /estantes/findbyid/9999` | `404` |
| `DELETE /pecasfardamento/delete/1` com a peça usada numa farda | `409` |

### 4. Paginação

| Requisição | Esperado |
|---|---|
| `GET /estantes/findall` | `200`, registros em `content`, `size` = 20 |
| `GET /estantes/findall?page=0&size=2` | no máximo 2 registros, `totalPages` calculado |
| `GET /pessoas/findall?sort=nome,desc` | pessoas em ordem alfabética decrescente |
| `GET /estantes/findall?page=50` | `200` com `content` vazio |

### 5. Upload de PDF

No Postman, para enviar um arquivo:
1. Método `POST` e URL `http://localhost:8080/partesinstrumentais/uploadarquivo/{id}`.
2. Aba **Body** → **form-data**.
3. Na linha nova, digite `arquivo` no campo *Key*, troque o tipo de *Text* para **File** e escolha o PDF em *Value*.
4. Envie. A resposta traz `"arquivo": "parte-{id}.pdf"`.

| Requisição | Esperado |
|---|---|
| Upload de um PDF numa parte | `200`, com o nome do arquivo |
| Upload de um `.png` ou `.txt` | `400`, "O arquivo enviado não é um PDF." |
| `GET /partesinstrumentais/downloadarquivo/{id}` | `200`, o Postman mostra o PDF |
| Download de uma parte sem PDF | `404` |
| `POST /partituras/uploadgrade/{id}` e `GET /partituras/downloadgrade/{id}` | mesmo comportamento, para a grade do maestro |
| `PUT /partesinstrumentais/update` depois do upload | `200`, e o `arquivo` continua lá |

Os arquivos ficam na pasta `arquivos/` do projeto, que está no `.gitignore`.

### 6. Estoque de material

| Requisição | Esperado |
|---|---|
| `POST /entregasmaterial/save` com quantidade maior que o estoque | `400`, mostrando o disponível |
| `PUT /entregasmaterial/update` mudando a quantidade de 3 para 5 | `200`; o estoque cai mais 2 |
| `DELETE /entregasmaterial/delete/{id}` | `200`; a quantidade volta ao estoque |
| `GET /materiais/listarestoquebaixo?limite=10` | materiais com 10 ou menos em estoque |

### 7. Escola, opiniões e teoria

| Requisição | Esperado |
|---|---|
| Como monitor: `POST /aulas/save` sem `monitorId` | `201`, com o monitor logado |
| `PUT /aulas/chamada/{id}` com um aluno de outro monitor | `400` |
| `GET /observacoes/findbyaluno/{id}` como monitor, para aluno que não acompanha | `403` |
| Como aluno: `POST /opinioes/enviar` com `"anonima": true` e depois `GET /opinioes/findbyid/{id}` como maestro | `autor` nulo |
| `POST /opinioes/enviar` com `AVALIACAO_REPERTORIO` sem `nota` | `400` |
| `GET /teoria/abrirlicao/{id}` sem token | `200`, questões sem `respostaCorreta` |
| `POST /teoria/responder/{id}` sem token | `401` |
| Como aluno: `POST /teoria/responder/{id}` e depois `GET /teoria/meuprogresso` | nota e a melhor nota na lição |

## Testando o WebClient (`SpringClient`)

1. Deixe a aplicação rodando.
2. Abra `br.com.ifba.client.SpringClient` e clique no ▶ ao lado do `main`.
3. No console do `SpringClient` aparecem duas linhas de log:
   - a página de estantes devolvida pelo `GET /estantes/findall`;
   - a estante criada pelo `POST /estantes/save`, com `"modelo":"Estante dobrável"`.
4. Confira no Postman com `GET /estantes/findall`: a estante nova está no `content`.

Se a aplicação não estiver rodando, o `SpringClient` falha com `Connection refused`.
