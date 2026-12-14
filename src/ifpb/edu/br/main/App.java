package ifpb.edu.br.main;

import ifpb.edu.br.main.controller.Controlador;
import ifpb.edu.br.main.dao.ConfiguracaoDados;
import ifpb.edu.br.main.dao.ErroPersistencia;
import ifpb.edu.br.main.dao.RepositorioDados;
import ifpb.edu.br.main.view.GerenciadorDeTelas;
import ifpb.edu.br.main.view.Mensagens;
import ifpb.edu.br.main.view.Tema;

import javax.swing.SwingUtilities;
import java.time.Clock;

public final class App {
    private App() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Tema.instalar();
            RepositorioDados repositorio;
            try {
                repositorio = new RepositorioDados(ConfiguracaoDados.resolverPastaDados());
            } catch (ErroPersistencia e) {
                Mensagens.erro(null, "Não foi possível abrir os dados do sistema", e.getMessage());
                System.exit(1);
                return;
            }
            new GerenciadorDeTelas(new Controlador(repositorio, Clock.systemDefaultZone())).setVisible(true);
        });
    }
}
