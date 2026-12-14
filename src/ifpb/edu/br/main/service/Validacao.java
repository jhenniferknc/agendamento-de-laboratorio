package ifpb.edu.br.main.service;

import ifpb.edu.br.main.dao.Dados;
import ifpb.edu.br.main.model.Professor;

import java.util.UUID;

final class Validacao {
    private Validacao() {
    }

    static String limpar(String texto) {
        return texto == null ? "" : texto.trim().replaceAll("\\s+", " ");
    }

    static String obrigatorio(String texto, String campo, int maximo) {
        String limpo = limpar(texto);
        if (limpo.isEmpty()) {
            throw new RegraNegocioException("Informe " + campo + ".");
        }
        if (limpo.length() > maximo) {
            throw new RegraNegocioException("O campo " + campo + " aceita no máximo " + maximo + " caracteres.");
        }
        return limpo;
    }

    static String novoId() {
        return UUID.randomUUID().toString();
    }

    static Professor usuarioAtivo(Dados d, Professor usuario) {
        if (usuario == null) {
            throw new RegraNegocioException("Faça login para continuar.");
        }
        Professor atual = d.professor(usuario.getMatricula())
                .orElseThrow(() -> new RegraNegocioException("Usuário não encontrado."));
        if (!atual.isAtivo()) {
            throw new RegraNegocioException("Seu cadastro foi desativado. Procure a coordenação.");
        }
        return atual;
    }

    static Professor administrador(Dados d, Professor usuario) {
        Professor atual = usuarioAtivo(d, usuario);
        if (!atual.isAdmin()) {
            throw new RegraNegocioException("Apenas a coordenação (administradores) pode fazer isso.");
        }
        return atual;
    }
}
