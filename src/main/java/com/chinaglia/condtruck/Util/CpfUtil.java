package com.chinaglia.condtruck.Util;

public final class CpfUtil {

  private CpfUtil() {
  }

  public static String normalizar(String cpf) {
    if (cpf == null) {
      return null;
    }
    return cpf.replaceAll("\\D", "");
  }
}
