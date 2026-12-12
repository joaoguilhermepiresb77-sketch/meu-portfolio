
package br.com.sgcm.dao;

import br.com.sgcm.exception.DAOException;
import br.com.sgcm.model.Paciente;
import br.com.sgcm.util.ConexaoFactory;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Persistência alinhada à tabela pacientes; o banco atual não possui coluna convenio. */
public class PacienteDAO implements GenericDAO<Paciente> {
    private static final String CAMPOS="id,nome,cpf,data_nascimento,telefone,email,endereco";
    @Override public void inserir(Paciente p){
        String sql="INSERT INTO pacientes (nome,cpf,data_nascimento,telefone,email,endereco) VALUES (?,?,?,?,?,?)";
        try(Connection c=ConexaoFactory.getConexao();PreparedStatement s=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){
            preencher(s,p);s.executeUpdate();try(ResultSet r=s.getGeneratedKeys()){if(r.next())p.setId(r.getInt(1));}
        }catch(SQLException e){throw DAOException.de("cadastrar paciente",e);}
    }
    @Override public void atualizar(Paciente p){
        String sql="UPDATE pacientes SET nome=?,cpf=?,data_nascimento=?,telefone=?,email=?,endereco=? WHERE id=?";
        try(Connection c=ConexaoFactory.getConexao();PreparedStatement s=c.prepareStatement(sql)){
            preencher(s,p);s.setInt(7,p.getId());s.executeUpdate();
        }catch(SQLException e){throw DAOException.de("atualizar paciente",e);}
    }
    private void preencher(PreparedStatement s,Paciente p)throws SQLException{
        s.setString(1,p.getNome());s.setString(2,p.getCpf());
        if(p.getDataNascimento()==null)s.setNull(3,Types.DATE);else s.setDate(3,Date.valueOf(p.getDataNascimento()));
        s.setString(4,p.getTelefone());s.setString(5,p.getEmail());s.setString(6,p.getEndereco());
    }
    @Override public void excluir(int id){
        try(Connection c=ConexaoFactory.getConexao();PreparedStatement s=c.prepareStatement("DELETE FROM pacientes WHERE id=?")){s.setInt(1,id);s.executeUpdate();}
        catch(SQLException e){throw DAOException.de("excluir paciente",e);}
    }
    @Override public Paciente buscarPorId(int id){
        try(Connection c=ConexaoFactory.getConexao();PreparedStatement s=c.prepareStatement("SELECT "+CAMPOS+" FROM pacientes WHERE id=?")){
            s.setInt(1,id);try(ResultSet r=s.executeQuery()){return r.next()?mapear(r):null;}
        }catch(SQLException e){throw DAOException.de("buscar paciente",e);}
    }
    @Override public List<Paciente> listarTodos(){return consultar("SELECT "+CAMPOS+" FROM pacientes ORDER BY nome");}
    @Override public List<Paciente> buscar(String termo){
        String sql="SELECT "+CAMPOS+" FROM pacientes WHERE nome LIKE ? OR cpf LIKE ? ORDER BY nome";
        try(Connection c=ConexaoFactory.getConexao();PreparedStatement s=c.prepareStatement(sql)){
            s.setString(1,DaoUtil.like(termo));s.setString(2,DaoUtil.likeCpf(termo));
            try(ResultSet r=s.executeQuery()){List<Paciente> l=new ArrayList<>();while(r.next())l.add(mapear(r));return l;}
        }catch(SQLException e){throw DAOException.de("buscar pacientes",e);}
    }
    @Override public int contar(){
        try(Connection c=ConexaoFactory.getConexao();Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT COUNT(*) FROM pacientes")){return r.next()?r.getInt(1):0;}
        catch(SQLException e){throw DAOException.de("contar pacientes",e);}
    }
    private List<Paciente> consultar(String sql){
        try(Connection c=ConexaoFactory.getConexao();Statement s=c.createStatement();ResultSet r=s.executeQuery(sql)){
            List<Paciente> l=new ArrayList<>();while(r.next())l.add(mapear(r));return l;
        }catch(SQLException e){throw DAOException.de("listar pacientes",e);}
    }
    private Paciente mapear(ResultSet r)throws SQLException{
        Paciente p=new Paciente();p.setId(r.getInt("id"));p.setNome(r.getString("nome"));p.setCpfPersistido(r.getString("cpf"));
        Date nascimento=r.getDate("data_nascimento");if(nascimento!=null)p.setDataNascimento(nascimento.toLocalDate());
        p.setTelefone(r.getString("telefone"));p.setEmail(r.getString("email"));p.setEndereco(r.getString("endereco"));
        p.setConvenio("Particular");return p;
    }
}
