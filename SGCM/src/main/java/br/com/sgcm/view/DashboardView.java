package br.com.sgcm.view;

import br.com.sgcm.util.Sessao;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Tela principal: cabeçalho com usuário logado, menu lateral e área central que troca de módulo. */
public class DashboardView extends JFrame {

    private final CardLayout cartas = new CardLayout();
    private final JPanel conteudo = new JPanel(cartas);
    private final Map<String, PainelModulo> modulos = new LinkedHashMap<>();

    public DashboardView() {
        setTitle("SGCM - Sistema de Gerenciamento de Clínica Médica");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(1000, 640));
        setLocationRelativeTo(null);

        modulos.put("Início", new InicioPanel());
        modulos.put("Médicos", new MedicoPanel());
        modulos.put("Pacientes", new PacientePanel());
        if (Sessao.isAdmin()) {
            modulos.put("Atendentes", new AtendentePanel()); // só o administrador gerencia atendentes
        }
        modulos.put("Consultas", new ConsultaPanel());
        modulos.put("Relatórios", new RelatorioPanel());
        modulos.forEach((nome, painel) -> conteudo.add(painel, nome));

        add(criarCabecalho(), BorderLayout.NORTH);
        add(criarMenu(), BorderLayout.WEST);
        add(conteudo, BorderLayout.CENTER);

        mostrar("Início");
    }

    private JPanel criarCabecalho() {
        JPanel cab = new JPanel(new BorderLayout());
        cab.setBackground(new Color(0x1F4E79));
        cab.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JLabel titulo = new JLabel("SGCM - Clínica Médica");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 18f));

        JLabel usuario = new JLabel(Sessao.getNomeExibicao() + "  |  "
                + Sessao.getUsuario().getPerfil() + "   ");
        usuario.setForeground(Color.WHITE);

        JButton btnSair = new JButton("Sair");
        btnSair.addActionListener(e -> sair());

        JPanel direita = new JPanel();
        direita.setOpaque(false);
        direita.add(usuario);
        direita.add(btnSair);

        cab.add(titulo, BorderLayout.WEST);
        cab.add(direita, BorderLayout.EAST);
        return cab;
    }

    private JPanel criarMenu() {
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(new Color(0xEEF2F6));
        menu.setBorder(BorderFactory.createEmptyBorder(14, 10, 14, 10));

        JLabel rotulo = new JLabel("MENU", SwingConstants.LEFT);
        rotulo.setFont(rotulo.getFont().deriveFont(Font.BOLD, 11f));
        menu.add(rotulo);
        menu.add(javax.swing.Box.createVerticalStrut(8));

        for (String nome : modulos.keySet()) {
            JButton botao = new JButton(nome);
            botao.setHorizontalAlignment(SwingConstants.LEFT);
            botao.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            botao.setPreferredSize(new Dimension(170, 40));
            botao.setFocusPainted(false);
            botao.addActionListener(e -> mostrar(nome));
            menu.add(botao);
            menu.add(javax.swing.Box.createVerticalStrut(6));
        }
        return menu;
    }

    private void mostrar(String nome) {
        modulos.get(nome).aoExibir();
        cartas.show(conteudo, nome);
    }

    private void sair() {
        if (FormUtil.confirmar(this, "Deseja sair do sistema?")) {
            Sessao.encerrar();
            dispose();
            new LoginView().setVisible(true);
        }
    }
}
