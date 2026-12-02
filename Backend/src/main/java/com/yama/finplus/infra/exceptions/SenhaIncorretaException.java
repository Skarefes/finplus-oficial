package com.yama.finplus.infra.exceptions;

public class SenhaIncorretaException extends RuntimeException{
    public SenhaIncorretaException(String mensagem){
        super(mensagem);
    }
}
