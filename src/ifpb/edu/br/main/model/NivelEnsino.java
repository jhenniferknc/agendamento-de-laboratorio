package ifpb.edu.br.main.model;

public enum NivelEnsino {
    ENSINO_MEDIO("Ensino Médio"),
    GRADUACAO("Graduação"),
    OUTRO("Outro (FIC, pós, extensão...)");

    private final String descricao;

    NivelEnsino(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
