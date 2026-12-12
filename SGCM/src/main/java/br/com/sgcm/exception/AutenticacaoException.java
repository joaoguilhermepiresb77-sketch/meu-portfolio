package br.com.sgcm.exception;

/** Falha de login (credenciais inválidas ou conta temporariamente bloqueada). */
public class AutenticacaoException extends SgcmException {
    public AutenticacaoException(String mensagem) { super(mensagem); }
}
