package br.com.sgcm.dao;

import java.util.List;

/** Contrato padrão do padrão DAO: toda entidade persistida oferece estas operações (CRUD). */
public interface GenericDAO<T> {
    void inserir(T objeto);
    void atualizar(T objeto);
    void excluir(int id);
    T buscarPorId(int id);
    List<T> listarTodos();
    /** Busca por texto livre (nome, CPF, etc.). */
    List<T> buscar(String termo);
    int contar();
}
