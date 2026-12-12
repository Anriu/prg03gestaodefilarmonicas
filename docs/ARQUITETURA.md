# Arquitetura

## Visão geral

Aplicação em camadas com Spring Boot, organizada **por funcionalidade** (`instrumento`, `pessoa`, `material`, `apresentacao`, `acessorio`, `fardamento`, `usuario`, `minhaconta`). Cada pacote repete as mesmas camadas:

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
| `service.GenericService<T>` / `GenericServiceImpl<T>` | CRUD padrão (`save`, `update`, `delete`, `findAll` paginado, `findById`). `findById` e `update` lançam `NotFoundException` para ID inexistente. Também oferece `buscarRelacionado` e `buscarRelacionados`, que transformam IDs em entidades. |
| `mapper.ObjectMapperUtil` | Conversão entidade ↔ DTO com a biblioteca **ModelMapper** (`map` e `mapAll`). |
| `arquivo.ArquivoIService` / `ArquivoService` | Guarda os PDFs enviados numa pasta do servidor (`arquivos.diretorio`), lê e apaga. Recusa arquivos que não começam com a assinatura de PDF. |
| `security.SecurityConfig` | Regras de acesso por rota e perfil, BCrypt e a chave dos tokens JWT; erros 401/403 no formato da API. |
| `security.TokenIService` / `TokenService` | Gera o token JWT do login (login, perfil e ID do usuário). |
| `security.AdminInicial` | Cria o primeiro administrador ao subir a aplicação. |
| `exception.BusinessException` | Regra de negócio violada → **400**. |
| `exception.NotFoundException` | Registro inexistente → **404**. |
| `exception.UnauthorizedException` | Login inválido ou usuário não logado → **401**. |
| `exception.ForbiddenException` | Registro que não é do usuário logado → **403**. |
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

**Relacionamentos por ID.** Na entrada, os vínculos chegam só como IDs (`instrumentoId`, `monitorId`, `musicoId`, `pecaIds`, `partituraId`, `musicoIds`, `partituraIds`, `materialId`) e o Service busca as entidades. ID inexistente → 404. Na saída, o relacionamento vem resumido (`InstrumentoResumoResponseDto`, `PessoaResumoResponseDto`) ou completo, no caso das peças.

**Herança (Instrumento e Pessoa).** As classes base são abstratas, então o campo `tipo` do DTO define a subclasse criada (método `classeEntidade()` do DTO):
`Instrumento` → `"Madeira"`, `"Metal"`, `"Percussão"`; `Pessoa` → `"Aluno"`, `"Musico"`, `"Monitor"`, `"Maestro"`. Na resposta, campos que não pertencem ao tipo são omitidos. O tipo não pode ser alterado no `update`.

## Endpoints REST

Todos os controllers seguem o mesmo padrão (base `http://localhost:8080`):

| Método | Rota | Corpo | Resposta |
|---|---|---|---|
| `GET` | `/{recurso}/findall` (`?page=&size=&sort=`) | — | `200` com uma página de registros |
| `GET` | `/{recurso}/findbyid/{id}` | — | `200`, ou `404` se não existir |
| `POST` | `/{recurso}/save` | `XPostRequestDto` | `201` com o registro salvo |
| `PUT` | `/{recurso}/update` | `XPutRequestDto` (com `id`) | `200`, ou `404` se o `id` não existir |
| `DELETE` | `/{recurso}/delete/{id}` | — | `200`, ou `404` se não existir |

| Recurso | Rota base | Buscas específicas (`GET`) |
|---|---|---|
| Instrumento | `/instrumentos` | `/listardisponiveis` |
| Pessoa | `/pessoas` | — |
| Partitura | `/partituras` | `/findbynome?nome=`, `/findbycompositor?compositor=`, `/findbytipo?tipo=`, `/downloadgrade/{id}` |
| Parte instrumental | `/partesinstrumentais` | `/findbypartitura?partituraId=`, `/findbynaipe?naipe=`, `/downloadarquivo/{id}`, `PUT /liberar/{id}?liberada=` |
| Apresentação | `/apresentacoes` | `/listarproximas` |
| Material avulso | `/materiais` | `/findbytipo?tipo=`, `/listarestoquebaixo?limite=` |
| Entrega de material | `/entregasmaterial` | `/findbymusico?musicoId=` |
| Usuário | `/usuarios` | — |
| Estante | `/estantes` | `/findbymodelo?modelo=` |
| Peça de fardamento | `/pecasfardamento` | `/findbytipopeca?tipoPeca=`, `/findbytamanho?tamanho=` |
| Farda | `/fardas` | `/findbytipofarda?tipoFarda=`, `/findbynome?nome=` |
| Entrega de farda | `/entregasfarda` | `/findbymusico?musicoId=`, `/listardevolucoesatrasadas` |

### Paginação no `findall`

Os `findall` recebem um `Pageable` como parâmetro e devolvem `ResponseEntity<Page<XGetResponseDto>>`. O Service repassa o `Pageable` para o `findAll(pageable)` que o `JpaRepository` já oferece. No controller, o `map` da `Page` converte cada entidade em DTO com a lambda `c -> objectMapperUtil.map(c, XGetResponseDto.class)`.

A página, o tamanho e a ordenação vêm da URL. Sem parâmetros, o Spring usa a página `0` com `20` registros.

| Parâmetro | Exemplo |
|---|---|
| `page` (começa em 0) | `/estantes/findall?page=1` |
| `size` (registros por página) | `/estantes/findall?size=3` |
| `sort` (campo e direção) | `/pessoas/findall?sort=nome,desc` |

A resposta traz a lista em `content` e os dados da paginação em `pageable`, `totalPages`, `totalElements`, `size`, `number` etc.

### Exemplos de corpo (POST)

```json
// /instrumentos/save
{ "tipo": "Madeira", "nome": "Clarinete", "estadoConservacao": "Funcionando", "tonalidade": "Si Bemol", "tipoPalheta": "Palheta Simples" }

// /pessoas/save
{ "tipo": "Aluno", "nome": "Maria Souza", "cpf": "12345678909", "dataNascimento": "21/05/2010", "matricula": "2026-001", "instrumentoId": 1, "monitorId": 3 }

// /partituras/save
{ "nome": "Dois Corações", "compositor": "Pedro Salgado", "anoPublicacao": 1952, "estilo": "Dobrado", "tipo": "MUSICA_UNICA" }

// /partesinstrumentais/save
{ "partituraId": 5, "voz": "Clarinete 1", "naipe": "Clarinetes" }

// /apresentacoes/save
{ "data": "2026-12-24", "horario": "19:30", "local": "Praça da Matriz", "musicoIds": [4, 7], "partituraIds": [5, 6] }

// /materiais/save
{ "tipo": "Palheta", "marca": "Vandoren", "tipoPalheta": "simples", "numeracao": "2.5", "instrumentoIndicado": "Clarinete", "quantidadeEstoque": 20 }

// /entregasmaterial/save
{ "musicoId": 4, "materialId": 9, "quantidade": 2 }

// /fardas/save
{ "nome": "Farda de gala", "tipoFarda": "MASCULINA", "pecaIds": [2, 3] }

// /entregasfarda/save
{ "musicoId": 4, "dataEntrega": "2026-11-29", "dataDevolucaoPrevista": "2026-12-15", "pecaIds": [2] }
```

No `PUT`, envie o mesmo corpo com o `id` do registro.

**Enums:** `tonalidade` usa o nome amigável (`"Dó"`, `"Si Bemol"`, `"Mi Bemol"`, `"Fá"`), porque o enum `Tonalidade` sobrescreve o `toString()`. Os demais enums usam o nome da constante (`"BLUSA"`, `"DISPONIVEL"`, `"MASCULINA"`).

## Consumo da API com WebClient

A classe `client.SpringClient` é um cliente da própria API, feito com o `WebClient` do Spring WebFlux (dependência `spring-boot-starter-webflux`). Ela monta o WebClient com o builder, definindo a URL base (`http://localhost:8080/estantes/`) e o cabeçalho `Content-Type: application/json`, e faz duas requisições:

- **GET** `/findall`: `webClient.get().uri("/findall").retrieve().bodyToMono(String.class).block()`
- **POST** `/save`: envia um `EstantePostRequestDto` com `.body(Mono.just(dto), EstantePostRequestDto.class)`

O `block()` espera a resposta, deixando a chamada síncrona. Para testar, suba a aplicação e depois execute o `main` do `SpringClient`: as respostas aparecem no log.

## Login e perfis de acesso

A API usa **Spring Security** com **JWT** e não guarda sessão.

1. `POST /auth/login` com `{"login": "...", "senha": "..."}` devolve um `token`.
2. As outras requisições mandam o cabeçalho `Authorization: Bearer <token>`.
3. O token vale 8 horas (`jwt.expiracao-horas`) e leva o perfil do usuário. Sem token: `401`. Perfil sem permissão: `403`.

**Validação do token.** O `JwtDecoder` confere a assinatura HS256, a validade (`exp`/`nbf`) e o emissor (`iss = gestao-filarmonicas`). Depois, o `TokenAtivoValidator` consulta o usuário e recusa o token (`401`) se ele não existir mais, estiver inativo, tiver mudado de perfil ou se a versão do token (`versao`) for diferente da atual. A versão sobe quando o usuário troca a senha (`PUT /minhaconta/senha`, que já devolve um token novo) e sempre que a administração o atualiza. A chave `jwt.segredo` precisa ter pelo menos 32 caracteres, senão a aplicação não sobe. No login, a senha é conferida com BCrypt mesmo quando o login não existe, para o tempo de resposta não revelar quais logins estão cadastrados.

Na primeira execução, o `AdminInicial` cria o administrador definido em `app.admin.login` e `app.admin.senha` (`admin@f25.com`, com a senha de `APP_ADMIN_SENHA`). Senhas e chaves ficam no arquivo `.env` (fora do Git, modelo em `.env.example`) e, no servidor, nas variáveis de ambiente do Render.

**Usuário e pessoa.** O `Usuario` (login, senha com BCrypt, perfil, ativo) fica separado da `Pessoa`. Com `pessoaId`, o perfil vem do tipo da pessoa: Maestro → `MAESTRO`, Monitor → `MONITOR`, Musico → `MUSICO`, Aluno → `ALUNO`. Sem `pessoaId`, o usuário só pode ser `ADMIN`. O sistema não deixa excluir nem rebaixar o último administrador.

**Permissões** (regras em `infrastructure/security/SecurityConfig`):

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
| `GET /minhaconta/aulas` | aluno: próximas aulas do seu monitor; monitor: as próprias próximas aulas; demais: lista vazia |

Na escola, o `AcessoEscolaService` concentra a regra do monitor: ele só acessa as próprias aulas e os alunos que acompanha (`Aluno.monitor`). Aulas, chamada, observações, diagnósticos e o progresso na teoria usam essa mesma conferência. As opiniões seguem o naipe: o monitor lê só as do próprio naipe (`OpiniaoService`).

Duas regras ficam no Service, porque dependem de quem está logado: o monitor só registra entrega de material para músicos do próprio naipe (`EntregaMaterialService`), e o download em `/minhaconta` confere se a parte é do usuário (`MinhaContaService`).

## Upload e download de PDF

As partituras guardam a grade do maestro, e cada parte instrumental guarda o PDF da sua voz. Os arquivos ficam numa pasta do servidor (`arquivos.diretorio` no `application.properties`, padrão `arquivos/`), e o banco guarda só o nome do arquivo.

| Ação | Rota | Como enviar |
|---|---|---|
| Enviar a grade | `POST /partituras/uploadgrade/{id}` | `form-data`, campo `arquivo` com o PDF |
| Abrir a grade | `GET /partituras/downloadgrade/{id}` | — |
| Enviar o PDF de uma parte | `POST /partesinstrumentais/uploadarquivo/{id}` | `form-data`, campo `arquivo` com o PDF |
| Abrir o PDF de uma parte | `GET /partesinstrumentais/downloadarquivo/{id}` | — |

- O arquivo precisa ser PDF de verdade: o `ArquivoService` confere os primeiros bytes (`%PDF-`). Outro tipo devolve `400`.
- O limite é 20 MB por arquivo (`spring.servlet.multipart.max-file-size`).
- Enviar de novo substitui o arquivo anterior. Os nomes são fixos: `partitura-{id}-grade.pdf` e `parte-{id}.pdf`.
- O `PUT` de partitura ou de parte mantém o PDF já enviado. Excluir a partitura apaga as partes e todos os PDFs dela.
- Para obras que hoje estão num único PDF, envie o mesmo arquivo em cada parte e preencha `paginaInicial` e `paginaFinal`.

## Validação de campos

Os `RequestDto`s têm anotações do Bean Validation (`jakarta.validation`, dependência `spring-boot-starter-validation`), e os controllers recebem o corpo com `@Valid @RequestBody`. Assim, a validação acontece antes de o Service ser chamado. Os `PutRequestDto`s herdam as regras do `PostRequestDto` e exigem o `id`.

| DTO | Regras |
|---|---|
| `InstrumentoPostRequestDto` | `tipo` e `nome` obrigatórios; `qtdPistoes` ≥ 0 |
| `PessoaPostRequestDto` | `tipo` e `nome` obrigatórios; `cpf` com 11 dígitos (com ou sem pontuação); `bolsa` e `salario` ≥ 0 |
| `EstantePostRequestDto` | `modelo` obrigatório |
| `PartituraPostRequestDto` | `nome` obrigatório; `anoPublicacao` entre 1000 e 2100 |
| `ParteInstrumentalPostRequestDto` | `partituraId` e `voz` obrigatórios; páginas maiores que zero |
| `ApresentacaoPostRequestDto` | `data` e `local` obrigatórios |
| `MaterialPostRequestDto` | `tipo` obrigatório; `quantidadeEstoque` ≥ 0; `volumeMl` > 0 |
| `EntregaMaterialPostRequestDto` | `musicoId`, `materialId` e `quantidade` (> 0) obrigatórios; `dataEntrega` não pode estar no futuro |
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

Coleções `LAZY` (ex.: `Farda.pecas`, `Partitura.partes`, `Apresentacao.repertorio`, `EntregaFarda.pecasEntregues`) são lidas pelo `ObjectMapperUtil` no controller, ao montar o DTO de resposta. Isso funciona porque o Spring mantém a sessão do Hibernate aberta durante a requisição (`spring.jpa.open-in-view`, ligado por padrão). Se essa opção for desligada, as conversões precisam ir para dentro dos Services. `Aluno.monitor` passou a ser carregado junto com o aluno (EAGER) para o mapeamento ler os dados do monitor.
