package br.com.sgcm.service;

import br.com.sgcm.dao.AtendenteDAO;
import br.com.sgcm.dao.UsuarioDAO;
import br.com.sgcm.dao.ConsultaDAO;
import br.com.sgcm.exception.RegraNegocioException;
import br.com.sgcm.exception.ValidacaoException;
import br.com.sgcm.model.Atendente;
import br.com.sgcm.model.Perfil;
import br.com.sgcm.model.Usuario;
import br.com.sgcm.util.Sessao;
import br.com.sgcm.util.Validadores;
import java.util.List;

/** Cada atendente possui também um login (Usuario) para acessar o sistema. */
public class AtendenteService {
    private final AtendenteDAO dao=new AtendenteDAO();
    private final UsuarioDAO usuarioDAO=new UsuarioDAO();
    private final ConsultaDAO consultaDAO=new ConsultaDAO();

    public void salvar(Atendente a,String login,String senha){
        exigirAdmin();
        if(a.getCpf()==null)throw new ValidacaoException("Informe um CPF válido para o atendente.");
        if(Validadores.vazio(login))throw new ValidacaoException("Informe o login do atendente.");
        Usuario existente=a.getId()==0?null:usuarioDAO.buscarPorAtendente(a.getId());
        Usuario mesmoLogin=usuarioDAO.buscarPorLogin(login.trim());
        if(mesmoLogin!=null&&(existente==null||mesmoLogin.getId()!=existente.getId()))
            throw new ValidacaoException("Já existe um usuário com este login.");
        boolean senhaInformada=senha!=null&&!senha.isEmpty();
        if(existente==null&&!senhaInformada)throw new ValidacaoException("Informe uma senha para o novo atendente.");
        Usuario u=existente!=null?existente:new Usuario();
        u.setNome(a.getNome());u.setLogin(login);
        if(senhaInformada)u.setSenhaHash(AutenticacaoService.gerarHash(senha));
        u.setPerfil(Perfil.ATENDENTE);
        if(a.getId()==0){
            dao.inserir(a);u.setIdAtendente(a.getId());
            try{usuarioDAO.inserir(u);}catch(RuntimeException e){dao.excluir(a.getId());throw e;}
        }else{
            dao.atualizar(a);u.setIdAtendente(a.getId());
            if(existente==null)usuarioDAO.inserir(u);else usuarioDAO.atualizar(u);
        }
    }

    public void excluir(Atendente a){
        exigirAdmin();
        Usuario logado=Sessao.getUsuario();
        if(logado!=null&&logado.getIdAtendente()!=null&&logado.getIdAtendente()==a.getId())
            throw new RegraNegocioException("Você não pode excluir o próprio usuário enquanto está logado.");
        if(consultaDAO.contarPorAtendente(a.getId())>0)
            throw new RegraNegocioException("Este atendente possui consultas vinculadas e não pode ser excluído.");
        Usuario usuario=usuarioDAO.buscarPorAtendente(a.getId());
        dao.excluir(a.getId());
        if(usuario!=null)usuarioDAO.excluir(usuario.getId());
    }
    public String buscarLogin(int idAtendente){
        Usuario u=usuarioDAO.buscarPorAtendente(idAtendente);return u==null?"":u.getLogin();
    }
    public List<Atendente> listar(String termo){return Validadores.vazio(termo)?dao.listarTodos():dao.buscar(termo);}
    public int contar(){return dao.contar();}
    private void exigirAdmin(){if(!Sessao.isAdmin())throw new RegraNegocioException("Apenas administradores podem gerenciar atendentes.");}
}
