package br.com.sgcm.dao;

import br.com.sgcm.exception.DAOException;
import br.com.sgcm.model.Medico;
import br.com.sgcm.util.ConexaoFactory;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Persistência alinhada à tabela medicos do banco sgcm_clinica. */
public class MedicoDAO implements GenericDAO<Medico> {
    private static final String CAMPOS = "id,nome,crm,especialidade,telefone,email";

    @Override public void inserir(Medico m) {
        String sql = "INSERT INTO medicos (nome,crm,especialidade,telefone,email) VALUES (?,?,?,?,?)";
        try (Connection c=ConexaoFactory.getConexao(); PreparedStatement p=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)) {
            preencher(p,m); p.executeUpdate();
            try(ResultSet r=p.getGeneratedKeys()){if(r.next())m.setId(r.getInt(1));}
        } catch(SQLException e){throw DAOException.de("cadastrar médico",e);}
    }
    @Override public void atualizar(Medico m) {
        String sql="UPDATE medicos SET nome=?,crm=?,especialidade=?,telefone=?,email=? WHERE id=?";
        try(Connection c=ConexaoFactory.getConexao();PreparedStatement p=c.prepareStatement(sql)){
            preencher(p,m);p.setInt(6,m.getId());p.executeUpdate();
        }catch(SQLException e){throw DAOException.de("atualizar médico",e);}
    }
    private void preencher(PreparedStatement p,Medico m)throws SQLException{
        p.setString(1,m.getNome());p.setString(2,m.getCrm());p.setString(3,m.getEspecialidade());
        p.setString(4,m.getTelefone());p.setString(5,m.getEmail());
    }
    @Override public void excluir(int id){
        try(Connection c=ConexaoFactory.getConexao();PreparedStatement p=c.prepareStatement("DELETE FROM medicos WHERE id=?")){
            p.setInt(1,id);p.executeUpdate();
        }catch(SQLException e){throw DAOException.de("excluir médico",e);}
    }
    @Override public Medico buscarPorId(int id){
        try(Connection c=ConexaoFactory.getConexao();PreparedStatement p=c.prepareStatement("SELECT "+CAMPOS+" FROM medicos WHERE id=?")){
            p.setInt(1,id);try(ResultSet r=p.executeQuery()){return r.next()?mapear(r):null;}
        }catch(SQLException e){throw DAOException.de("buscar médico",e);}
    }
    @Override public List<Medico> listarTodos(){return consultar("SELECT "+CAMPOS+" FROM medicos ORDER BY nome");}
    @Override public List<Medico> buscar(String termo){
        String sql="SELECT "+CAMPOS+" FROM medicos WHERE nome LIKE ? OR crm LIKE ? OR especialidade LIKE ? ORDER BY nome";
        try(Connection c=ConexaoFactory.getConexao();PreparedStatement p=c.prepareStatement(sql)){
            String f=DaoUtil.like(termo);p.setString(1,f);p.setString(2,f);p.setString(3,f);
            try(ResultSet r=p.executeQuery()){List<Medico> l=new ArrayList<>();while(r.next())l.add(mapear(r));return l;}
        }catch(SQLException e){throw DAOException.de("buscar médicos",e);}
    }
    @Override public int contar(){return contarSql("SELECT COUNT(*) FROM medicos");}
    private int contarSql(String sql){try(Connection c=ConexaoFactory.getConexao();Statement s=c.createStatement();ResultSet r=s.executeQuery(sql)){return r.next()?r.getInt(1):0;}catch(SQLException e){throw DAOException.de("contar médicos",e);}}
    private List<Medico> consultar(String sql){
        try(Connection c=ConexaoFactory.getConexao();Statement s=c.createStatement();ResultSet r=s.executeQuery(sql)){
            List<Medico> l=new ArrayList<>();while(r.next())l.add(mapear(r));return l;
        }catch(SQLException e){throw DAOException.de("listar médicos",e);}
    }
    private Medico mapear(ResultSet r)throws SQLException{
        Medico m=new Medico();m.setId(r.getInt("id"));m.setNome(r.getString("nome"));
        m.setCrm(r.getString("crm"));m.setEspecialidade(r.getString("especialidade"));
        m.setTelefone(r.getString("telefone"));m.setEmail(r.getString("email"));return m;
    }
}
