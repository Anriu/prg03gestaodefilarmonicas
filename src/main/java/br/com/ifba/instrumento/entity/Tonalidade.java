package br.com.ifba.instrumento.entity;

/**
 * Tonalidades (afinações) dos instrumentos de sopro.
 *
 * @author anriu
 */
public enum Tonalidade {

    DO("Dó"),
    SI_BEMOL("Si Bemol"),
    MI_BEMOL("Mi Bemol"),
    FA("Fá");

    /** Nome legível da tonalidade (ex.: "Si Bemol"). */
    private final String descricao;

    /**
     * @param descricao nome legível da tonalidade.
     */
    Tonalidade(String descricao) {
        this.descricao = descricao;
    }

    /**
     * @return nome legível da tonalidade.
     */
    public String getDescricao() {
        return descricao;
    }

    /**
     * Converte o nome legível (ex.: "Si Bemol") na constante do enum.
     *
     * @param descricao nome legível da tonalidade.
     * @return tonalidade correspondente.
     * @throws IllegalArgumentException se não houver tonalidade com essa descrição.
     */
    public static Tonalidade fromDescricao(String descricao) {
        for (Tonalidade tonalidade : values()) {
            if (tonalidade.getDescricao().equals(descricao)) {
                return tonalidade;
            }
        }
        throw new IllegalArgumentException("Tonalidade inválida: " + descricao);
    }

    /**
     * Usado pelo Jackson para ler e escrever o JSON, por isso a API usa "Dó", "Si Bemol" etc.
     *
     * @return nome legível da tonalidade.
     */
    @Override
    public String toString() {
        return descricao;
    }
}