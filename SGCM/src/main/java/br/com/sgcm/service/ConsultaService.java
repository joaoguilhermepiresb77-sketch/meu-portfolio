package br.com.sgcm.service;

import br.com.sgcm.dao.AtendenteDAO;
import br.com.sgcm.dao.ConsultaDAO;
import br.com.sgcm.exception.RegraNegocioException;
import br.com.sgcm.model.Consulta;
import br.com.sgcm.model.StatusConsulta;
import br.com.sgcm.util.Sessao;
import br.com.sgcm.util.Validadores;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Regras de negócio do agendamento de consultas. */
public class ConsultaService {

    private final ConsultaDAO dao = new ConsultaDAO();
    private final AtendenteDAO atendenteDAO = new AtendenteDAO();

    /** Agenda uma nova consulta ou remarca/edita uma existente. */
    public void salvar(Consulta c) {
        Consulta original = c.getId() == 0 ? null : dao.buscarPorId(c.getId());
        if (original != null && original.getStatus() != StatusConsulta.AGENDADA) {
            throw new RegraNegocioException("Consultas realizadas ou canceladas não podem ser alteradas.");
        }

        // Regra 1: não agendar no passado (vale para novas e para remarcações)
        boolean mudouHorario = original == null || !original.getDataHora().equals(c.getDataHora());
        if (mudouHorario && c.getDataHora().isBefore(LocalDateTime.now())) {
            throw new RegraNegocioException("Não é possível agendar uma consulta em data/hora passada.");
        }

        // Regra 2: o médico não pode ter duas consultas no mesmo horário
        if (dao.existeConflito(c.getMedico().getId(), c.getDataHora(), c.getId())) {
            throw new RegraNegocioException("O médico selecionado já possui uma consulta neste horário.");
        }

        if (c.getId() == 0) {
            // Registra quem agendou (se o usuário logado for um atendente)
            Integer idAtendente = Sessao.getUsuario() == null ? null : Sessao.getUsuario().getIdAtendente();
            if (idAtendente != null) c.setAtendente(atendenteDAO.buscarPorId(idAtendente));
            c.setStatus(StatusConsulta.AGENDADA);
            dao.inserir(c);
        } else {
            dao.atualizar(c);
        }
    }

    public void alterarStatus(int idConsulta, StatusConsulta novoStatus) {
        Consulta c = dao.buscarPorId(idConsulta);
        if (c == null) throw new RegraNegocioException("Consulta não encontrada.");
        if (c.getStatus() != StatusConsulta.AGENDADA) {
            throw new RegraNegocioException("Apenas consultas agendadas podem ser realizadas ou canceladas.");
        }
        c.setStatus(novoStatus);
        dao.atualizar(c);
    }

    public void excluir(int idConsulta) {
        dao.excluir(idConsulta);
    }

    public List<Consulta> listar(String termo) {
        return Validadores.vazio(termo) ? dao.listarTodos() : dao.buscar(termo);
    }

    public List<Consulta> filtrar(LocalDate inicio, LocalDate fim, Integer idMedico, StatusConsulta status) {
        if (inicio.isAfter(fim)) {
            throw new RegraNegocioException("A data inicial não pode ser depois da data final.");
        }
        return dao.listarFiltrado(inicio, fim, idMedico, status);
    }

    public int contarHoje() { return dao.contarHoje(); }

    public int contarAgendadasFuturas() { return dao.contarAgendadasFuturas(); }
}
