package ifpb.edu.br.main.view;

import ifpb.edu.br.main.controller.Controlador;
import ifpb.edu.br.main.dao.ErroPersistencia;
import ifpb.edu.br.main.service.RegraNegocioException;

import javax.swing.JPasswordField;
import java.awt.Component;

public class DialogoAlterarSenha extends DialogoBase {
    private final Controlador controlador;
    private final JPasswordField atual = new JPasswordField(22);
    private final JPasswordField nova = new JPasswordField(22);
    private final JPasswordField confirmacao = new JPasswordField(22);
    private final RotuloErro erro = new RotuloErro(280);

    private DialogoAlterarSenha(Component pai, Controlador controlador) {
        super(pai, "Alterar senha");
        this.controlador = controlador;
        Formulario form = new Formulario()
                .adicionar(Tema.titulo("Alterar minha senha", 17), 0)
                .campo("Senha atual", atual)
                .campo("Nova senha", nova)
                .campo("Confirme a nova senha", confirmacao)
                .adicionar(erro, 10);
        Botao cancelar = Botao.secundario("Cancelar");
        Botao salvar = Botao.primario("Salvar");
        cancelar.addActionListener(e -> dispose());
        salvar.addActionListener(e -> salvar());
        botoesDireita.add(cancelar);
        botoesDireita.add(salvar);
        getRootPane().setDefaultButton(salvar);
        montar(form);
        setResizable(false);
    }

    public static void abrir(Component pai, Controlador controlador) {
        new DialogoAlterarSenha(pai, controlador).setVisible(true);
    }

    private void salvar() {
        try {
            controlador.autenticacao().alterarSenha(controlador.getUsuario(), new String(atual.getPassword()),
                    new String(nova.getPassword()), new String(confirmacao.getPassword()));
            dispose();
            Mensagens.info(getOwner(), "Senha alterada", "Sua senha foi alterada.");
        } catch (RegraNegocioException | ErroPersistencia e) {
            erro.mostrar(e.getMessage());
            pack();
        }
    }
}
