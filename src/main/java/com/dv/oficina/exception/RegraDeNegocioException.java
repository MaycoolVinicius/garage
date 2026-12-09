package com.dv.oficina.exception;

public class RegraDeNegocioException extends IllegalStateException {
    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}