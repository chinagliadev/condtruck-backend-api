package com.chinaglia.condtruck.globalException;

public class OperacaoNaoPermitidaException extends RuntimeException{
  
  public OperacaoNaoPermitidaException(String mensagem){
    super(mensagem);
  }
}
