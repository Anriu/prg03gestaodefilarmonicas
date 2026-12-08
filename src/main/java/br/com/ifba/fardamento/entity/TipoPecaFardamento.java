package br.com.ifba.fardamento.entity;

/**
 * Tipos de peça que compõem um fardamento.
 *
 * @author anriu
 */
public enum TipoPecaFardamento {
    BLAZER("Blazer"),
    BLUSA("Blusa"),
    CALCA("Calça"),
    CORDAO("Cordão"),
    GRAVATA("Gravata"),
    QUEPE("Quepe"),
    SAIA("Saia");

    /** Nome legível da peça (ex.: "Calça"). */
    private final String descricao;

    /**
     * @param descricao nome legível da peça.
     */
    TipoPecaFardamento(String descricao) {
        this.descricao = descricao;
    }

    /**
     * @return nome legível da peça.
     */
    public String getDescricao() {
        return descricao;
    }
}