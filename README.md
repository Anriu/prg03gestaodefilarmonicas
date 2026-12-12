# prg03gestaodefilarmonicas — Gestão de Filarmônicas

Backend em **Java + Spring Boot** para gestão de bandas filarmônicas: acervo de **instrumentos**, **pessoas** (alunos, músicos, monitores e maestros), **repertório** (partituras com as partes de cada voz em PDF), **apresentações**, **estantes**, **materiais avulsos** (palhetas, óleos, baquetas, peles e bocais, com entregas e estoque) e **fardamento** (peças, fardas e entregas).

As telas Swing foram removidas: o projeto agora é uma **API REST**, com as camadas **Controller → Service → Repository → Entity**. Os endpoints de todos os recursos estão em [docs/ARQUITETURA.md](docs/ARQUITETURA.md#endpoints-rest).

## Stack

| Item | Tecnologia |
|---|---|
| Linguagem | **Java 25 LTS** |
| Framework | Spring Boot 4.0.x (Spring Data JPA) |
| Banco | PostgreSQL (Supabase) |
| Segurança | Spring Security + JWT (login e permissões por perfil) |
| Produtividade | Lombok · ModelMapper (conversão entidade ↔ DTO) · Bean Validation (validação dos DTOs) |
| Integração | WebClient (Spring WebFlux) no `SpringClient`, cliente da própria API |
| Build | Maven (wrapper `mvnw` incluso) |

## Pré-requisitos

- JDK 25
- Acesso ao banco PostgreSQL/Supabase do projeto

## Configuração do banco

A conexão com o Supabase (URL, usuário e senha) fica em `src/main/resources/application.properties`.
Com `ddl-auto=update`, o Hibernate cria e atualiza as tabelas automaticamente ao iniciar.

## Executando

A API exige login. Na primeira execução é criado o administrador `admin@f25.com`, com a senha de `APP_ADMIN_SENHA`. Senha do banco, chave do JWT e senha do admin ficam no arquivo `.env` (fora do Git): copie o `.env.example` para `.env` e preencha. Veja como usar o token em [docs/ENDPOINTS.md](docs/ENDPOINTS.md#login).


```bash
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
./mvnw test                   # verifica se o contexto Spring sobe
# API disponível em http://localhost:8080 (ex.: GET /instrumentos/findall)
```

Ou pelo IntelliJ IDEA: botão ▶ na classe principal `br.com.ifba.Application`.

## Estrutura

```
br.com.ifba
├── Application.java          inicializa o Spring Boot
├── client/                   SpringClient: consome a própria API com WebClient
├── infrastructure/           entidade base, GenericService, ObjectMapperUtil, exceções, armazenamento de PDFs e segurança (JWT)
├── instrumento/              entity · repository · service · dto · controller
├── pessoa/                   entity · repository · service · dto · controller
├── material/                 partituras, partes instrumentais (PDF) e estantes
├── apresentacao/             apresentações (músicos escalados e repertório)
├── acessorio/                materiais avulsos e entregas de material
├── usuario/                  usuários, perfis e login
├── minhaconta/               dados do próprio usuário logado
├── escola/                   aulas, chamada, observações e diagnósticos dos alunos
├── opiniao/                  opiniões dos alunos (podem ser anônimas)
├── teoria/                   trilha de teoria musical: lições, questões e exercícios com nota
└── fardamento/               peças, fardas e entregas
```

## Diagrama de classes

![Diagrama de classes](docs/diagrama-de-classes.png)

Entidades, enums e relacionamentos do pacote `br.com.ifba`. Detalhes de cada tabela em [docs/DOMINIO_E_DADOS.md](docs/DOMINIO_E_DADOS.md).

## Módulos

| Módulo | Entidades com repository + service + controller |
|---|---|
| instrumento | `Instrumento` (madeira, metal, percussão) |
| pessoa | `Pessoa` (aluno, músico, monitor, maestro) |
| material | `Partitura`, `ParteInstrumental`, `Estante` |
| apresentacao | `Apresentacao` |
| acessorio | `Material` (palheta, óleo lubrificante, baqueta, pele, bocal), `EntregaMaterial` |
| usuario | `Usuario` (perfis ADMIN, MAESTRO, MONITOR, MUSICO, ALUNO) e login com JWT |
| fardamento | `PecaFardamento`, `Farda`, `EntregaFarda` |
| escola | `Aula` (com o plano em `AtividadeAula`), `Presenca`, `Observacao`, `Diagnostico` |
| opiniao | `Opiniao` |
| teoria | `Licao`, `Questao`, `TentativaExercicio` |

## Documentação

- [docs/ARQUITETURA.md](docs/ARQUITETURA.md) — camadas, classes genéricas e operações de cada módulo
- [docs/DOMINIO_E_DADOS.md](docs/DOMINIO_E_DADOS.md) — entidades, tabelas e regras de negócio
- [docs/diagrama-de-classes.png](docs/diagrama-de-classes.png) — diagrama de classes
- [docs/ENDPOINTS.md](docs/ENDPOINTS.md) — referência de cada rota, campos aceitos, exemplos e erros
- [docs/GUIA_DE_TESTES.md](docs/GUIA_DE_TESTES.md) — como rodar o projeto e roteiro de testes no Postman e no SpringClient
- [docs/HISTORICO_DAS_ATIVIDADES.md](docs/HISTORICO_DAS_ATIVIDADES.md) — o que cada atividade da disciplina acrescentou
- [docs/DEPLOY.md](docs/DEPLOY.md) — hospedagem do back-end no Render e variáveis de ambiente

## Autor

Projeto acadêmico — IFBA, disciplina PRG03. Autor: **anriu**.
