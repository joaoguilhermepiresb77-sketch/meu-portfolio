package br.com.sgcm;

import br.com.sgcm.exception.SgcmException;
import br.com.sgcm.service.AutenticacaoService;
import br.com.sgcm.view.LoginView;
import br.com.sgcm.util.ConexaoFactory;
import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Ponto de entrada do sistema. */
public class Main {

    public static void main(String[] args) {
        FlatLightLaf.setup(); // visual moderno
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);

        SwingUtilities.invokeLater(() -> {
            try {
                ConexaoFactory.testarConexao();
                new AutenticacaoService().garantirAdminPadrao();
            } catch (SgcmException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Erro ao iniciar", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
            new LoginView().setVisible(true);
        });
    }
}
