package br.com.sgcm.view;

import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.text.ParseException;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.text.MaskFormatter;

/** Utilitários para montar formulários e exibir mensagens padronizadas. */
public final class FormUtil {

    private FormUtil() { }

    public static JPanel novoForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        return p;
    }

    /** Adiciona "rótulo + campo" ao formulário, organizando em duas colunas automaticamente. */
    public static void add(JPanel form, String rotulo, JComponent campo) {
        int indice = form.getComponentCount() / 2;
        int coluna = (indice % 2) * 2;
        int linha = indice / 2;

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;
        g.gridy = linha;

        g.gridx = coluna;
        form.add(new JLabel(rotulo), g);

        g.gridx = coluna + 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        form.add(campo, g);
    }

    /** Campo com máscara (CPF, telefone, data...). '#' = dígito. */
    public static JFormattedTextField mascara(String mascara) {
        try {
            MaskFormatter mf = new MaskFormatter(mascara);
            mf.setPlaceholderCharacter('_');
            JFormattedTextField campo = new JFormattedTextField(mf);
            campo.setFocusLostBehavior(JFormattedTextField.PERSIST);
            return campo;
        } catch (ParseException e) {
            throw new IllegalArgumentException("Máscara inválida: " + mascara, e);
        }
    }

    /** Define o texto de um campo com máscara; texto vazio limpa o campo. */
    public static void definir(JFormattedTextField campo, String textoFormatado) {
        if (textoFormatado == null || textoFormatado.isEmpty()) campo.setValue(null);
        else campo.setText(textoFormatado);
    }

    public static void info(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "SGCM", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void aviso(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    public static void erro(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirmar(Component pai, String mensagem) {
        return JOptionPane.showConfirmDialog(pai, mensagem, "Confirmação",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
