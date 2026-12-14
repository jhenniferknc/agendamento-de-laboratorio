package ifpb.edu.br.main.service;

import ifpb.edu.br.main.model.Disciplina;
import ifpb.edu.br.main.model.HorarioAula;
import ifpb.edu.br.main.model.Laboratorio;
import ifpb.edu.br.main.model.NivelEnsino;
import ifpb.edu.br.main.model.Professor;
import ifpb.edu.br.main.model.Reserva;
import ifpb.edu.br.main.model.Turma;

public record ReservaDetalhada(Reserva reserva, Laboratorio laboratorio, HorarioAula horario,
                               Professor professor, Disciplina disciplina, Turma turma, boolean passada) {

    public String nomeLaboratorio() {
        return laboratorio != null ? laboratorio.getNome() : "(laboratório removido)";
    }

    public String nomeProfessor() {
        return professor != null ? professor.getNome() : reserva.getProfessorMatricula();
    }

    public String nomeCurtoProfessor() {
        return professor != null ? professor.getNomeCurto() : reserva.getProfessorMatricula();
    }

    public String nomeDisciplina() {
        return disciplina != null ? disciplina.getNome() : "(disciplina removida)";
    }

    public String nomeTurma() {
        return turma != null ? turma.getNome() : "(turma removida)";
    }

    public NivelEnsino nivel() {
        return turma != null ? turma.getNivel() : NivelEnsino.OUTRO;
    }

    public String descricaoHorario() {
        return horario != null ? horario.getDescricao() : reserva.getHorarioId();
    }

    public boolean pertenceA(Professor usuario) {
        return usuario != null && usuario.getMatricula().equalsIgnoreCase(reserva.getProfessorMatricula());
    }
}
