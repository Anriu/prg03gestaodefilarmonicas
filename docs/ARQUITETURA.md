# Arquitetura

## Visão geral

Aplicação em camadas com Spring Boot, organizada **por funcionalidade** (`instrumento`, `pessoa`, `material`, `fardamento`). Cada pacote repete as mesmas camadas:

```
Controller (@RestController)                 → recebe/devolve DTOs e converte com o ObjectMapperUtil
        │
        ▼
Service (XIService + XService)               → regras de negócio e transações
        │
        ▼
Repository (XRepository : JpaRepository)     → consultas ao banco
        │
        ▼
Entity (JPA)  ⇄  PostgreSQL / Supabase
```

As telas Swing foram removidas. O sistema agora é uma **API REST**: qualquer cliente (Postman, frontend web etc.) acessa os dados pelos endpoints HTTP dos Controllers.

## Camadas

| Camada | Pacote | Responsabilidade |
|---|---|---|
| **Controller** | `*.controller` | `@RestController` com os mappings HTTP. Recebe um DTO de entrada, converte para entidade com o `ObjectMapperUtil`, chama o Service e converte o resultado para um DTO de saída. Não tem regra de negócio. |
| **DTO** | `*.dto` | Objetos de transferência: o que entra (`XPostRequestDto`, `XPutRequestDto`) e o que sai (`XGetResponseDto`). A entidade nunca é exposta na API. |
| **Service** | `*.service` | Contrato `XIService` + implementação `XService` (`@Service`). Regras de negócio, transações e resolução dos relacionamentos recebidos por ID. |
| **Repository** | `*.repository` | Interfaces `JpaRepository` com consultas derivadas e `@Query`. |
| **Entity** | `*.entity` | Classes JPA e enums do domínio. |

## Classes de `infrastructure`

| Classe | Papel |
|---|---|
| `entity.PersistenceEntity` | Superclasse das entidades: `id` gerado por sequência e `equals`/`hashCode` pelo ID. |
| `service.GenericService<T>` / `GenericServiceImpl<T>` | CRUD padrão (`save`, `update`, `delete`, `findAll`, `findById`). `findById` e `update` lançam `NotFoundException` para ID inexistente. Também oferece `buscarRelacionado` e `buscarRelacionados`, que transformam IDs em entidades. |
| `mapper.ObjectMapperUtil` | Conversão entidade ↔ DTO com a biblioteca **ModelMapper** (`map` e `mapAll`). |
| `exception.BusinessException` | Regra de negócio violada → **400**. |
| `exception.NotFoundException` | Registro inexistente → **404**. |
| `exception.ErrorResponse` | Corpo JSON padrão dos erros (`timestamp`, `status`, `message` e, em erros de validação, `errors`). |
| `exception.ApiExceptionHandler` | `@RestControllerAdvice` que captura as exceções e monta a resposta de erro. |

Para criar um CRUD novo: entity → repository → `XIService`/`XService` → DTOs (`XPostRequestDto`, `XPutRequestDto`, `XGetResponseDto`) → `XController`.

## DTOs

Cada recurso tem três DTOs:

| DTO | Uso | Diferença |
|---|---|---|
| `XPostRequestDto` | corpo do `POST /save` | sem `id` (gerado pelo banco) |
| `XPutRequestDto` | corpo do `PUT /update` | estende o Post e acrescenta o `id` |
| `XGetResponseDto` | todas as respostas | dados que saem da API, com relacionamentos resumidos |

**Relacionamentos por ID.** Na entrada, os vínculos chegam só como IDs (`instrumentoId`, `monitorId`, `musicoId`, `pecaIds`, `instrumentoIds`) e o Service busca as entidades. ID inexistente → 404. Na saída, o relacionamento vem resumido (`InstrumentoResumoResponseDto`, `PessoaResumoResponseDto`) ou completo, no caso das peças.

**Herança (Instrumento e Pessoa).** As classes base são abstratas, então o campo `tipo` do DTO define a subclasse criada (método `classeEntidade()` do DTO):
`Instrumento` → `"Madeira"`, `"Metal"`, `"Percussão"`; `Pessoa` → `"Aluno"`, `"Musico"`, `"Monitor"`, `"Maestro"`. Na resposta, campos que não pertencem ao tipo são omitidos. O tipo não pode ser alterado no `update`.

## Endpoints REST

Todos os controllers seguem o mesmo padrão (base `http://localhost:8080`):

| Método | Rota | Corpo | Resposta |
|---|---|---|---|
| `GET` | `/{recurso}/findall` | — | `200` com a lista |
| `GET` | `/{recurso}/findbyid/{id}` | — | `200`, ou `404` se não existir |
| `POST` | `/{recurso}/save` | `XPostRequestDto` | `201` com o registro salvo |
| `PUT` | `/{recurso}/update` | `XPutRequestDto` (com `id`) | `200`, ou `404` se o `id` não existir |
| `DELETE` | `/{recurso}/delete/{id}` | — | `200`, ou `404` se não existir |

| Recurso | Rota base | Buscas específicas (`GET`) |
|---|---|---|
| Instrumento | `/instrumentos` | `/listardisponiveis` |
| Pessoa | `/pessoas` | — |
| Partitura | `/partituras` | `/findbynome?nome=`, `/findbycompositor?compositor=` |
| Estante | `/estantes` | `/findbymodelo?modelo=` |
| Peça de fardamento | `/pecasfardamento` | `/findbytipopeca?tipoPeca=`, `/findbytamanho?tamanho=` |
| Farda | `/fardas` | `/findbytipofarda?tipoFarda=`, `/findbynome?nome=` |
| Entrega de farda | `/entregasfarda` | `/findbymusico?musicoId=`, `/listardevolucoesatrasadas` |

### Exemplos de corpo (POST)

```json
// /instrumentos/save
{ "tipo": "Madeira", "nome": "Clarinete", "estadoConservacao": "Funcionando", "tonalidade": "Si Bemol", "tipoPalheta": "Palheta Simples" }

// /pessoas/save
{ "tipo": "Aluno", "nome": "Maria Souza", "cpf": "12345678909", "dataNascimento": "21/05/2010", "matricula": "2026-001", "instrumentoId": 1, "monitorId": 3 }

// /partituras/save
{ "nome": "Dois Corações", "compositor": "Pedro Salgado", "estilo": "Dobrado", "instrumentoIds": [1, 2] }

// /fardas/save
{ "nome": "Farda de gala", "tipoFarda": "MASCULINA", "pecaIds": [2, 3] }

// /entregasfarda/save
{ "musicoId": 4, "dataEntrega": "2026-11-29", "dataDevolucaoPrevista": "2026-12-15", "pecaIds": [2] }
```

No `PUT`, envie o mesmo corpo com o `id` do registro.

**Enums:** `tonalidade` usa o nome amigável (`"Dó"`, `"Si Bemol"`, `"Mi Bemol"`, `"Fá"`), porque o enum `Tonalidade` sobrescreve o `toString()`. Os demais enums usam o nome da constante (`"BLUSA"`, `"DISPONIVEL"`, `"MASCULINA"`).

## Validação de campos

Os `RequestDto`s têm anotações do Bean Validation (`jakarta.validation`, dependência `spring-boot-starter-validation`), e os controllers recebem o corpo com `@Valid @RequestBody`. Assim, a validação acontece antes de o Service ser chamado. Os `PutRequestDto`s herdam as regras do `PostRequestDto` e exigem o `id`.

| DTO | Regras |
|---|---|
| `InstrumentoPostRequestDto` | `tipo` e `nome` obrigatórios; `qtdPistoes` ≥ 0 |
| `PessoaPostRequestDto` | `tipo` e `nome` obrigatórios; `cpf` com 11 dígitos (com ou sem pontuação); `bolsa` e `salario` ≥ 0 |
| `EstantePostRequestDto` | `modelo` obrigatório |
| `PartituraPostRequestDto` | `nome` obrigatório |
| `PecaFardamentoPostRequestDto` | `tipoPeca` e `tamanho` obrigatórios; `quantidadeEstoque` ≥ 0 |
| `FardaPostRequestDto` | `nome` obrigatório |
| `EntregaFardaPostRequestDto` | `musicoId` obrigatório; `dataEntrega` não pode estar no futuro |
| Todos os `PutRequestDto` | `id` obrigatório |

Textos também têm limite de tamanho (`@Size`). Regras que dependem do banco (o `musicoId` ser de um músico, o tipo não mudar no update, a devolução não ser antes da entrega...) continuam nos Services.

Quando um campo falha, o `ApiExceptionHandler` sobrescreve `handleMethodArgumentNotValid` e devolve 400 com a lista `errors` no formato `"campo: mensagem"`:

```json
{
  "timestamp": "2026-12-01T17:00:00",
  "status": 400,
  "message": "Cheque o(s) campo(s) com erro(s).",
  "errors": ["nome: O nome do instrumento é obrigatório.", "qtdPistoes: A quantidade de pistões não pode ser negativa."]
}
```

## Tratamento de exceções

O `ApiExceptionHandler` (`@RestControllerAdvice`) intercepta as exceções lançadas durante a requisição e devolve sempre o mesmo formato:

```json
{ "timestamp": "2026-11-29T20:30:00", "status": 404, "message": "Estante com ID 9999 não encontrado(a)." }
```

| Exceção | Status | Exemplos |
|---|---|---|
| `BusinessException` | 400 | excluir instrumento em uso; `tipo` inválido; trocar o tipo no update; monitor que não é Monitor; entrega sem músico ou com datas incoerentes |
| `NotFoundException` | 404 | `findById`, `update` ou `delete` com ID inexistente; ID de relacionamento inexistente |
| `DataIntegrityViolationException` | 409 | excluir registro vinculado a outros (ex.: peça usada numa farda) |
| `MethodArgumentNotValidException` | 400 | campo de DTO inválido; vem com a lista `errors` (veja *Validação de campos*) |
| Erros do Spring (JSON inválido, enum inválido, parâmetro com tipo errado) | 400 | tratados pelo `ResponseEntityExceptionHandler` e devolvidos no mesmo formato (`handleExceptionInternal`) |
| Qualquer outra | 500 | mensagem genérica; detalhes só no log |

O stack trace só vai na resposta se `server.error.include-exception=true` estiver no `application.properties`.

## Injeção de dependências

Todas as camadas usam **injeção pelo construtor** com `@RequiredArgsConstructor` e campos `final` (Lombok).

## Transações e carregamento LAZY

Os métodos que escrevem no banco usam `@Transactional`. O `GenericServiceImpl` é `@Transactional(readOnly = true)` por padrão, e `save`, `update` e `delete` sobrescrevem com `@Transactional`. Os métodos próprios de escrita dos Services (por exemplo `save`/`update` com IDs de relacionamento em `PessoaService`, `PartituraService`, `FardaService` e `EntregaFardaService`, e o `delete` de `InstrumentoService`) também são `@Transactional`. Se uma verificação falhar no meio do método (relacionamento inexistente, regra de negócio), a transação inteira é desfeita e nada fica salvo pela metade. As exceções do projeto estendem `RuntimeException`, então o rollback é automático.

Coleções `LAZY` (ex.: `Farda.pecas`, `Partitura.instrumentos`, `EntregaFarda.pecasEntregues`) são lidas pelo `ObjectMapperUtil` no controller, ao montar o DTO de resposta. Isso funciona porque o Spring mantém a sessão do Hibernate aberta durante a requisição (`spring.jpa.open-in-view`, ligado por padrão). Se essa opção for desligada, as conversões precisam ir para dentro dos Services. `Aluno.monitor` passou a ser carregado junto com o aluno (EAGER) para o mapeamento ler os dados do monitor.
