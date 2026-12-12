package br.com.ifba.teoria.config;

import br.com.ifba.teoria.entity.Licao;
import br.com.ifba.teoria.entity.NivelLicao;
import br.com.ifba.teoria.entity.Questao;
import br.com.ifba.teoria.service.LicaoIService;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Cria a trilha inicial de teoria musical (8 lições com exercícios) ao subir a aplicação,
 * apenas se ainda não houver nenhuma lição cadastrada. Assim a página pública já
 * nasce com conteúdo, e o maestro pode editar ou publicar novas lições depois.
 *
 * <p>No texto, linha em branco separa parágrafos, "## " marca um subtítulo, "- " um item
 * de lista e "::exemplo Título | 2/4" um cartão com pauta (o front entende essas marcas).</p>
 *
 * @author anriu
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TrilhaInicial implements CommandLineRunner {

    /** Regras de negócio de lição. */
    private final LicaoIService licaoService;

    /**
     * Executa ao subir a aplicação.
     *
     * @param args argumentos de linha de comando (não usados).
     */
    @Override
    public void run(String... args) {
        List<Licao> licoes = new ArrayList<>();
        List<Questao> questoes = new ArrayList<>();
        montarTrilha(licoes, questoes);
        if (licaoService.criarTrilhaInicial(licoes, questoes)) {
            log.info("Trilha inicial de teoria musical criada.");
        }
    }

    /**
     * Monta as lições e as questões de cada uma, na ordem da trilha.
     *
     * @param licoes lista que recebe as lições.
     * @param questoes lista que recebe as questões (cada uma já aponta para a sua lição).
     */
    private void montarTrilha(List<Licao> licoes, List<Questao> questoes) {
        Licao licao1 = licao(1, "Pauta e claves", NivelLicao.INICIANTE, 8, """
                A pauta é o conjunto de cinco linhas e quatro espaços onde escrevemos as notas. As linhas e os espaços são contados de baixo para cima: a primeira linha é a de baixo.

                Quanto mais alta a nota fica na pauta, mais agudo é o som. Quando a nota passa dos limites da pauta, usamos pequenas linhas extras, chamadas linhas suplementares.

                ## As notas

                São sete: dó, ré, mi, fá, sol, lá e si. Depois do si a sequência recomeça num dó mais agudo.

                ## Claves

                A clave fica no começo da pauta e diz o nome de uma linha. A partir dela descobrimos todas as outras notas.

                - Clave de sol: a linha onde ela começa (a segunda) é o sol. É usada por flauta, clarinete, saxofone e trompete.
                - Clave de fá: a quarta linha é o fá. É usada por trombone, bombardino e tuba.

                Na banda, cada naipe lê na clave do seu instrumento. Por isso duas partes da mesma música podem parecer diferentes no papel.
                """);
        licoes.add(licao1);
        questoes.addAll(List.of(
                questao(licao1, 1, "Quantas linhas tem uma pauta?",
                        List.of("Quatro", "Cinco", "Seis", "Sete"), 1,
                        "A pauta tem cinco linhas e quatro espaços."),
                questao(licao1, 2, "Como contamos as linhas da pauta?",
                        List.of("De cima para baixo", "De baixo para cima", "Da esquerda para a direita", "Do meio para fora"), 1,
                        "A primeira linha é a de baixo."),
                questao(licao1, 3, "Na clave de sol, qual nota fica na segunda linha?",
                        List.of("Dó", "Fá", "Sol", "Lá"), 2,
                        "A clave de sol marca o sol na segunda linha."),
                questao(licao1, 4, "Qual destes instrumentos costuma ler na clave de fá?",
                        List.of("Flauta", "Clarinete", "Trompete", "Tuba"), 3,
                        "Tuba, trombone e bombardino leem na clave de fá.")));

        Licao licao2 = licao(2, "Figuras e pausas", NivelLicao.INICIANTE, 10, """
                As figuras mostram quanto tempo cada nota dura. Cada figura vale metade da anterior.

                - Semibreve: 4 tempos
                - Mínima: 2 tempos
                - Semínima: 1 tempo
                - Colcheia: meio tempo
                - Semicolcheia: um quarto de tempo

                Esses valores valem quando a semínima é a unidade de tempo, que é o caso mais comum nas partes da banda.

                ## Pausas

                Cada figura tem uma pausa com a mesma duração. A pausa indica silêncio: o músico conta os tempos sem tocar.

                ## Ponto de aumento

                Um ponto ao lado da figura aumenta metade do seu valor. A mínima pontuada, por exemplo, vale 2 + 1 = 3 tempos.
                """);
        licoes.add(licao2);
        questoes.addAll(List.of(
                questao(licao2, 1, "Quantos tempos vale uma mínima?",
                        List.of("1", "2", "3", "4"), 1,
                        "A mínima vale 2 tempos quando a semínima é a unidade."),
                questao(licao2, 2, "Quantas colcheias cabem em uma semínima?",
                        List.of("1", "2", "4", "8"), 1,
                        "A colcheia vale metade da semínima."),
                questao(licao2, 3, "Quanto vale uma mínima pontuada?",
                        List.of("2 tempos", "2 tempos e meio", "3 tempos", "4 tempos"), 2,
                        "O ponto soma metade do valor: 2 + 1 = 3."),
                questao(licao2, 4, "O que a pausa indica?",
                        List.of("Tocar mais forte", "Silêncio pelo tempo da figura", "Repetir o trecho", "Mudar de clave"), 1,
                        "A pausa marca silêncio com a mesma duração da figura.")));

        Licao licao3 = licao(3, "Compasso simples", NivelLicao.BASICO, 12, """
                O compasso organiza a música em partes iguais. A fórmula de compasso aparece no início da pauta: o número de cima diz quantos tempos cabem em cada compasso, e o de baixo diz qual figura vale um tempo.

                ::exemplo Exemplo: compasso 2/4, comum nos dobrados | 2/4

                As barras verticais separam um compasso do outro. No fim da música aparece a barra dupla.

                ## Os mais usados na banda

                - 2/4: dois tempos. Aparece em dobrados e marchas.
                - 3/4: três tempos. É o compasso da valsa.
                - 4/4: quatro tempos. Muito comum em hinos e músicas populares.

                ## Tempo forte

                O primeiro tempo de cada compasso é o mais forte. Em 2/4 a contagem fica "UM, dois, UM, dois". É por isso que o bumbo costuma cair no começo do compasso.
                """);
        licoes.add(licao3);
        questoes.addAll(List.of(
                questao(licao3, 1, "Em um compasso 3/4, quantas semínimas cabem em cada compasso?",
                        List.of("2 semínimas", "3 semínimas", "4 semínimas", "6 semínimas"), 1,
                        "O número de cima (3) diz quantos tempos há, e o 4 indica que a semínima vale um tempo."),
                questao(licao3, 2, "Na fórmula 2/4, o que indica o número 4?",
                        List.of("Que há quatro tempos", "Que a semínima vale um tempo", "Que a música tem quatro partes", "O andamento"), 1,
                        "O número de baixo indica a figura que vale um tempo; 4 representa a semínima."),
                questao(licao3, 3, "Qual compasso é típico da valsa?",
                        List.of("2/4", "3/4", "4/4", "6/8"), 1,
                        "A valsa é contada em três: UM, dois, três."),
                questao(licao3, 4, "Qual tempo do compasso é o mais forte?",
                        List.of("O primeiro", "O segundo", "O último", "Todos iguais"), 0,
                        "O primeiro tempo de cada compasso é o tempo forte.")));

        Licao licao4 = licao(4, "Escalas maiores", NivelLicao.BASICO, 15, """
                Escala é uma sequência de notas em ordem, subindo ou descendo. A escala maior tem sete notas diferentes e volta à primeira uma oitava acima.

                A escala de dó maior usa só as notas naturais: dó, ré, mi, fá, sol, lá, si, dó.

                ## A receita da escala maior

                Entre as notas existe sempre a mesma sequência de distâncias, em tons (T) e semitons (S):

                - T, T, S, T, T, T, S

                Em dó maior, os semitons ficam entre mi e fá e entre si e dó. Para montar a escala começando em outra nota, usamos sustenidos ou bemóis até a sequência dar certo.

                ## Armadura de clave

                Os sustenidos ou bemóis de uma escala aparecem logo depois da clave, na armadura. Sol maior, por exemplo, tem um sustenido: fá sustenido. Muitos dobrados de banda são escritos em si bemol maior ou mi bemol maior.
                """);
        licoes.add(licao4);
        questoes.addAll(List.of(
                questao(licao4, 1, "Quantas notas diferentes tem uma escala maior?",
                        List.of("5", "6", "7", "8"), 2,
                        "São sete notas; a oitava repete a primeira."),
                questao(licao4, 2, "Qual é a sequência da escala maior?",
                        List.of("T T S T T T S", "T S T T S T T", "S T T T S T T", "T T T S T T S"), 0,
                        "A escala maior segue tom, tom, semitom, tom, tom, tom, semitom."),
                questao(licao4, 3, "Em dó maior, onde ficam os semitons?",
                        List.of("Dó-ré e fá-sol", "Mi-fá e si-dó", "Ré-mi e lá-si", "Sol-lá e si-dó"), 1,
                        "Entre mi e fá e entre si e dó a distância é de meio tom."),
                questao(licao4, 4, "Qual alteração aparece na armadura de sol maior?",
                        List.of("Si bemol", "Fá sustenido", "Dó sustenido", "Mi bemol"), 1,
                        "Sol maior tem um sustenido: fá sustenido.")));

        Licao licao5 = licao(5, "Intervalos", NivelLicao.BASICO, 12, """
                Intervalo é a distância entre duas notas. Contamos as notas incluindo a primeira e a última.

                De dó até mi temos dó, ré, mi: três notas, então é uma terça. De dó até sol temos cinco notas: uma quinta.

                ## Nomes dos intervalos

                - Segunda: notas vizinhas, como dó e ré
                - Terça: dó e mi
                - Quarta: dó e fá
                - Quinta: dó e sol
                - Oitava: dó e o próximo dó

                ## Melódico e harmônico

                Quando as notas soam uma depois da outra, o intervalo é melódico. Quando soam juntas, é harmônico. Na banda os intervalos harmônicos aparecem quando naipes diferentes tocam ao mesmo tempo, como trompetes fazendo a melodia e trombones uma terça abaixo.
                """);
        licoes.add(licao5);
        questoes.addAll(List.of(
                questao(licao5, 1, "Qual é o intervalo de dó até mi?",
                        List.of("Segunda", "Terça", "Quarta", "Quinta"), 1,
                        "Contando dó, ré, mi temos três notas: uma terça."),
                questao(licao5, 2, "Qual é o intervalo de dó até sol?",
                        List.of("Terça", "Quarta", "Quinta", "Sexta"), 2,
                        "Dó, ré, mi, fá, sol: cinco notas, uma quinta."),
                questao(licao5, 3, "Duas notas tocadas ao mesmo tempo formam um intervalo...",
                        List.of("melódico", "harmônico", "rítmico", "cromático"), 1,
                        "Notas simultâneas formam um intervalo harmônico."),
                questao(licao5, 4, "De dó até o próximo dó temos uma...",
                        List.of("Sétima", "Oitava", "Nona", "Quinta"), 1,
                        "É a oitava: a mesma nota, mais aguda.")));

        Licao licao6 = licao(6, "Tons e semitons", NivelLicao.BASICO, 10, """
                O semitom é a menor distância entre duas notas na música ocidental. O tom é igual a dois semitons.

                Entre as notas naturais, quase todas as distâncias são de um tom. As exceções são mi-fá e si-dó, que ficam a apenas um semitom.

                ## Sinais de alteração

                - Sustenido (#): sobe a nota um semitom
                - Bemol (b): desce a nota um semitom
                - Bequadro: cancela a alteração e volta à nota natural

                Dó sustenido e ré bemol soam iguais, mas são escritos de formas diferentes. Isso se chama enarmonia.

                Uma alteração escrita dentro do compasso vale até a barra seguinte. Já as alterações da armadura valem para a música toda.
                """);
        licoes.add(licao6);
        questoes.addAll(List.of(
                questao(licao6, 1, "Quantos semitons há em um tom?",
                        List.of("1", "2", "3", "4"), 1,
                        "Um tom equivale a dois semitons."),
                questao(licao6, 2, "Entre quais notas naturais a distância é de um semitom?",
                        List.of("Dó-ré e sol-lá", "Mi-fá e si-dó", "Ré-mi e fá-sol", "Lá-si e dó-ré"), 1,
                        "Mi-fá e si-dó são as únicas notas naturais vizinhas a meio tom."),
                questao(licao6, 3, "O que faz o bemol?",
                        List.of("Sobe um semitom", "Desce um semitom", "Sobe um tom", "Cancela a alteração"), 1,
                        "O bemol abaixa a nota em um semitom."),
                questao(licao6, 4, "Uma alteração escrita no meio do compasso vale até...",
                        List.of("o fim da música", "a próxima barra de compasso", "a próxima nota", "o fim da linha"), 1,
                        "Ela vale até a barra de compasso seguinte.")));

        Licao licao7 = licao(7, "Dinâmica e andamento", NivelLicao.INTERMEDIARIO, 10, """
                Dinâmica é a intensidade do som, do mais fraco ao mais forte. Os sinais vêm do italiano.

                - pp (pianíssimo): muito fraco
                - p (piano): fraco
                - mf (mezzo forte): meio forte
                - f (forte): forte
                - ff (fortíssimo): muito forte

                O crescendo, desenhado como um sinal que se abre, pede para aumentar aos poucos. O decrescendo, que se fecha, pede para diminuir.

                ## Andamento

                Andamento é a velocidade da música. Pode vir escrito em palavras, como Allegro (rápido), Moderato (moderado) e Adagio (lento), ou em número de batidas por minuto, como semínima = 120.

                Em um dobrado, a banda inteira precisa sentir o mesmo andamento. Quem marca é o maestro, e a percussão ajuda a manter.
                """);
        licoes.add(licao7);
        questoes.addAll(List.of(
                questao(licao7, 1, "O que significa o sinal p?",
                        List.of("Pausa", "Piano: tocar fraco", "Pianíssimo", "Ponto"), 1,
                        "p é piano, ou seja, fraco."),
                questao(licao7, 2, "Qual sinal é mais forte?",
                        List.of("mf", "f", "ff", "p"), 2,
                        "ff (fortíssimo) é o mais forte da lista."),
                questao(licao7, 3, "O crescendo pede para...",
                        List.of("acelerar", "aumentar a intensidade aos poucos", "parar", "tocar mais grave"), 1,
                        "Crescendo é aumentar o volume gradualmente."),
                questao(licao7, 4, "Allegro indica um andamento...",
                        List.of("lento", "moderado", "rápido", "livre"), 2,
                        "Allegro quer dizer rápido.")));

        Licao licao8 = licao(8, "Leitura rítmica", NivelLicao.INTERMEDIARIO, 15, """
                Ler ritmo é transformar as figuras em tempo real. O segredo é manter a pulsação constante enquanto as figuras mudam.

                ## Como estudar

                - Escolha um andamento lento e marque o tempo com o pé.
                - Fale o ritmo com uma sílaba, como "tá", antes de tocar.
                - Conte em voz alta: "um e dois e" para dividir os tempos em colcheias.
                - Só aumente a velocidade quando o trecho sair certo três vezes seguidas.

                ::exemplo Exemplo: colcheias e semínimas em 2/4 | 2/4

                ## Erros comuns

                O erro mais comum é correr nas notas curtas e encurtar as longas. Outro é esquecer de contar as pausas. Uma pausa de semínima dura exatamente o mesmo que uma semínima.

                O metrônomo é o melhor amigo nesse estudo. Muitos aplicativos de celular gratuitos fazem esse papel.
                """);
        licoes.add(licao8);
        questoes.addAll(List.of(
                questao(licao8, 1, "Ao contar \"um e dois e\", cada sílaba representa...",
                        List.of("uma semínima", "uma colcheia", "uma mínima", "uma semibreve"), 1,
                        "Cada tempo é dividido em duas colcheias: \"um\" e \"e\"."),
                questao(licao8, 2, "Qual é a melhor forma de começar a estudar um ritmo novo?",
                        List.of("No andamento final", "Bem devagar, marcando o tempo", "Sem marcar o tempo", "Só ouvindo a gravação"), 1,
                        "Começar devagar e com pulsação firme evita aprender errado."),
                questao(licao8, 3, "Uma pausa de semínima dura...",
                        List.of("meio tempo", "um tempo", "dois tempos", "nada"), 1,
                        "A pausa tem o mesmo valor da figura correspondente."),
                questao(licao8, 4, "Qual é o erro mais comum na leitura rítmica?",
                        List.of("Tocar alto demais", "Correr nas notas curtas", "Usar metrônomo", "Contar em voz alta"), 1,
                        "É comum acelerar nas figuras curtas e encurtar as longas.")));

    }

    /**
     * Cria uma lição já publicada.
     *
     * @param ordem posição na trilha.
     * @param titulo título da lição.
     * @param nivel nível da lição.
     * @param minutos tempo estimado de leitura.
     * @param conteudo texto da lição.
     * @return a lição montada (ainda não salva).
     */
    private static Licao licao(int ordem, String titulo, NivelLicao nivel, int minutos, String conteudo) {
        Licao licao = new Licao();
        licao.setOrdem(ordem);
        licao.setTitulo(titulo);
        licao.setNivel(nivel);
        licao.setMinutosLeitura(minutos);
        licao.setConteudo(conteudo.strip());
        licao.setPublicada(true);
        return licao;
    }

    /**
     * Cria uma questão de múltipla escolha.
     *
     * @param licao lição a que pertence.
     * @param ordem posição no exercício.
     * @param enunciado pergunta.
     * @param alternativas opções, na ordem de exibição.
     * @param correta índice (a partir de 0) da alternativa certa.
     * @param explicacao texto mostrado na correção.
     * @return a questão montada (ainda não salva).
     */
    private static Questao questao(Licao licao, int ordem, String enunciado, List<String> alternativas, int correta, String explicacao) {
        Questao questao = new Questao();
        questao.setLicao(licao);
        questao.setOrdem(ordem);
        questao.setEnunciado(enunciado);
        questao.setAlternativas(new ArrayList<>(alternativas));
        questao.setRespostaCorreta(correta);
        questao.setExplicacao(explicacao);
        return questao;
    }
}
