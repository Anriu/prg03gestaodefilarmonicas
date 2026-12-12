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

## Roteiro no Postman

Os testes abaixo seguem uma ordem, porque os cadastros dependem uns dos outros. Use os IDs que a API devolver em cada `save`.

### 1. Cadastros básicos

| # | Requisição | Corpo | Esperado |
|---|---|---|---|
| 1 | `POST /instrumentos/save` | `{"tipo":"Madeira","nome":"Clarinete","tonalidade":"Si Bemol"}` | `201` |
| 2 | `POST /pessoas/save` | `{"tipo":"Monitor","nome":"Carlos Lima","naipe":"Clarinetes","bolsa":300}` | `201` |
| 3 | `POST /pessoas/save` | `{"tipo":"Aluno","nome":"Maria Souza","instrumentoId":1,"monitorId":2}` | `201`, com `instrumento` e `monitor` resumidos |
| 4 | `POST /estantes/save` | `{"modelo":"Dobrável"}` | `201` |
| 5 | `POST /partituras/save` | `{"nome":"Dois Corações","instrumentoIds":[1]}` | `201` |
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

## Testando o WebClient (`SpringClient`)

1. Deixe a aplicação rodando.
2. Abra `br.com.ifba.client.SpringClient` e clique no ▶ ao lado do `main`.
3. No console do `SpringClient` aparecem duas linhas de log:
   - a página de estantes devolvida pelo `GET /estantes/findall`;
   - a estante criada pelo `POST /estantes/save`, com `"modelo":"Estante dobrável"`.
4. Confira no Postman com `GET /estantes/findall`: a estante nova está no `content`.

Se a aplicação não estiver rodando, o `SpringClient` falha com `Connection refused`.
