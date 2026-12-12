
package br.com.sgcm.view;

import br.com.sgcm.model.Atendente;
import br.com.sgcm.service.AtendenteService;
import br.com.sgcm.util.Formatador;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** Atendentes: o banco atual armazena dados pessoais e vínculo com usuário. */
public class AtendentePanel extends PessoaPanel<Atendente> {
    private final AtendenteService service=new AtendenteService();
    private final JTextField txtLogin=new JTextField(14);
    private final JPasswordField txtSenha=new JPasswordField(14);
    public AtendentePanel(){super("Atendentes");txtSenha.putClientProperty("JTextField.placeholderText","em branco = manter a atual");montar();}
    @Override protected boolean exibirNascimento(){return false;}
    @Override protected String[] colunas(){return new String[]{"ID","Nome","CPF","Telefone","Login"};}
    @Override protected Object[] linha(Atendente a){return new Object[]{a.getId(),a.getNome(),Formatador.cpf(a.getCpf()),Formatador.telefone(a.getTelefone()),service.buscarLogin(a.getId())};}
    @Override protected List<Atendente> listar(String t){return service.listar(t);}
    @Override protected void adicionarCamposEspecificos(JPanel f){FormUtil.add(f,"Login:",txtLogin);FormUtil.add(f,"Senha:",txtSenha);}
    @Override protected void preencherFormulario(Atendente a){preencherPessoa(a);txtLogin.setText(service.buscarLogin(a.getId()));txtSenha.setText("");}
    @Override protected void limparFormulario(){limparPessoa();txtLogin.setText("");txtSenha.setText("");}
    @Override protected Atendente lerFormulario(Atendente atual){
        Atendente a=new Atendente();lerPessoa(a,atual);a.setMatricula("N/A");a.setTurno(br.com.sgcm.model.Turno.MANHA);
        if(atual!=null)a.setId(atual.getId());return a;
    }
    @Override protected void gravar(Atendente a){service.salvar(a,txtLogin.getText(),new String(txtSenha.getPassword()));}
    @Override protected void remover(Atendente a){service.excluir(a);}
}
