package br.com.sgcm.exception;

/** Dado informado pelo usuário é inválido (CPF, e-mail, data, campo vazio...). */
public class ValidacaoException extends SgcmException {
    public ValidacaoException(String mensagem) { super(mensagem); }
}
