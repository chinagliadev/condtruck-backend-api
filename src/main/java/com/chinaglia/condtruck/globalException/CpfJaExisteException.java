package com.chinaglia.condtruck.globalException;

public class CpfJaExisteException extends RuntimeException{
  private static final long serialVersionUID = 1L;

  public CpfJaExisteException(String message) {
    super(message);
  }
}
