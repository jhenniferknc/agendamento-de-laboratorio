package ifpb.edu.br.main.controller;

import ifpb.edu.br.main.dao.RepositorioDados;
import ifpb.edu.br.main.model.Professor;
import ifpb.edu.br.main.service.RegraNegocioException;
import ifpb.edu.br.main.service.ServicoAgenda;
import ifpb.edu.br.main.service.ServicoAutenticacao;
import ifpb.edu.br.main.service.ServicoCadastros;

import java.nio.file.Path;
import java.time.Clock;

public class Controlador {
    private final RepositorioDados repositorio;
    private final ServicoAutenticacao autenticacao;
    private final ServicoAgenda agenda;
    private final ServicoCadastros cadastros;
    private String matriculaLogada;

    public Controlador(RepositorioDados repositorio, Clock relogio) {
        this.repositorio = repositorio;
        this.autenticacao = new ServicoAutenticacao(repositorio);
        this.agenda = new ServicoAgenda(repositorio, relogio);
        this.cadastros = new ServicoCadastros(repositorio, relogio);
    }

    public Professor entrar(String matricula, String senha) {
        Professor professor = autenticacao.autenticar(matricula, senha);
        matriculaLogada = professor.getMatricula();
        return professor;
    }

    public Professor cadastrarEEntrar(String nome, String matricula, String senha, String confirmacao) {
        Professor professor = autenticacao.cadastrar(nome, matricula, senha, confirmacao);
        matriculaLogada = professor.getMatricula();
        return professor;
    }

    public void sair() {
        matriculaLogada = null;
    }

    public Professor getUsuario() {
        if (matriculaLogada == null) {
            throw new RegraNegocioException("Faça login para continuar.");
        }
        return repositorio.ler().professor(matriculaLogada)
                .orElseThrow(() -> new RegraNegocioException("Usuário não encontrado."));
    }

    public boolean isLogado() {
        return matriculaLogada != null;
    }

    public boolean atualizarSeMudou() {
        return repositorio.atualizarSeMudou();
    }

    public Path getArquivoDados() {
        return repositorio.getArquivo();
    }

    public ServicoAutenticacao autenticacao() {
        return autenticacao;
    }

    public ServicoAgenda agenda() {
        return agenda;
    }

    public ServicoCadastros cadastros() {
        return cadastros;
    }
}
