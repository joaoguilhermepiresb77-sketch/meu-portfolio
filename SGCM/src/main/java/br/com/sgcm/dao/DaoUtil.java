package br.com.sgcm.dao;

import br.com.sgcm.model.Pessoa;
import br.com.sgcm.util.Formatador;
import java.sql.*;
final class DaoUtil {
    private DaoUtil() {}
    static void gravarPessoa(PreparedStatement p,Pessoa x)throws SQLException{
        p.setString(1,x.getNome());p.setString(2,x.getCpf());p.setString(3,x.getTelefone());p.setString(4,x.getEmail());
        if(x.getDataNascimento()==null)p.setNull(5,Types.DATE);else p.setDate(5,Date.valueOf(x.getDataNascimento()));
    }
    static void lerPessoa(ResultSet r,Pessoa p)throws SQLException{
        p.setId(r.getInt("id"));p.setNome(r.getString("nome"));p.setCpf(r.getString("cpf"));
        p.setTelefone(r.getString("telefone"));p.setEmail(r.getString("email"));
        Date d=r.getDate("data_nascimento");if(d!=null)p.setDataNascimento(d.toLocalDate());
    }
    static String like(String t){return "%"+(t==null?"":t.trim())+"%";}
    static String likeCpf(String t){String d=Formatador.somenteDigitos(t);return d.isEmpty()?like(t):"%"+d+"%";}
}
