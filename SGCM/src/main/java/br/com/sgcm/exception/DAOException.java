package br.com.sgcm.exception;

import java.sql.SQLException;

/** Erro de acesso ao banco de dados. */
public class DAOException extends SgcmException {

    public DAOException(String mensagem, Throwable causa) { super(mensagem, causa); }

    /** Traduz os códigos de erro mais comuns do MySQL para mensagens que o usuário entende. */
    public static DAOException de(String acao, SQLException e) {
        String msg = e.getMessage() == null ? "" : e.getMessage().toLowerCase();
        switch (e.getErrorCode()) {
            case 1062: // chave duplicada (UNIQUE)
                String campo = "valor";
                if (msg.contains("cpf")) campo = "CPF";
                else if (msg.contains("crm")) campo = "CRM";
                else if (msg.contains("login")) campo = "login";
                else if (msg.contains("matricula")) campo = "matrícula";
                return new DAOException("Já existe um registro com este " + campo + ".", e);
            case 1451: // FK impede exclusão
                return new DAOException("Este registro possui vínculos (ex.: consultas) e não pode ser excluído.", e);
            case 1452: // FK inexistente
                return new DAOException("O registro relacionado informado não existe.", e);
            default:
                return new DAOException("Erro ao " + acao + ": " + e.getMessage(), e);
        }
    }
}
