
package br.com.sgcm.service;

import br.com.sgcm.dao.ConsultaDAO;
import br.com.sgcm.dao.PacienteDAO;
import br.com.sgcm.exception.RegraNegocioException;
import br.com.sgcm.model.Paciente;
import br.com.sgcm.util.Validadores;
import java.util.List;

public class PacienteService {

    private final PacienteDAO dao = new PacienteDAO();
    private final ConsultaDAO consultaDAO = new ConsultaDAO();

    public void salvar(Paciente p) {
        if (p.getCpf() == null) throw new br.com.sgcm.exception.ValidacaoException("Informe um CPF válido para o paciente.");
        if (p.getId() == 0) dao.inserir(p);
        else dao.atualizar(p);
    }

    public void excluir(Paciente p) {
        if (consultaDAO.contarPorPaciente(p.getId()) > 0) {
            throw new RegraNegocioException("Este paciente possui consultas vinculadas e não pode ser excluído.");
        }
        dao.excluir(p.getId());
    }

    public List<Paciente> listar(String termo) {
        return Validadores.vazio(termo) ? dao.listarTodos() : dao.buscar(termo);
    }

    public List<Paciente> listarTodos() { return dao.listarTodos(); }

    public int contar() { return dao.contar(); }
}
