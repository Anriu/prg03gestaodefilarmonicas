# Domínio e Dados

Banco **PostgreSQL** (Supabase). As tabelas são criadas e atualizadas pelo Hibernate (`ddl-auto=update`). Todas as entidades herdam `PersistenceEntity` (`id` gerado por sequência).

![Diagrama de classes](diagrama-de-classes.png)

## Pessoas — herança `JOINED`

```
Pessoa (abstrata)            tb_pessoa
 └─ Aluno                    tb_aluno
     ├─ MusicoBanda          tb_musico_banda
     │   └─ Monitor          tb_monitor
     └─ Maestro              tb_maestro
```

| Entidade | Campos |
|---|---|
| `Pessoa` | `nome`, `cpf`, `dataNascimento` (texto, coluna `data_nascinmento`), `tipo` |
| `Aluno` | `matricula`, `instrumento` (→ Instrumento), `monitor` (→ Monitor, EAGER) |
| `MusicoBanda` | `naipe`, `farda` (→ Farda, LAZY) |
| `Monitor` | `bolsa`, `alunos` (lado inverso de `Aluno.monitor`, LAZY) |
| `Maestro` | `contrato`, `salario` |

`tipo` guarda o tipo da pessoa como texto: `"Aluno"`, `"Musico"`, `"Monitor"`, `"Maestro"`.

## Instrumentos — herança `JOINED`

```
Instrumento (abstrata)       tb_instrumento
 ├─ InstrumentoSopro (abstr.) tb_instrumento_sopro
 │   ├─ InstrumentoMadeira   tb_instrumento_madeira
 │   └─ InstrumentoMetal     tb_instrumento_metal
 └─ InstrumentoPercussao     tb_instrumento_percussao
```

| Entidade | Campos |
|---|---|
| `Instrumento` | `nome`, `tipo` (`"Madeira"`, `"Metal"`, `"Percussão"`), `numSerie`, `marca`, `modelo`, `estadoConservacao` (`"Funcionando"`/`"Quebrado"`) |
| `InstrumentoSopro` | `tonalidade` (enum `Tonalidade`: `DO`, `SI_BEMOL`, `MI_BEMOL`, `FA`) |
| `InstrumentoMadeira` | `tipoPalheta` (`null` = não usa) |
| `InstrumentoMetal` | `qtdPistoes`, `possuiRotor` |
| `InstrumentoPercussao` | `tipoPele`, `tipoBaqueta` (`null` = não usa) |

## Material e repertório

| Entidade | Tabela | Campos |
|---|---|---|
| `Partitura` | `partituras` | `nome`, `compositor`, `arranjador`, `anoPublicacao`, `estilo`, `tipo` (enum `TipoMusica`: `MUSICA_UNICA`, `POT_POURRI`, `MEDLEY`, `FANTASIA`), `gradeMaestro` (nome do PDF), `partes` (lado inverso de `ParteInstrumental.partitura`) |
| `ParteInstrumental` | `partes_instrumentais` | `partitura` (→ Partitura), `voz`, `naipe`, `arquivo` (nome do PDF), `paginaInicial`, `paginaFinal` |
| `Estante` | `estantes` | `modelo`, `observacoes` |

## Apresentações

| Entidade | Tabela | Campos |
|---|---|---|
| `Apresentacao` | `apresentacoes` | `data`, `horario`, `local` (coluna `local_apresentacao`), `descricao`, `musicos` (N:N com MusicoBanda via `apresentacao_musicos`), `repertorio` (N:N com Partitura via `apresentacao_repertorio`, com a coluna `ordem`) |

## Materiais avulsos — herança `JOINED`

```
Material (abstrata)          tb_material
 ├─ Palheta                  tb_palheta
 ├─ OleoLubrificante         tb_oleo_lubrificante
 ├─ Baqueta                  tb_baqueta
 ├─ Pele                     tb_pele
 └─ Bocal                    tb_bocal
```

| Entidade | Campos |
|---|---|
| `Material` | `tipo` (`"Palheta"`, `"OleoLubrificante"`, `"Baqueta"`, `"Pele"`, `"Bocal"`), `marca`, `modelo`, `quantidadeEstoque` |
| `Palheta` | `tipoPalheta`, `numeracao`, `instrumentoIndicado` |
| `OleoLubrificante` | `tipoOleo`, `volumeMl` |
| `Baqueta` | `tipoBaqueta` |
| `Pele` | `tipoPele`, `diametro` |
| `Bocal` | `tamanho`, `instrumentoIndicado` |
| `EntregaMaterial` (`entregas_material`) | `musico` (→ MusicoBanda), `material` (→ Material), `quantidade`, `dataEntrega` |

Palhetas, óleos e baquetas são entregues aos músicos. Peles só entram na manutenção da percussão e bocais são compra rara, mas todos ficam no mesmo cadastro com estoque.

## Fardamento

| Entidade | Tabela | Campos |
|---|---|---|
| `PecaFardamento` | `pecas_fardamento` | `tipoPeca` (enum `TipoPecaFardamento`), `tamanho`, `quantidadeEstoque`, `statusFarda` (enum `StatusFarda`), `observacoes` |
| `Farda` | `fardas` | `nome`, `tipoFarda` (`MASCULINA`/`FEMININA`), `pecas` (N:N via `farda_pecas`) |
| `EntregaFarda` | `entregas_farda` | `musico` (→ MusicoBanda), `dataEntrega`, `dataDevolucaoPrevista`, `pecasEntregues` (N:N via `entrega_pecas`) |

## Usuários

| Entidade | Tabela | Campos |
|---|---|---|
| `Usuario` | `usuarios` | `login` (único), `senha` (BCrypt), `perfil` (enum `Perfil`: `ADMIN`, `MAESTRO`, `MONITOR`, `MUSICO`, `ALUNO`), `ativo`, `pessoa` (→ Pessoa, 1:1, opcional), `versaoToken` (sobe a cada troca de senha ou atualização e invalida os tokens antigos) |

`ParteInstrumental` ganhou `liberadaParaAlunos`: o monitor, o maestro ou a administração liberam a parte para os alunos estudarem.

## Escola

A turma de uma aula são os alunos acompanhados pelo monitor da aula (`Aluno.monitor`). Não existe entidade "turma".

| Entidade | Tabela | Campos |
|---|---|---|
| `Aula` | `aulas` | `monitor` (→ Monitor), `titulo`, `data`, `horarioInicio`, `horarioFim`, `objetivo`, `materialApoio`, `atividades` (lista de `AtividadeAula` em `aula_atividades`, com `ordem`), `observacaoGeral` |
| `AtividadeAula` | `aula_atividades` (`@Embeddable`) | `descricao`, `minutos`, `concluida` |
| `Presenca` | `presencas` | `aula` (→ Aula), `aluno` (→ Aluno), `situacao` (enum `SituacaoPresenca`: `PRESENTE`, `FALTA`, `JUSTIFICADA`), `justificativa`. Única por aula e aluno. |
| `Observacao` | `observacoes_aluno` | `aluno`, `autor` (→ Usuario), `data`, `tipo` (enum `TipoObservacao`), `texto` |
| `Diagnostico` | `diagnosticos` | `aluno`, `avaliador` (→ Usuario), `data`, notas 1 a 5 em `leitura`, `ritmo`, `afinacao`, `sonoridade`, `postura`, `disciplina`, `proximosPassos`, `prontoParaBanda` |

## Opiniões

| Entidade | Tabela | Campos |
|---|---|---|
| `Opiniao` | `opinioes` | `tipo` (enum `TipoOpiniao`), `texto`, `nota` (1 a 5), `partitura` (→ Partitura, na avaliação), `anonima`, `autor` (→ Aluno, nulo se anônima), `naipe`, `situacao` (enum `SituacaoOpiniao`: `NOVA`, `LIDA`, `RESPONDIDA`), `resposta`, `dataEnvio`, `dataResposta` |

## Teoria musical

| Entidade | Tabela | Campos |
|---|---|---|
| `Licao` | `licoes` | `ordem` (única), `titulo`, `nivel` (enum `NivelLicao`), `minutosLeitura`, `conteudo`, `publicada` |
| `Questao` | `questoes` | `licao` (→ Licao), `ordem`, `enunciado`, `alternativas` (lista em `questao_alternativas`, com `posicao`), `respostaCorreta`, `explicacao` |
| `TentativaExercicio` | `tentativas_exercicio` | `aluno` (→ Aluno), `licao` (→ Licao), `dataHora`, `acertos`, `totalQuestoes`, `nota` (0 a 10) |

## Relacionamentos

```
Aluno ──N:1──▶ Instrumento          (aluno_id não existe mais em tb_instrumento; o vínculo fica em tb_aluno.instrumento_id)
Aluno ──N:1──▶ Monitor
MusicoBanda ──1:1──▶ Farda
ParteInstrumental ──N:1──▶ Partitura
Usuario ──1:1──▶ Pessoa          (opcional; administrador não tem pessoa)
Apresentacao ──N:N──▶ MusicoBanda
Apresentacao ──N:N──▶ Partitura   (ordem de execução)
EntregaMaterial ──N:1──▶ MusicoBanda
EntregaMaterial ──N:1──▶ Material
Farda ──N:N──▶ PecaFardamento
EntregaFarda ──N:1──▶ MusicoBanda
EntregaFarda ──N:N──▶ PecaFardamento
Aula ──N:1──▶ Monitor
Presenca ──N:1──▶ Aula
Presenca ──N:1──▶ Aluno
Observacao ──N:1──▶ Aluno
Observacao ──N:1──▶ Usuario       (autor)
Diagnostico ──N:1──▶ Aluno
Diagnostico ──N:1──▶ Usuario      (avaliador)
Opiniao ──N:1──▶ Aluno            (opcional; nulo quando anônima)
Opiniao ──N:1──▶ Partitura        (avaliação de repertório)
Questao ──N:1──▶ Licao
TentativaExercicio ──N:1──▶ Aluno
TentativaExercicio ──N:1──▶ Licao
```

## Regras de negócio implementadas

| Regra | Onde |
|---|---|
| Instrumento disponível = nenhum aluno o está usando | `InstrumentoRepository.listarDisponiveis()` |
| Instrumento alocado a um aluno não pode ser excluído | `InstrumentoService.delete()` |
| Entrega de farda exige um músico | `EntregaFardaService.save()/update()` |
| Sem data de entrega informada, usa a data de hoje | `EntregaFardaService.save()/update()` |
| Devolução prevista não pode ser anterior à entrega | `EntregaFardaService.save()/update()` |
| Devolução atrasada = data prevista anterior a hoje | `EntregaFardaService.listarDevolucoesAtrasadas()` |
| Parte instrumental: página final não pode ser menor que a inicial | `ParteInstrumentalService.save()/update()` |
| `PUT` de partitura e de parte mantém os PDFs já enviados; excluir a partitura apaga as partes e os PDFs | `PartituraService`, `ParteInstrumentalService` |
| Arquivo enviado precisa ser PDF | `ArquivoService.salvarPdf()` |
| Apresentação só aceita músicos da banda (MusicoBanda ou Monitor) e guarda o repertório na ordem enviada | `ApresentacaoService.save()/update()` |
| Material: tipo não muda no update; estoque começa em 0 | `MaterialService` |
| Entrega de material desconta do estoque e recusa se não houver quantidade; update corrige o estoque; excluir devolve | `EntregaMaterialService` |
| Usuário com pessoa recebe o perfil do tipo dela; sem pessoa, só ADMIN; o último ADMIN não pode ser removido | `UsuarioService` |
| Monitor só registra entrega de material para o próprio naipe | `EntregaMaterialService.save()` |
| Músico/monitor abre só as partes do seu naipe; aluno, só as liberadas | `MinhaContaService` |
| Token deixa de valer quando o usuário troca a senha, muda de perfil, é desativado ou excluído | `TokenAtivoValidator`, `Usuario.invalidarTokens()` |
| Monitor só acessa as próprias aulas e os alunos que acompanha | `AcessoEscolaService` |
| Chamada só aceita alunos da turma do monitor da aula, sem repetir aluno | `AulaService.registrarChamada()` |
| Excluir a aula apaga a chamada dela | `AulaService.delete()` |
| Observação e diagnóstico: autor/avaliador é o usuário logado; só ele ou a administração altera e exclui | `ObservacaoService`, `DiagnosticoService` |
| Opinião anônima não grava o autor; avaliação de repertório exige música e nota | `OpiniaoService.enviar()` |
| Monitor lê só as opiniões do próprio naipe | `OpiniaoService.listar()/abrir()` |
| Posição da lição na trilha não se repete; gabarito precisa apontar para uma alternativa | `LicaoService`, `QuestaoService` |
| Rotas públicas da teoria não mostram o gabarito; a nota vai de 0 a 10 | `TeoriaController`, `TeoriaService.responder()` |
| Exclusão de registro ainda referenciado é recusada pelo banco (chave estrangeira) | Todos os módulos |

## Observações sobre o banco

- A coluna `tb_instrumento.aluno_id` (vínculo duplicado que nunca era preenchido) deixou de ser mapeada. O Hibernate não a remove sozinho; pode ser apagada com `ALTER TABLE tb_instrumento DROP COLUMN aluno_id;`.
- A tabela `partitura_instrumentos` e a coluna `partituras.tipo_musical` deixaram de ser usadas quando a partitura passou a ter partes. O Hibernate não as apaga; podem ser removidas com `DROP TABLE partitura_instrumentos;` e `ALTER TABLE partituras DROP COLUMN tipo_musical;`. Enquanto a tabela existir, um instrumento que estava ligado a uma partitura antiga não pode ser excluído (409).
- A data de nascimento continua na coluna `data_nascinmento`. Só o atributo Java foi renomeado, então nenhum dado é perdido.
