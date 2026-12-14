package ifpb.edu.br.main.model;

import java.util.Objects;

public class Disciplina {
    private final String id;
    private String nome;
    private final String professorMatricula;
    private boolean ativa = true;

    public Disciplina(String id, String nome, String professorMatricula) {
        this.id = id;
        this.nome = nome;
        this.professorMatricula = professorMatricula;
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

    public String getProfessorMatricula() {
        return professorMatricula;
    }

    public boolean isAtiva() {
        return ativa;
    }

    public void setAtiva(boolean ativa) {
        this.ativa = ativa;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Disciplina outra && id.equals(outra.id));
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nome;
    }
}
