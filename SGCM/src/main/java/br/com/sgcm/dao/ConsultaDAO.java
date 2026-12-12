

package br.com.sgcm.dao;

import br.com.sgcm.exception.DAOException;
import br.com.sgcm.model.*;
import br.com.sgcm.util.ConexaoFactory;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Consultas e relacionamentos conforme as FKs de consultas em sgcm_clinica. */
public class ConsultaDAO implements GenericDAO<Consulta> {
    private static final String SELECT =
        "SELECT c.id,c.data_hora,c.status,c.observacoes,"+
        "m.id m_id,m.nome m_nome,m.crm,m.especialidade,m.telefone m_telefone,m.email m_email,"+
        "p.id p_id,p.nome p_nome,p.cpf p_cpf,p.data_nascimento p_nasc,p.telefone p_telefone,p.email p_email,p.endereco p_endereco,"+
        "a.id a_id,a.nome a_nome,a.cpf a_cpf,a.telefone a_telefone,a.email a_email "+
        "FROM consultas c JOIN medicos m ON m.id=c.medico_id "+
        "JOIN pacientes p ON p.id=c.paciente_id LEFT JOIN atendentes a ON a.id=c.atendente_id ";
    @Override public void inserir(Consulta c){
        String sql="INSERT INTO consultas (paciente_id,medico_id,atendente_id,data_hora,status,observacoes) VALUES (?,?,?,?,?,?)";
        try(Connection x=ConexaoFactory.getConexao();PreparedStatement s=x.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){
            preencher(s,c);s.executeUpdate();try(ResultSet r=s.getGeneratedKeys()){if(r.next())c.setId(r.getInt(1));}
        }catch(SQLException e){throw DAOException.de("agendar consulta",e);}
    }
    @Override public void atualizar(Consulta c){
        String sql="UPDATE consultas SET paciente_id=?,medico_id=?,atendente_id=?,data_hora=?,status=?,observacoes=? WHERE id=?";
        try(Connection x=ConexaoFactory.getConexao();PreparedStatement s=x.prepareStatement(sql)){
            preencher(s,c);s.setInt(7,c.getId());s.executeUpdate();
        }catch(SQLException e){throw DAOException.de("atualizar consulta",e);}
    }
    @Override public void excluir(int id){
        try(Connection x=ConexaoFactory.getConexao();PreparedStatement s=x.prepareStatement("DELETE FROM consultas WHERE id=?")){s.setInt(1,id);s.executeUpdate();}
        catch(SQLException e){throw DAOException.de("excluir consulta",e);}
    }
    @Override public Consulta buscarPorId(int id){
        try(Connection x=ConexaoFactory.getConexao();PreparedStatement s=x.prepareStatement(SELECT+"WHERE c.id=?")){
            s.setInt(1,id);try(ResultSet r=s.executeQuery()){return r.next()?mapear(r):null;}
        }catch(SQLException e){throw DAOException.de("buscar consulta",e);}
    }
    @Override public List<Consulta> listarTodos(){return buscar("");}
    @Override public List<Consulta> buscar(String termo){
        String sql=SELECT+"WHERE p.nome LIKE ? OR m.nome LIKE ? OR c.status LIKE ? ORDER BY c.data_hora DESC";
        try(Connection x=ConexaoFactory.getConexao();PreparedStatement s=x.prepareStatement(sql)){
            String f=DaoUtil.like(termo);s.setString(1,f);s.setString(2,f);s.setString(3,f);
            try(ResultSet r=s.executeQuery()){List<Consulta> l=new ArrayList<>();while(r.next())l.add(mapear(r));return l;}
        }catch(SQLException e){throw DAOException.de("listar consultas",e);}
    }
    public List<Consulta> listarFiltrado(LocalDate inicio,LocalDate fim,Integer idMedico,StatusConsulta status){
        StringBuilder q=new StringBuilder(SELECT+"WHERE c.data_hora>=? AND c.data_hora<? ");
        List<Object> args=new ArrayList<>();args.add(Timestamp.valueOf(inicio.atStartOfDay()));args.add(Timestamp.valueOf(fim.plusDays(1).atStartOfDay()));
        if(idMedico!=null){q.append("AND c.medico_id=? ");args.add(idMedico);}
        if(status!=null){q.append("AND c.status=? ");args.add(status.name());}
        q.append("ORDER BY c.data_hora");
        try(Connection x=ConexaoFactory.getConexao();PreparedStatement s=x.prepareStatement(q.toString())){
            for(int i=0;i<args.size();i++)s.setObject(i+1,args.get(i));
            try(ResultSet r=s.executeQuery()){List<Consulta> l=new ArrayList<>();while(r.next())l.add(mapear(r));return l;}
        }catch(SQLException e){throw DAOException.de("filtrar consultas",e);}
    }
    public boolean existeConflito(int idMedico,LocalDateTime dataHora,int idIgnorar){
        String q="SELECT COUNT(*) FROM consultas WHERE medico_id=? AND data_hora=? AND status<>'CANCELADA' AND id<>?";
        return contarSql(q,idMedico,Timestamp.valueOf(dataHora),idIgnorar)>0;
    }
    public int contarPorMedico(int id){return contarSql("SELECT COUNT(*) FROM consultas WHERE medico_id=?",id);}
    public int contarPorPaciente(int id){return contarSql("SELECT COUNT(*) FROM consultas WHERE paciente_id=?",id);}
    public int contarPorAtendente(int id){return contarSql("SELECT COUNT(*) FROM consultas WHERE atendente_id=?",id);}
    public int contarHoje(){return contarSql("SELECT COUNT(*) FROM consultas WHERE DATE(data_hora)=CURDATE() AND status<>'CANCELADA'");}
    public int contarAgendadasFuturas(){return contarSql("SELECT COUNT(*) FROM consultas WHERE status='AGENDADA' AND data_hora>=NOW()");}
    @Override public int contar(){return contarSql("SELECT COUNT(*) FROM consultas");}
    private int contarSql(String q,Object...args){
        try(Connection x=ConexaoFactory.getConexao();PreparedStatement s=x.prepareStatement(q)){
            for(int i=0;i<args.length;i++)s.setObject(i+1,args[i]);
            try(ResultSet r=s.executeQuery()){return r.next()?r.getInt(1):0;}
        }catch(SQLException e){throw DAOException.de("consultar consultas",e);}
    }
    private void preencher(PreparedStatement s,Consulta c)throws SQLException{
        s.setInt(1,c.getPaciente().getId());s.setInt(2,c.getMedico().getId());
        if(c.getAtendente()==null)s.setNull(3,Types.BIGINT);else s.setInt(3,c.getAtendente().getId());
        s.setTimestamp(4,Timestamp.valueOf(c.getDataHora()));s.setString(5,c.getStatus().name());s.setString(6,c.getObservacoes());
    }
    private Consulta mapear(ResultSet r)throws SQLException{
        Medico m=new Medico();m.setId(r.getInt("m_id"));m.setNome(r.getString("m_nome"));m.setCrm(r.getString("crm"));
        m.setEspecialidade(r.getString("especialidade"));m.setTelefone(r.getString("m_telefone"));m.setEmail(r.getString("m_email"));
        Paciente p=new Paciente();p.setId(r.getInt("p_id"));p.setNome(r.getString("p_nome"));p.setCpfPersistido(r.getString("p_cpf"));
        Date dn=r.getDate("p_nasc");if(dn!=null)p.setDataNascimento(dn.toLocalDate());
        p.setTelefone(r.getString("p_telefone"));p.setEmail(r.getString("p_email"));p.setEndereco(r.getString("p_endereco"));
        Atendente a=null;int aid=r.getInt("a_id");if(!r.wasNull()){
            a=new Atendente();a.setId(aid);a.setNome(r.getString("a_nome"));a.setCpfPersistido(r.getString("a_cpf"));
            a.setTelefone(r.getString("a_telefone"));a.setEmail(r.getString("a_email"));a.setMatricula("N/A");a.setTurno(Turno.MANHA);
        }
        Consulta c=new Consulta();c.setId(r.getInt("id"));c.setMedico(m);c.setPaciente(p);c.setAtendente(a);
        c.setDataHora(r.getTimestamp("data_hora").toLocalDateTime());c.setStatus(StatusConsulta.valueOf(r.getString("status")));
        c.setObservacoes(r.getString("observacoes"));return c;
    }
}
