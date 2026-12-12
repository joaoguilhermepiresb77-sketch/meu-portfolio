package br.com.sgcm.view;

import br.com.sgcm.exception.SgcmException;
import br.com.sgcm.model.Consulta;
import br.com.sgcm.model.Medico;
import br.com.sgcm.model.StatusConsulta;
import br.com.sgcm.service.ConsultaService;
import br.com.sgcm.service.MedicoService;
import br.com.sgcm.util.Formatador;
import br.com.sgcm.util.RelatorioPdf;
import br.com.sgcm.util.Sessao;
import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/** Relatório de consultas com filtros (período, médico, situação) e exportação em PDF. */
public class RelatorioPanel extends PainelModulo {

    private static final String TODOS_MEDICOS = "Todos os médicos";
    private static final String TODAS_SITUACOES = "Todas as situações";

    private final ConsultaService consultaService = new ConsultaService();
    private final MedicoService medicoService = new MedicoService();

    private final JFormattedTextField txtInicio = FormUtil.mascara("##/##/####");
    private final JFormattedTextField txtFim = FormUtil.mascara("##/##/####");
    private final JComboBox<Object> cmbMedico = new JComboBox<>();
    private final JComboBox<Object> cmbStatus = new JComboBox<>();
    private final JLabel lblTotal = new JLabel("Total: 0");
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"Data/Hora", "Paciente", "Médico", "Especialidade", "Situação"}, 0) {
        @Override public boolean isCellEditable(int l, int c) { return false; }
    };

    private List<Consulta> ultimaConsulta = new ArrayList<>();

    public RelatorioPanel() {
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel titulo = new JLabel("Relatórios");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 22f));

        JButton btnVisualizar = new JButton("Visualizar");
        JButton btnPdf = new JButton("Gerar PDF");

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filtros.add(new JLabel("De:"));
        filtros.add(txtInicio);
        filtros.add(new JLabel("Até:"));
        filtros.add(txtFim);
        filtros.add(new JLabel("Médico:"));
        filtros.add(cmbMedico);
        filtros.add(new JLabel("Situação:"));
        filtros.add(cmbStatus);
        filtros.add(btnVisualizar);
        filtros.add(btnPdf);

        JPanel topo = new JPanel(new BorderLayout(0, 8));
        topo.add(titulo, BorderLayout.NORTH);
        topo.add(filtros, BorderLayout.CENTER);

        JTable tabela = new JTable(modelo);
        tabela.setRowHeight(26);

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD));
        rodape.add(lblTotal);

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(rodape, BorderLayout.SOUTH);

        btnVisualizar.addActionListener(e -> visualizar());
        btnPdf.addActionListener(e -> gerarPdf());
    }

    @Override
    public void aoExibir() {
        try {
            cmbMedico.removeAllItems();
            cmbMedico.addItem(TODOS_MEDICOS);
            for (Medico m : medicoService.listarTodos()) cmbMedico.addItem(m);

            cmbStatus.removeAllItems();
            cmbStatus.addItem(TODAS_SITUACOES);
            for (StatusConsulta s : StatusConsulta.values()) cmbStatus.addItem(s);
            cmbStatus.setSelectedItem(StatusConsulta.REALIZADA); // relatório de consultas realizadas

            LocalDate hoje = LocalDate.now();
            FormUtil.definir(txtInicio, Formatador.data(hoje.withDayOfMonth(1)));
            FormUtil.definir(txtFim, Formatador.data(hoje));
        } catch (SgcmException e) {
            FormUtil.erro(this, e.getMessage());
        }
    }

    private void visualizar() {
        try {
            ultimaConsulta = buscar();
            modelo.setRowCount(0);
            for (Consulta c : ultimaConsulta) {
                modelo.addRow(new Object[]{Formatador.dataHora(c.getDataHora()), c.getPaciente().getNome(),
                    c.getMedico().getNome(), c.getMedico().getEspecialidade(), c.getStatus()});
            }
            lblTotal.setText("Total: " + ultimaConsulta.size());
        } catch (SgcmException e) {
            FormUtil.aviso(this, e.getMessage());
        }
    }

    private void gerarPdf() {
        try {
            List<Consulta> consultas = buscar();
            if (consultas.isEmpty()) {
                FormUtil.aviso(this, "Nenhuma consulta encontrada para os filtros informados.");
                return;
            }
            JFileChooser escolha = new JFileChooser();
            escolha.setDialogTitle("Salvar relatório em PDF");
            escolha.setFileFilter(new FileNameExtensionFilter("Arquivo PDF (*.pdf)", "pdf"));
            escolha.setSelectedFile(new File("relatorio_consultas.pdf"));
            if (escolha.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

            File arquivo = escolha.getSelectedFile();
            if (!arquivo.getName().toLowerCase().endsWith(".pdf")) {
                arquivo = new File(arquivo.getAbsolutePath() + ".pdf");
            }
            Object medico = cmbMedico.getSelectedItem();
            Object status = cmbStatus.getSelectedItem();
            RelatorioPdf.gerar(consultas, arquivo,
                    txtInicio.getText() + " a " + txtFim.getText(),
                    medico instanceof Medico ? ((Medico) medico).getNome() : TODOS_MEDICOS,
                    status instanceof StatusConsulta ? status.toString() : TODAS_SITUACOES,
                    Sessao.getNomeExibicao());
            visualizar();

            if (FormUtil.confirmar(this, "PDF gerado com sucesso!\nDeseja abri-lo agora?")
                    && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(arquivo);
            }
        } catch (SgcmException e) {
            FormUtil.aviso(this, e.getMessage());
        } catch (Exception e) {
            FormUtil.erro(this, "Não foi possível abrir o arquivo: " + e.getMessage());
        }
    }

    private List<Consulta> buscar() {
        LocalDate inicio = Formatador.parseData(txtInicio.getText());
        LocalDate fim = Formatador.parseData(txtFim.getText());
        Object medico = cmbMedico.getSelectedItem();
        Object status = cmbStatus.getSelectedItem();
        return consultaService.filtrar(inicio, fim,
                medico instanceof Medico ? ((Medico) medico).getId() : null,
                status instanceof StatusConsulta ? (StatusConsulta) status : null);
    }
}
