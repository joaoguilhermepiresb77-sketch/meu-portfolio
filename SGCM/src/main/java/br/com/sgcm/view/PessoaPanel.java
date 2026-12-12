package br.com.sgcm.view;

import br.com.sgcm.model.Pessoa;
import br.com.sgcm.util.Formatador;
import br.com.sgcm.util.Validadores;
import javax.swing.JFormattedTextField;
import javax.swing.JPanel;
import javax.swing.JTextField;

public abstract class PessoaPanel<T extends Pessoa> extends CadastroPanel<T> {
    protected final JTextField txtNome=new JTextField(22);
    protected final JFormattedTextField txtCpf=FormUtil.mascara("###.###.###-##");
    protected final JFormattedTextField txtTelefone=FormUtil.mascara("(##) #####-####");
    protected final JTextField txtEmail=new JTextField(22);
    protected final JFormattedTextField txtNascimento=FormUtil.mascara("##/##/####");
    protected PessoaPanel(String titulo){super(titulo);}
    protected boolean exibirCpf(){return true;}
    protected boolean exibirNascimento(){return true;}
    @Override protected final JPanel criarFormulario(){
        JPanel f=FormUtil.novoForm();FormUtil.add(f,"Nome:",txtNome);
        if(exibirCpf())FormUtil.add(f,"CPF:",txtCpf);
        FormUtil.add(f,"Telefone:",txtTelefone);FormUtil.add(f,"E-mail:",txtEmail);
        if(exibirNascimento())FormUtil.add(f,"Nascimento:",txtNascimento);
        adicionarCamposEspecificos(f);return f;
    }
    protected abstract void adicionarCamposEspecificos(JPanel form);
    protected void preencherPessoa(Pessoa p){
        txtNome.setText(p.getNome());if(exibirCpf())FormUtil.definir(txtCpf,Formatador.cpf(p.getCpf()));
        FormUtil.definir(txtTelefone,Formatador.telefone(p.getTelefone()));txtEmail.setText(p.getEmail());
        if(exibirNascimento())FormUtil.definir(txtNascimento,Formatador.data(p.getDataNascimento()));
    }
    protected void lerPessoa(Pessoa p){lerPessoa(p,null);}
    /** Permite manter CPF legado já gravado, mas valida qualquer CPF novo digitado. */
    protected void lerPessoa(Pessoa p,Pessoa atual){
        p.setNome(txtNome.getText());
        if(exibirCpf()){
            String digitado=txtCpf.getText();
            if(atual!=null&&atual.getCpf()!=null&&Formatador.somenteDigitos(atual.getCpf()).equals(Formatador.somenteDigitos(digitado)))
                p.setCpfPersistido(atual.getCpf());
            else p.setCpf(digitado);
        }
        p.setTelefone(txtTelefone.getText());p.setEmail(txtEmail.getText());
        if(exibirNascimento())p.setDataNascimento(Validadores.vazio(txtNascimento.getText())?null:Formatador.parseData(txtNascimento.getText()));
    }
    protected void limparPessoa(){
        txtNome.setText("");if(exibirCpf())txtCpf.setValue(null);txtTelefone.setValue(null);txtEmail.setText("");
        if(exibirNascimento())txtNascimento.setValue(null);
    }
}
