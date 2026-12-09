package com.dv.oficina.exception;

public class DadosInvalidosException extends IllegalArgumentException {
    public DadosInvalidosException(String mensagem) {
        super(mensagem);
    }
}
