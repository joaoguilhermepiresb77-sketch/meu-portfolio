package br.com.sgcm.service;

import br.com.sgcm.dao.ConsultaDAO;
import br.com.sgcm.dao.MedicoDAO;
import br.com.sgcm.exception.RegraNegocioException;
import br.com.sgcm.model.Medico;
import br.com.sgcm.util.Sessao;
import br.com.sgcm.util.Validadores;
import java.util.List;

public class MedicoService {

    private final MedicoDAO dao = new MedicoDAO();
    private final ConsultaDAO consultaDAO = new ConsultaDAO();

    public void salvar(Medico m) {
        if (m.getId() == 0) dao.inserir(m);
        else dao.atualizar(m);
    }

    public void excluir(Medico m) {
        if (!Sessao.isAdmin()) {
            throw new RegraNegocioException("Apenas administradores podem excluir médicos.");
        }
        if (consultaDAO.contarPorMedico(m.getId()) > 0) {
            throw new RegraNegocioException("Este médico possui consultas vinculadas e não pode ser excluído.");
        }
        dao.excluir(m.getId());
    }

    public List<Medico> listar(String termo) {
        return Validadores.vazio(termo) ? dao.listarTodos() : dao.buscar(termo);
    }

    public List<Medico> listarTodos() { return dao.listarTodos(); }

    public int contar() { return dao.contar(); }
}
