package br.com.sgcm.view;

import br.com.sgcm.exception.SgcmException;
import br.com.sgcm.service.ConsultaService;
import br.com.sgcm.service.MedicoService;
import br.com.sgcm.service.PacienteService;
import br.com.sgcm.util.Sessao;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Tela inicial do Dashboard: boas-vindas e indicadores. */
public class InicioPanel extends PainelModulo {

    private final MedicoService medicoService = new MedicoService();
    private final PacienteService pacienteService = new PacienteService();
    private final ConsultaService consultaService = new ConsultaService();

    private final JLabel lblBoasVindas = new JLabel();
    private final JLabel lblMedicos = valor();
    private final JLabel lblPacientes = valor();
    private final JLabel lblHoje = valor();
    private final JLabel lblAgendadas = valor();

    public InicioPanel() {
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        lblBoasVindas.setFont(lblBoasVindas.getFont().deriveFont(Font.BOLD, 22f));

        JPanel cartoes = new JPanel(new GridLayout(1, 4, 16, 0));
        cartoes.add(cartao("Médicos", lblMedicos));
        cartoes.add(cartao("Pacientes", lblPacientes));
        cartoes.add(cartao("Consultas hoje", lblHoje));
        cartoes.add(cartao("Agendadas (futuras)", lblAgendadas));

        JPanel centro = new JPanel(new BorderLayout(0, 20));
        centro.add(lblBoasVindas, BorderLayout.NORTH);
        centro.add(cartoes, BorderLayout.CENTER);

        JPanel alinhado = new JPanel(new BorderLayout());
        alinhado.add(centro, BorderLayout.NORTH);
        add(alinhado, BorderLayout.CENTER);
    }

    @Override
    public void aoExibir() {
        lblBoasVindas.setText("Bem-vindo(a), " + Sessao.getNomeExibicao() + "!");
        try {
            lblMedicos.setText(String.valueOf(medicoService.contar()));
            lblPacientes.setText(String.valueOf(pacienteService.contar()));
            lblHoje.setText(String.valueOf(consultaService.contarHoje()));
            lblAgendadas.setText(String.valueOf(consultaService.contarAgendadasFuturas()));
        } catch (SgcmException e) {
            FormUtil.erro(this, e.getMessage());
        }
    }

    private static JLabel valor() {
        JLabel l = new JLabel("-", SwingConstants.CENTER);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 40f));
        l.setForeground(new Color(0x1F4E79));
        return l;
    }

    private static JPanel cartao(String titulo, JLabel valor) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xC8D3DE), 1, true),
                BorderFactory.createEmptyBorder(18, 12, 18, 12)));
        JLabel t = new JLabel(titulo, SwingConstants.CENTER);
        t.setFont(t.getFont().deriveFont(Font.PLAIN, 14f));
        p.add(valor, BorderLayout.CENTER);
        p.add(t, BorderLayout.SOUTH);
        return p;
    }
}
