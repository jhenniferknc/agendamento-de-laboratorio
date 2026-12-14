package ifpb.edu.br.main.model;

public enum Papel {
    PROFESSOR("Professor(a)"),
    ADMIN("Coordenação / Admin");

    private final String descricao;

    Papel(String descricao) {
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
