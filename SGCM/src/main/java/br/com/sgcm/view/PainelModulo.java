package br.com.sgcm.view;

import java.awt.BorderLayout;
import javax.swing.JPanel;

/** Todo módulo exibido na área central do Dashboard herda desta classe. */
public abstract class PainelModulo extends JPanel {

    protected PainelModulo() {
        super(new BorderLayout());
    }

    /** Chamado sempre que o módulo é aberto pelo menu (recarrega os dados). */
    public abstract void aoExibir();
}
