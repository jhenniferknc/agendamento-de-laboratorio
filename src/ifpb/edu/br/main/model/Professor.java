package ifpb.edu.br.main.model;

import java.util.Objects;

public class Professor {
    private final String matricula;
    private String nome;
    private String senhaHash;
    private Papel papel;
    private boolean ativo = true;

    public Professor(String matricula, String nome, String senhaHash, Papel papel) {
        this.matricula = matricula;
        this.nome = nome;
        this.senhaHash = senhaHash;
        this.papel = papel;
    }

    public String getMatricula() {
        return matricula;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getNomeCurto() {
        String[] partes = nome.trim().split("\\s+");
        return partes.length <= 2 ? nome.trim() : partes[0] + " " + partes[partes.length - 1];
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public void setSenhaHash(String senhaHash) {
        this.senhaHash = senhaHash;
    }

    public Papel getPapel() {
        return papel;
    }

    public void setPapel(Papel papel) {
        this.papel = papel;
    }

    public boolean isAdmin() {
        return papel == Papel.ADMIN;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Professor outro && matricula.equals(outro.matricula));
    }

    @Override
    public int hashCode() {
        return Objects.hash(matricula);
    }

    @Override
    public String toString() {
        return nome;
    }
}
