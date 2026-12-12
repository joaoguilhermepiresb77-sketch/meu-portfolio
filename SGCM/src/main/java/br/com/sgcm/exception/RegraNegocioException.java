package br.com.sgcm.exception;

/** Violação de uma regra de negócio da clínica (conflito de horário, exclusão com vínculos...). */
public class RegraNegocioException extends SgcmException {
    public RegraNegocioException(String mensagem) { super(mensagem); }
}
