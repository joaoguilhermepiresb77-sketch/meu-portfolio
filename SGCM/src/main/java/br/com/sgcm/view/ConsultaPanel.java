package br.com.sgcm.view;

import br.com.sgcm.exception.SgcmException;
import br.com.sgcm.model.Consulta;
import br.com.sgcm.model.Medico;
import br.com.sgcm.model.Paciente;
import br.com.sgcm.model.Pessoa;
import br.com.sgcm.model.StatusConsulta;
import br.com.sgcm.service.ConsultaService;
import br.com.sgcm.service.MedicoService;
import br.com.sgcm.service.PacienteService;
import br.com.sgcm.util.Formatador;
import java.time.LocalDateTime;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Agendamento e gerenciamento de consultas. Para remarcar: selecione, altere data/hora e salve. */
public class ConsultaPanel extends CadastroPanel<Consulta> {

    private final ConsultaService service = new ConsultaService();
    private final MedicoService medicoService = new MedicoService();
    private final PacienteService pacienteService = new PacienteService();

    private final JComboBox<Medico> cmbMedico = new JComboBox<>();
    private final JComboBox<Paciente> cmbPaciente = new JComboBox<>();
    private final JFormattedTextField txtData = FormUtil.mascara("##/##/####");
    private final JFormattedTextField txtHora = FormUtil.mascara("##:##");
    private final JTextField txtObs = new JTextField(22);
    private final JLabel lblStatus = new JLabel("Status: nova consulta");
    private final JButton btnRealizada = new JButton("Marcar realizada");
    private final JButton btnCancelar = new JButton("Cancelar consulta");

    public ConsultaPanel() {
        super("Consultas");
        btnRealizada.addActionListener(e -> mudarStatus(StatusConsulta.REALIZADA));
        btnCancelar.addActionListener(e -> mudarStatus(StatusConsulta.CANCELADA));
        montar();
    }

    @Override protected String[] colunas() {
        return new String[]{"ID", "Data/Hora", "Paciente", "Médico", "Especialidade", "Situação", "Agendada por"};
    }

    @Override protected Object[] linha(Consulta c) {
        return new Object[]{c.getId(), Formatador.dataHora(c.getDataHora()), c.getPaciente().getNome(),
            c.getMedico().getNome(), c.getMedico().getEspecialidade(), c.getStatus(),
            c.getAtendente() == null ? "-" : c.getAtendente().getNome()};
    }

    @Override protected List<Consulta> listar(String termo) { return service.listar(termo); }

    @Override protected void configurarBotoesExtras(JPanel barra) {
        barra.add(btnRealizada);
        barra.add(btnCancelar);
    }

    @Override protected JPanel criarFormulario() {
        JPanel form = FormUtil.novoForm();
        FormUtil.add(form, "Paciente:", cmbPaciente);
        FormUtil.add(form, "Médico:", cmbMedico);
        FormUtil.add(form, "Data:", txtData);
        FormUtil.add(form, "Hora:", txtHora);
        FormUtil.add(form, "Observações:", txtObs);
        FormUtil.add(form, "", lblStatus);
        return form;
    }

    /** Recarrega as listas de médicos e pacientes sempre que a tela é aberta. */
    @Override protected void antesDeCarregar() {
        cmbMedico.removeAllItems();
        for (Medico m : medicoService.listarTodos()) cmbMedico.addItem(m);
        cmbPaciente.removeAllItems();
        for (Paciente p : pacienteService.listarTodos()) cmbPaciente.addItem(p);
    }

    @Override protected void preencherFormulario(Consulta c) {
        selecionarPorId(cmbMedico, c.getMedico().getId());
        selecionarPorId(cmbPaciente, c.getPaciente().getId());
        FormUtil.definir(txtData, Formatador.data(c.getDataHora().toLocalDate()));
        FormUtil.definir(txtHora, Formatador.hora(c.getDataHora()));
        txtObs.setText(c.getObservacoes());
        lblStatus.setText("Status: " + c.getStatus());
    }

    @Override protected void limparFormulario() {
        if (cmbMedico.getItemCount() > 0) cmbMedico.setSelectedIndex(0);
        if (cmbPaciente.getItemCount() > 0) cmbPaciente.setSelectedIndex(0);
        txtData.setValue(null);
        txtHora.setValue(null);
        txtObs.setText("");
        lblStatus.setText("Status: nova consulta");
    }

    @Override protected Consulta lerFormulario(Consulta selecionado) {
        Consulta c = new Consulta();
        c.setMedico((Medico) cmbMedico.getSelectedItem());
        c.setPaciente((Paciente) cmbPaciente.getSelectedItem());
        c.setDataHora(LocalDateTime.of(Formatador.parseData(txtData.getText()),
                Formatador.parseHora(txtHora.getText())));
        c.setObservacoes(txtObs.getText());
        if (selecionado != null) {
            c.setId(selecionado.getId());
            c.setStatus(selecionado.getStatus());
            c.setAtendente(selecionado.getAtendente());
        }
        return c;
    }

    @Override protected void gravar(Consulta c) { service.salvar(c); }

    @Override protected void remover(Consulta c) { service.excluir(c.getId()); }

    private void mudarStatus(StatusConsulta novo) {
        Consulta c = getSelecionado();
        if (c == null) {
            FormUtil.aviso(this, "Selecione uma consulta na tabela.");
            return;
        }
        try {
            service.alterarStatus(c.getId(), novo);
            FormUtil.info(this, "Consulta atualizada para: " + novo);
            recarregar();
        } catch (SgcmException e) {
            FormUtil.aviso(this, e.getMessage());
        }
    }

    private <P extends Pessoa> void selecionarPorId(JComboBox<P> combo, int id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).getId() == id) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }
}
