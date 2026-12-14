package ifpb.edu.br.main.service;

import ifpb.edu.br.main.dao.Dados;
import ifpb.edu.br.main.dao.RepositorioDados;
import ifpb.edu.br.main.model.Papel;
import ifpb.edu.br.main.model.Professor;

import static ifpb.edu.br.main.service.Validacao.limpar;
import static ifpb.edu.br.main.service.Validacao.obrigatorio;

public class ServicoAutenticacao {
    public static final int TAMANHO_MINIMO_SENHA = 6;

    private final RepositorioDados repositorio;

    public ServicoAutenticacao(RepositorioDados repositorio) {
        this.repositorio = repositorio;
    }

    public Professor cadastrar(String nome, String matricula, String senha, String confirmacao) {
        String nomeLimpo = obrigatorio(nome, "o nome", 100);
        if (nomeLimpo.length() < 3 || !nomeLimpo.contains(" ")) {
            throw new RegraNegocioException("Informe o nome completo.");
        }
        String mat = validarMatricula(matricula);
        validarNovaSenha(senha, confirmacao);
        String hash = Senhas.gerarHash(senha);

        return repositorio.alterar(d -> {
            if (d.professor(mat).isPresent()) {
                throw new RegraNegocioException("Já existe um cadastro com essa matrícula.");
            }
            Papel papel = d.getProfessores().isEmpty() ? Papel.ADMIN : Papel.PROFESSOR;
            Professor professor = new Professor(mat, nomeLimpo, hash, papel);
            d.getProfessores().add(professor);
            return professor;
        });
    }

    public Professor autenticar(String matricula, String senha) {
        String mat = limpar(matricula);
        if (mat.isEmpty() || senha == null || senha.isEmpty()) {
            throw new RegraNegocioException("Informe matrícula e senha.");
        }
        Professor professor = repositorio.ler().professor(mat).orElse(null);
        if (professor == null || !Senhas.confere(senha, professor.getSenhaHash())) {
            throw new RegraNegocioException("Matrícula ou senha incorretos.");
        }
        if (!professor.isAtivo()) {
            throw new RegraNegocioException("Seu cadastro foi desativado. Procure a coordenação.");
        }
        return professor;
    }

    public void alterarSenha(Professor usuario, String senhaAtual, String novaSenha, String confirmacao) {
        validarNovaSenha(novaSenha, confirmacao);
        String hash = Senhas.gerarHash(novaSenha);
        repositorio.alterar(d -> {
            Professor atual = Validacao.usuarioAtivo(d, usuario);
            if (!Senhas.confere(senhaAtual, atual.getSenhaHash())) {
                throw new RegraNegocioException("A senha atual está incorreta.");
            }
            atual.setSenhaHash(hash);
            return null;
        });
    }

    public void redefinirSenha(Professor admin, String matriculaAlvo, String novaSenha) {
        validarNovaSenha(novaSenha, novaSenha);
        String hash = Senhas.gerarHash(novaSenha);
        repositorio.alterar(d -> {
            Validacao.administrador(d, admin);
            Professor alvo = buscar(d, matriculaAlvo);
            alvo.setSenhaHash(hash);
            return null;
        });
    }

    private static Professor buscar(Dados d, String matricula) {
        return d.professor(matricula).orElseThrow(() -> new RegraNegocioException("Usuário não encontrado."));
    }

    private static String validarMatricula(String matricula) {
        String mat = obrigatorio(matricula, "a matrícula", 20).replace(" ", "");
        if (!mat.matches("[A-Za-z0-9.-]{3,20}")) {
            throw new RegraNegocioException("A matrícula deve ter de 3 a 20 letras ou números.");
        }
        return mat;
    }

    private static void validarNovaSenha(String senha, String confirmacao) {
        if (senha == null || senha.length() < TAMANHO_MINIMO_SENHA) {
            throw new RegraNegocioException("A senha deve ter pelo menos " + TAMANHO_MINIMO_SENHA + " caracteres.");
        }
        if (!senha.equals(confirmacao)) {
            throw new RegraNegocioException("A confirmação não confere com a senha.");
        }
    }
}
