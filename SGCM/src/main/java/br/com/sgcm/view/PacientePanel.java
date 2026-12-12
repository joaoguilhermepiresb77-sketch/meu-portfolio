
package br.com.sgcm.view;

import br.com.sgcm.model.Paciente;
import br.com.sgcm.service.PacienteService;
import br.com.sgcm.util.Formatador;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Cadastro de pacientes conforme as colunas reais da tabela pacientes. */
public class PacientePanel extends PessoaPanel<Paciente> {
    private final PacienteService service=new PacienteService();
    private final JTextField txtEndereco=new JTextField(22);
    public PacientePanel(){super("Pacientes");montar();}
    @Override protected String[] colunas(){return new String[]{"ID","Nome","CPF","Telefone","Nascimento"};}
    @Override protected Object[] linha(Paciente p){return new Object[]{p.getId(),p.getNome(),Formatador.cpf(p.getCpf()),Formatador.telefone(p.getTelefone()),Formatador.data(p.getDataNascimento())};}
    @Override protected List<Paciente> listar(String termo){return service.listar(termo);}
    @Override protected void adicionarCamposEspecificos(JPanel form){FormUtil.add(form,"Endereço:",txtEndereco);}
    @Override protected void preencherFormulario(Paciente p){preencherPessoa(p);txtEndereco.setText(p.getEndereco());}
    @Override protected void limparFormulario(){limparPessoa();txtEndereco.setText("");}
    @Override protected Paciente lerFormulario(Paciente atual){
        Paciente p=new Paciente();lerPessoa(p,atual);p.setConvenio("Particular");p.setEndereco(txtEndereco.getText());
        if(atual!=null)p.setId(atual.getId());return p;
    }
    @Override protected void gravar(Paciente p){service.salvar(p);}
    @Override protected void remover(Paciente p){service.excluir(p);}
}
