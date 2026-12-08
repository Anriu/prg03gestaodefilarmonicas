# Domínio e Dados

Banco **PostgreSQL** (Supabase). As tabelas são criadas e atualizadas pelo Hibernate (`ddl-auto=update`). Todas as entidades herdam `PersistenceEntity` (`id` gerado por sequência).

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

## Material

| Entidade | Tabela | Campos |
|---|---|---|
| `Partitura` | `partituras` | `nome`, `arranjador`, `compositor`, `estilo`, `tipoMusical`, `instrumentos` (N:N via `partitura_instrumentos`) |
| `Estante` | `estantes` | `modelo`, `observacoes` |

## Fardamento

| Entidade | Tabela | Campos |
|---|---|---|
| `PecaFardamento` | `pecas_fardamento` | `tipoPeca` (enum `TipoPecaFardamento`), `tamanho`, `quantidadeEstoque`, `statusFarda` (enum `StatusFarda`), `observacoes` |
| `Farda` | `fardas` | `nome`, `tipoFarda` (`MASCULINA`/`FEMININA`), `pecas` (N:N via `farda_pecas`) |
| `EntregaFarda` | `entregas_farda` | `musico` (→ MusicoBanda), `dataEntrega`, `dataDevolucaoPrevista`, `pecasEntregues` (N:N via `entrega_pecas`) |

## Relacionamentos

```
Aluno ──N:1──▶ Instrumento          (aluno_id não existe mais em tb_instrumento; o vínculo fica em tb_aluno.instrumento_id)
Aluno ──N:1──▶ Monitor
MusicoBanda ──1:1──▶ Farda
Partitura ──N:N──▶ Instrumento
Farda ──N:N──▶ PecaFardamento
EntregaFarda ──N:1──▶ MusicoBanda
EntregaFarda ──N:N──▶ PecaFardamento
```

## Regras de negócio implementadas

| Regra | Onde |
|---|---|
| Instrumento disponível = nenhum aluno o está usando | `InstrumentoRepository.listarDisponiveis()` |
| Instrumento alocado a um aluno ou vinculado a partituras não pode ser excluído | `InstrumentoService.delete()` |
| Entrega de farda exige um músico | `EntregaFardaService.save()/update()` |
| Sem data de entrega informada, usa a data de hoje | `EntregaFardaService.save()/update()` |
| Devolução prevista não pode ser anterior à entrega | `EntregaFardaService.save()/update()` |
| Devolução atrasada = data prevista anterior a hoje | `EntregaFardaService.listarDevolucoesAtrasadas()` |
| Exclusão de registro ainda referenciado é recusada pelo banco (chave estrangeira) | Todos os módulos |

## Observações sobre o banco

- A coluna `tb_instrumento.aluno_id` (vínculo duplicado que nunca era preenchido) deixou de ser mapeada. O Hibernate não a remove sozinho; pode ser apagada com `ALTER TABLE tb_instrumento DROP COLUMN aluno_id;`.
- A data de nascimento continua na coluna `data_nascinmento`. Só o atributo Java foi renomeado, então nenhum dado é perdido.
