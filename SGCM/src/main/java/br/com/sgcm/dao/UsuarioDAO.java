package br.com.sgcm.dao;

import br.com.sgcm.exception.DAOException;
import br.com.sgcm.model.Perfil;
import br.com.sgcm.model.Usuario;
import br.com.sgcm.util.ConexaoFactory;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** DAO mapeado exatamente para a tabela usuarios do SQL enviado. */
public class UsuarioDAO implements GenericDAO<Usuario> {
    private static final String SELECT = "SELECT u.id,u.nome,u.usuario,u.senha_hash,u.perfil,u.ativo,"
            + "a.id AS id_atendente FROM usuarios u LEFT JOIN atendentes a ON a.usuario_id=u.id ";

    @Override public void inserir(Usuario u) {
        String sql = "INSERT INTO usuarios (nome,usuario,senha_hash,perfil,ativo) VALUES (?,?,?,?,?)";
        try (Connection con=ConexaoFactory.getConexao();
             PreparedStatement ps=con.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1,u.getNome()); ps.setString(2,u.getLogin()); ps.setString(3,u.getSenhaHash());
            ps.setString(4,u.getPerfil().name()); ps.setBoolean(5,u.isAtivo()); ps.executeUpdate();
            try(ResultSet rs=ps.getGeneratedKeys()){ if(rs.next()) u.setId(rs.getInt(1)); }
            vincularAtendente(con,u);
        } catch(SQLException e){ throw DAOException.de("cadastrar usuario",e); }
    }

    @Override public void atualizar(Usuario u) {
        String sql="UPDATE usuarios SET nome=?,usuario=?,senha_hash=?,perfil=?,ativo=? WHERE id=?";
        try(Connection con=ConexaoFactory.getConexao(); PreparedStatement ps=con.prepareStatement(sql)){
            ps.setString(1,u.getNome()); ps.setString(2,u.getLogin()); ps.setString(3,u.getSenhaHash());
            ps.setString(4,u.getPerfil().name()); ps.setBoolean(5,u.isAtivo()); ps.setInt(6,u.getId());
            ps.executeUpdate(); vincularAtendente(con,u);
        }catch(SQLException e){ throw DAOException.de("atualizar usuario",e); }
    }

    private void vincularAtendente(Connection con, Usuario u) throws SQLException {
        if(u.getIdAtendente()==null) return;
        try(PreparedStatement ps=con.prepareStatement("UPDATE atendentes SET usuario_id=? WHERE id=?")){
            ps.setInt(1,u.getId()); ps.setInt(2,u.getIdAtendente()); ps.executeUpdate();
        }
    }

    @Override public void excluir(int id) {
        try(Connection con=ConexaoFactory.getConexao(); PreparedStatement ps=con.prepareStatement("DELETE FROM usuarios WHERE id=?")){
            ps.setInt(1,id); ps.executeUpdate();
        }catch(SQLException e){ throw DAOException.de("excluir usuario",e); }
    }

    @Override public Usuario buscarPorId(int id){ return buscarUnico(SELECT+"WHERE u.id=?",id); }
    public Usuario buscarPorLogin(String login){
        try(Connection con=ConexaoFactory.getConexao(); PreparedStatement ps=con.prepareStatement(SELECT+"WHERE u.usuario=?")){
            ps.setString(1,login);
            try(ResultSet rs=ps.executeQuery()){ return rs.next()?mapear(rs):null; }
        }catch(SQLException e){ throw DAOException.de("buscar usuario",e); }
    }
    public Usuario buscarPorAtendente(int id){
        try(Connection con=ConexaoFactory.getConexao(); PreparedStatement ps=con.prepareStatement(SELECT+"WHERE a.id=?")){
            ps.setInt(1,id);
            try(ResultSet rs=ps.executeQuery()){ return rs.next()?mapear(rs):null; }
        }catch(SQLException e){ throw DAOException.de("buscar login do atendente",e); }
    }
    private Usuario buscarUnico(String sql,int id){
        try(Connection con=ConexaoFactory.getConexao(); PreparedStatement ps=con.prepareStatement(sql)){
            ps.setInt(1,id); try(ResultSet rs=ps.executeQuery()){ return rs.next()?mapear(rs):null; }
        }catch(SQLException e){ throw DAOException.de("buscar usuario",e); }
    }
    @Override public List<Usuario> listarTodos(){ return buscar(""); }
    @Override public List<Usuario> buscar(String termo){
        List<Usuario> lista=new ArrayList<>();
        try(Connection con=ConexaoFactory.getConexao(); PreparedStatement ps=con.prepareStatement(
                SELECT+"WHERE u.usuario LIKE ? OR u.nome LIKE ? ORDER BY u.nome")){
            String filtro="%"+(termo==null?"":termo.trim())+"%";
            ps.setString(1,filtro); ps.setString(2,filtro);
            try(ResultSet rs=ps.executeQuery()){ while(rs.next()) lista.add(mapear(rs)); }
        }catch(SQLException e){ throw DAOException.de("listar usuarios",e); }
        return lista;
    }
    @Override public int contar(){
        try(Connection con=ConexaoFactory.getConexao(); Statement st=con.createStatement();
            ResultSet rs=st.executeQuery("SELECT COUNT(*) FROM usuarios")){
            return rs.next()?rs.getInt(1):0;
        }catch(SQLException e){ throw DAOException.de("contar usuarios",e); }
    }
    private Usuario mapear(ResultSet rs)throws SQLException{
        Usuario u=new Usuario(); u.setId(rs.getInt("id")); u.setNome(rs.getString("nome"));
        u.setLogin(rs.getString("usuario")); u.setSenhaHash(rs.getString("senha_hash"));
        u.setPerfil(Perfil.valueOf(rs.getString("perfil"))); u.setAtivo(rs.getBoolean("ativo"));
        int idAt=rs.getInt("id_atendente"); u.setIdAtendente(rs.wasNull()?null:idAt);
        return u;
    }
}
