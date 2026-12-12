package br.com.sgcm.exception;

/** Exceção base do sistema. As telas capturam esta classe para exibir mensagens amigáveis. */
public class SgcmException extends RuntimeException {
    public SgcmException(String mensagem) { super(mensagem); }
    public SgcmException(String mensagem, Throwable causa) { super(mensagem, causa); }
}
