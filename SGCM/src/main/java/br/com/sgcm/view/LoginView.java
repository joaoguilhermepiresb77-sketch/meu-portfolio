package br.com.sgcm.view;

import br.com.sgcm.exception.AutenticacaoException;
import br.com.sgcm.exception.SgcmException;
import br.com.sgcm.service.AutenticacaoService;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/** Tela de autenticação. */
public class LoginView extends JFrame {

    private final JTextField txtLogin = new JTextField(20);
    private final JPasswordField txtSenha = new JPasswordField(20);
    private final JLabel lblMensagem = new JLabel(" ", SwingConstants.CENTER);
    private final JButton btnEntrar = new JButton("Entrar");
    private final AutenticacaoService service = new AutenticacaoService();

    public LoginView() {
        setTitle("SGCM - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel titulo = new JLabel("SGCM", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 34f));
        titulo.setForeground(new Color(0x1F4E79));
        JLabel subtitulo = new JLabel("Sistema de Gerenciamento de Clínica Médica", SwingConstants.CENTER);

        txtLogin.putClientProperty("JTextField.placeholderText", "Usuário");
        txtSenha.putClientProperty("JTextField.placeholderText", "Senha");
        txtSenha.putClientProperty("JPasswordField.showRevealButton", true);
        lblMensagem.setForeground(new Color(0xB00020));
        btnEntrar.setFont(btnEntrar.getFont().deriveFont(Font.BOLD));

        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 0, 5, 0);
        g.gridy = 0; painel.add(titulo, g);
        g.gridy = 1; painel.add(subtitulo, g);
        g.gridy = 2; g.insets = new Insets(22, 0, 5, 0); painel.add(new JLabel("Usuário"), g);
        g.gridy = 3; g.insets = new Insets(0, 0, 5, 0); painel.add(txtLogin, g);
        g.gridy = 4; g.insets = new Insets(8, 0, 5, 0); painel.add(new JLabel("Senha"), g);
        g.gridy = 5; g.insets = new Insets(0, 0, 5, 0); painel.add(txtSenha, g);
        g.gridy = 6; g.insets = new Insets(6, 0, 6, 0); painel.add(lblMensagem, g);
        g.gridy = 7; painel.add(btnEntrar, g);

        setContentPane(painel);
        getRootPane().setDefaultButton(btnEntrar); // ENTER aciona o botão
        btnEntrar.addActionListener(e -> entrar());

        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void entrar() {
        try {
            service.autenticar(txtLogin.getText(), new String(txtSenha.getPassword()));
            dispose();
            new DashboardView().setVisible(true);
        } catch (AutenticacaoException e) {
            lblMensagem.setText(e.getMessage());
            txtSenha.setText("");
            txtSenha.requestFocusInWindow();
        } catch (SgcmException e) {
            FormUtil.erro(this, e.getMessage());
        }
    }
}
