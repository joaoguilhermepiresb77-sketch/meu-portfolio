
package br.com.sgcm.dao;

import br.com.sgcm.exception.DAOException;
import br.com.sgcm.model.Atendente;
import br.com.sgcm.model.Turno;
import br.com.sgcm.util.ConexaoFactory;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** DAO para a tabela atendentes (sem matricula, turno ou nascimento no SQL atual). */
public class AtendenteDAO implements GenericDAO<Atendente> {
    private static final String CAMPOS="id,nome,cpf,telefone,email";
    @Override public void inserir(Atendente a){
        String sql="INSERT INTO atendentes (nome,cpf,telefone,email) VALUES (?,?,?,?)";
        try(Connection con=ConexaoFactory.getConexao(); PreparedStatement ps=con.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){
            preencher(ps,a); ps.executeUpdate();
            try(ResultSet rs=ps.getGeneratedKeys()){if(rs.next())a.setId(rs.getInt(1));}
        }catch(SQLException e){throw DAOException.de("cadastrar atendente",e);}
    }
    @Override public void atualizar(Atendente a){
        String sql="UPDATE atendentes SET nome=?,cpf=?,telefone=?,email=? WHERE id=?";
        try(Connection con=ConexaoFactory.getConexao();PreparedStatement ps=con.prepareStatement(sql)){
            preencher(ps,a);ps.setInt(5,a.getId());ps.executeUpdate();
        }catch(SQLException e){throw DAOException.de("atualizar atendente",e);}
    }
    private void preencher(PreparedStatement ps,Atendente a)throws SQLException{
        ps.setString(1,a.getNome());ps.setString(2,a.getCpf());ps.setString(3,a.getTelefone());ps.setString(4,a.getEmail());
    }
    @Override public void excluir(int id){
        try(Connection con=ConexaoFactory.getConexao();PreparedStatement ps=con.prepareStatement("DELETE FROM atendentes WHERE id=?")){
            ps.setInt(1,id);ps.executeUpdate();
        }catch(SQLException e){throw DAOException.de("excluir atendente",e);}
    }
    @Override public Atendente buscarPorId(int id){
        try(Connection con=ConexaoFactory.getConexao();PreparedStatement ps=con.prepareStatement("SELECT "+CAMPOS+" FROM atendentes WHERE id=?")){
            ps.setInt(1,id);try(ResultSet rs=ps.executeQuery()){return rs.next()?mapear(rs):null;}
        }catch(SQLException e){throw DAOException.de("buscar atendente",e);}
    }
    @Override public List<Atendente> listarTodos(){return consultar("SELECT "+CAMPOS+" FROM atendentes ORDER BY nome");}
    @Override public List<Atendente> buscar(String termo){
        List<Atendente> lista=new ArrayList<>();
        try(Connection con=ConexaoFactory.getConexao();PreparedStatement ps=con.prepareStatement(
                "SELECT "+CAMPOS+" FROM atendentes WHERE nome LIKE ? OR cpf LIKE ? ORDER BY nome")){
            ps.setString(1,DaoUtil.like(termo));ps.setString(2,DaoUtil.likeCpf(termo));
            try(ResultSet rs=ps.executeQuery()){while(rs.next())lista.add(mapear(rs));}
        }catch(SQLException e){throw DAOException.de("buscar atendentes",e);}return lista;
    }
    @Override public int contar(){
        try(Connection con=ConexaoFactory.getConexao();Statement st=con.createStatement();ResultSet rs=st.executeQuery("SELECT COUNT(*) FROM atendentes")){
            return rs.next()?rs.getInt(1):0;
        }catch(SQLException e){throw DAOException.de("contar atendentes",e);}
    }
    private List<Atendente> consultar(String sql){
        List<Atendente> lista=new ArrayList<>();
        try(Connection con=ConexaoFactory.getConexao();Statement st=con.createStatement();ResultSet rs=st.executeQuery(sql)){
            while(rs.next())lista.add(mapear(rs));
        }catch(SQLException e){throw DAOException.de("listar atendentes",e);}return lista;
    }
    private Atendente mapear(ResultSet rs)throws SQLException{
        Atendente a=new Atendente();a.setId(rs.getInt("id"));a.setNome(rs.getString("nome"));
        a.setCpfPersistido(rs.getString("cpf"));
        a.setTelefone(rs.getString("telefone"));a.setEmail(rs.getString("email"));
        a.setMatricula("N/A");a.setTurno(Turno.MANHA);return a;
    }
}
