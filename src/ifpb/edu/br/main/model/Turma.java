package ifpb.edu.br.main.model;

import java.util.Objects;

public class Turma {
    private final String id;
    private String nome;
    private NivelEnsino nivel;
    private boolean ativa = true;

    public Turma(String id, String nome, NivelEnsino nivel) {
        this.id = id;
        this.nome = nome;
        this.nivel = nivel;
    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public NivelEnsino getNivel() {
        return nivel;
    }

    public void setNivel(NivelEnsino nivel) {
        this.nivel = nivel;
    }

    public boolean isAtiva() {
        return ativa;
    }

    public void setAtiva(boolean ativa) {
        this.ativa = ativa;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Turma outra && id.equals(outra.id));
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nome + " — " + nivel.getDescricao();
    }
}
