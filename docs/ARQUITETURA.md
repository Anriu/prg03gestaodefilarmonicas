# Arquitetura

## Visão geral

Aplicação em camadas com Spring Boot, organizada **por funcionalidade** (`instrumento`, `pessoa`, `material`, `fardamento`). Cada pacote repete as mesmas camadas:

```
Controller (XIController + XController)      → recebe a chamada, registra o log e delega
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

As telas Swing foram removidas. Uma nova interface (outra tela desktop, uma API REST etc.) deve chamar apenas os **Controllers**.

## Camadas

| Camada | Pacote | Responsabilidade |
|---|---|---|
| **Controller** | `*.controller` | Contrato `XIController` + implementação `XController` (`@Controller`). Registra o log e delega ao Service. Não tem regra de negócio. |
| **Service** | `*.service` | Contrato `XIService` + implementação `XService` (`@Service`). Regras de negócio e transações. |
| **Repository** | `*.repository` | Interfaces `JpaRepository` com consultas derivadas e `@Query`. |
| **Entity** | `*.entity` | Classes JPA e enums do domínio. |

## Classes genéricas (`infrastructure`)

| Classe | Papel |
|---|---|
| `PersistenceEntity` | Superclasse das entidades: `id` gerado por sequência e `equals`/`hashCode` pelo ID (seguro para o Hibernate). |
| `GenericService<T>` / `GenericServiceImpl<T>` | CRUD padrão: `save`, `update`, `delete`, `findAll`, `findById` (`null` se não existir). Leituras em transação somente leitura e escritas em transação própria. Cada Service só informa o seu repositório em `getRepository()`. |
| `GenericIController<T>` / `GenericController<T>` | Mesmo CRUD nos Controllers, com log (`@Slf4j`). Cada Controller só informa o seu Service em `getService()`. |

Para criar um CRUD novo: entity → repository → `XIService`/`XService` estendendo as genéricas → `XIController`/`XController`. Os métodos de CRUD vêm prontos.

## Operações por módulo

Além do CRUD genérico, cada Controller expõe:

| Controller | Métodos específicos |
|---|---|
| `InstrumentoController` | `listarDisponiveis()`: instrumentos sem aluno |
| `PessoaController` | só o CRUD |
| `PartituraController` | `findByNome(nome)`, `findByCompositor(compositor)` |
| `EstanteController` | `findByModelo(modelo)` |
| `PecaFardamentoController` | `findByTipoPeca(tipo)`, `findByTamanho(tamanho)` |
| `FardaController` | `findByTipoFarda(tipo)`, `findByNome(nome)` |
| `EntregaFardaController` | `findByMusico(musicoId)`, `listarDevolucoesAtrasadas()` |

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

Os Controllers devolvem as próprias entidades, e a transação termina ao sair do Service. Por isso, relacionamentos `LAZY` (ex.: `Monitor.alunos`, `Farda.pecas`, `EntregaFarda.pecasEntregues`) só podem ser percorridos dentro de um Service. Se a interface precisar deles, crie um método no Service que os carregue.
