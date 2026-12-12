package br.com.sgcm.view;

import br.com.sgcm.model.Medico;
import br.com.sgcm.service.MedicoService;
import br.com.sgcm.util.Formatador;
import br.com.sgcm.util.Sessao;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class MedicoPanel extends PessoaPanel<Medico> {
    private static final String[] ESPECIALIDADES={"Clínica Geral","Cardiologia","Dermatologia","Ginecologia","Neurologia","Oftalmologia","Ortopedia","Pediatria","Psiquiatria"};
    private final MedicoService service=new MedicoService();
    private final JTextField txtCrm=new JTextField(14);
    private final JComboBox<String> cmbEspecialidade=new JComboBox<>(ESPECIALIDADES);
    public MedicoPanel(){super("Médicos");cmbEspecialidade.setEditable(true);cmbEspecialidade.setSelectedItem("");montar();}
    @Override protected boolean exibirCpf(){return false;}
    @Override protected boolean exibirNascimento(){return false;}
    @Override protected String[] colunas(){return new String[]{"ID","Nome","CRM","Especialidade","Telefone"};}
    @Override protected Object[] linha(Medico m){return new Object[]{m.getId(),m.getNome(),m.getCrm(),m.getEspecialidade(),Formatador.telefone(m.getTelefone())};}
    @Override protected List<Medico> listar(String t){return service.listar(t);}
    @Override protected void adicionarCamposEspecificos(JPanel f){FormUtil.add(f,"CRM:",txtCrm);FormUtil.add(f,"Especialidade:",cmbEspecialidade);}
    @Override protected void preencherFormulario(Medico m){preencherPessoa(m);txtCrm.setText(m.getCrm());cmbEspecialidade.setSelectedItem(m.getEspecialidade());}
    @Override protected void limparFormulario(){limparPessoa();txtCrm.setText("");cmbEspecialidade.setSelectedItem("");}
    @Override protected Medico lerFormulario(Medico atual){
        Medico m=new Medico();lerPessoa(m);m.setCrm(txtCrm.getText());Object e=cmbEspecialidade.getEditor().getItem();
        m.setEspecialidade(e==null?"":e.toString());if(atual!=null)m.setId(atual.getId());return m;
    }
    @Override protected void gravar(Medico m){service.salvar(m);}
    @Override protected void remover(Medico m){service.excluir(m);}
    @Override protected void antesDeCarregar(){getBtnExcluir().setVisible(Sessao.isAdmin());}
}
