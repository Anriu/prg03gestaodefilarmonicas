# Histórico das atividades

O que cada atividade da disciplina acrescentou ao projeto, na ordem dos commits.

| Atividade | Commit | O que mudou |
|---|---|---|
| Fase inicial (desktop) | da `Criação do projeto` até a criação dos CRUDs de partituras e estantes | Entidades, repositories e services de instrumentos, pessoas, material e fardamento, com telas Swing e conexão com o Supabase. |
| Revisão das camadas | `refactor: remove telas Swing, corrige camadas e conclui módulo de fardamento` | Telas Swing removidas. Correção de Service e Repository, e módulo de fardamento completo (peças, fardas e entregas). |
| Controller REST | `feat(instrumento): converte controller para API REST e valida endpoints` | Primeiro controller com `@RestController` e rotas HTTP. |
| Aula 19: mappings | `feat: mapeia GET, POST, PUT e DELETE em todos os controllers e remove IControllers` | Todos os recursos com `findall`, `findbyid`, `save`, `update` e `delete`. As interfaces de controller saíram. |
| Aula 20: DTOs e exceções | `feat: adota padrão DTO, ObjectMapperUtil e tratamento global de exceções` | DTOs `XPostRequestDto`, `XPutRequestDto` e `XGetResponseDto`. `ObjectMapperUtil` com ModelMapper. `BusinessException`, `NotFoundException`, `ErrorResponse` e `ApiExceptionHandler`. |
| Ajuste da Aula 20 | `fix: aceita campos opcionais nos DTOs e padroniza erros do Spring` | Campos opcionais com tipos wrapper e erros do próprio Spring no mesmo formato JSON. |
| Aula 21: transações, validações e handler | `feat: aplica transações, validações de campos e handler de exceções de validação` | Bean Validation nos DTOs de entrada com `@Valid`. O handler devolve a lista `errors` no formato `"campo: mensagem"`. Escritas com `@Transactional`. |
| Aula 22: paginação e WebClient | `feat: adiciona paginação no findAll e consumo da API com WebClient` | `findall` com `Pageable` e retorno `Page<XGetResponseDto>`. `SpringClient` consumindo a própria API com WebClient. |
| Revisão final | `docs: comenta o código restante e corrige inconsistências da revisão` | Javadoc em todas as classes e correção de comentários e documentos desatualizados. |
| Repertório, apresentações e materiais | `feat: adiciona repertório com PDFs, apresentações e materiais avulsos` | Partitura reformulada com partes instrumentais e upload/download de PDF; apresentações com músicos e repertório; materiais avulsos com entregas que controlam o estoque. Segue o diagrama de classes atualizado. |
| Usuários e perfis | `feat: adiciona login com JWT e permissões por perfil` | Usuario com perfis ADMIN, MAESTRO, MONITOR, MUSICO e ALUNO; Spring Security com JWT; regras de acesso por rota; rotas `/minhaconta`; liberação de partes para alunos. |
| Escola, opiniões e teoria | `feat: adiciona escola, opiniões dos alunos e trilha de teoria musical` | Aulas com plano e chamada, observações e diagnósticos dos alunos; opiniões (inclusive anônimas) com resposta da equipe; trilha pública de teoria com exercícios valendo nota. Tokens passam a conferir emissor e a ser revogados na troca de senha, de perfil ou na desativação. |

## Onde ver cada conteúdo no código

| Conteúdo | Arquivos |
|---|---|
| Rotas REST | `*/controller/*Controller.java` |
| DTOs | `*/dto/` |
| Conversão entidade ↔ DTO | `infrastructure/mapper/ObjectMapperUtil.java` |
| Exceções e handler | `infrastructure/exception/` |
| Validações | anotações nos `*PostRequestDto` e `*PutRequestDto`, `@Valid` nos controllers |
| Transações | `@Transactional` no `GenericServiceImpl` e nos Services |
| Paginação | `findAll(Pageable)` no `GenericService`/`GenericServiceImpl` e nos controllers |
| WebClient | `client/SpringClient.java` e a dependência `spring-boot-starter-webflux` no `pom.xml` |
