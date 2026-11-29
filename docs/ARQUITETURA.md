# Arquitetura

## Visão geral

Aplicação em camadas com Spring Boot, organizada **por funcionalidade** (`instrumento`, `pessoa`, `material`, `fardamento`). Cada pacote repete as mesmas camadas:

```
Controller (@RestController)                 → recebe a requisição HTTP e delega ao Service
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
| **Controller** | `*.controller` | `@RestController` com os mappings HTTP (`@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`). Recebe a requisição, chama o Service e devolve `ResponseEntity` com o status HTTP. Não tem regra de negócio. |
| **Service** | `*.service` | Contrato `XIService` + implementação `XService` (`@Service`). Regras de negócio e transações. |
| **Repository** | `*.repository` | Interfaces `JpaRepository` com consultas derivadas e `@Query`. |
| **Entity** | `*.entity` | Classes JPA e enums do domínio. |

## Classes genéricas (`infrastructure`)

| Classe | Papel |
|---|---|
| `PersistenceEntity` | Superclasse das entidades: `id` gerado por sequência e `equals`/`hashCode` pelo ID (seguro para o Hibernate). |
| `GenericService<T>` / `GenericServiceImpl<T>` | CRUD padrão: `save`, `update`, `delete`, `findAll`, `findById` (`null` se não existir). Leituras em transação somente leitura e escritas em transação própria. Cada Service só informa o seu repositório em `getRepository()`. |

Para criar um CRUD novo: entity → repository → `XIService`/`XService` estendendo as genéricas → `XController` (`@RestController`) com os mappings.

## Endpoints REST

Todos os controllers seguem o mesmo padrão (base `http://localhost:8080`):

| Método | Rota | Corpo | Resposta |
|---|---|---|---|
| `GET` | `/{recurso}/findall` | — | `200` com a lista |
| `GET` | `/{recurso}/findbyid/{id}` | — | `200` com o registro ou `404` se não existir |
| `POST` | `/{recurso}/save` | JSON do registro | `201` com o registro salvo |
| `PUT` | `/{recurso}/update` | JSON do registro com `id` | `200` com o registro atualizado |
| `DELETE` | `/{recurso}/delete` | JSON com o `id` | `200` |

| Recurso | Rota base | Buscas específicas (`GET`) |
|---|---|---|
| Instrumento | `/instrumentos` | `/listardisponiveis` |
| Pessoa | `/pessoas` | — |
| Partitura | `/partituras` | `/findbynome?nome=`, `/findbycompositor?compositor=` |
| Estante | `/estantes` | `/findbymodelo?modelo=` |
| Peça de fardamento | `/pecasfardamento` | `/findbytipopeca?tipoPeca=`, `/findbytamanho?tamanho=` |
| Farda | `/fardas` | `/findbytipofarda?tipoFarda=`, `/findbynome?nome=` |
| Entrega de farda | `/entregasfarda` | `/findbymusico?musicoId=`, `/listardevolucoesatrasadas` |

**Herança no JSON:** `Instrumento` e `Pessoa` são abstratas, então o campo `tipo` define a classe criada:
`Instrumento` → `"Madeira"`, `"Metal"`, `"Percussão"`; `Pessoa` → `"Aluno"`, `"Musico"`, `"Monitor"`, `"Maestro"`.

Exemplo (`POST /pessoas/save`):

```json
{ "tipo": "Aluno", "nome": "Maria Souza", "cpf": "12345678909", "dataNascimento": "21/05/2010", "matricula": "2026-001" }
```

## Injeção de dependências

Todas as camadas usam **injeção pelo construtor** com `@RequiredArgsConstructor` e campos `final` (Lombok).

## Tratamento de erros

Regras de negócio lançam exceções com mensagem legível, para quem chamar exibir ao usuário:

| Exceção | Quando |
|---|---|
| `IllegalStateException` | Exclusão de instrumento alocado a aluno ou vinculado a partitura |
| `IllegalArgumentException` | Entrega de farda sem músico ou com devolução anterior à entrega |
| `DataIntegrityViolationException` (Spring) | Exclusão de registro ainda referenciado por outro (ex.: peça usada numa farda) |

## Transações e carregamento LAZY

Os Controllers devolvem as próprias entidades em JSON. `Monitor.alunos` é ignorado no JSON (`@JsonIgnore`) para evitar recursão infinita, e os proxies LAZY são tratados por `@JsonIgnoreProperties` em `PersistenceEntity`. Fora da requisição, relacionamentos `LAZY` (ex.: `Monitor.alunos`, `Farda.pecas`, `EntregaFarda.pecasEntregues`) só podem ser percorridos dentro de um Service. Se a interface precisar deles, crie um método no Service que os carregue.
