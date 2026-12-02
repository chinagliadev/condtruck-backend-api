package com.chinaglia.condtruck.Enum;

public enum StatusEntrega {

  /**
   * Representa os possíveis status de uma entrega no sistema CondTruck.
   * Utiliza códigos numéricos padronizados da família 9000 para
   * persistência
   *
   * @author Chinaglia
   */

  AGUARDANDO_RETIRADA(9090, "Aguardando"),
  ENTREGUE(9091, "Entregue"),
  DEVOLVIDO(9093, "Devolvido"),
  RECEBIDO(9094, "Recebido");

  private final int codigo;
  private final String descricao;

  StatusEntrega(int codigo, String descricao) {
    this.codigo = codigo;
    this.descricao = descricao;
  }

  public int getCodigo() {
    return codigo;
  }

  public String getDescricao() {
    return descricao;
  }

  public static StatusEntrega fromCodigo(int codigo) {
    for (StatusEntrega status : values()) {
      if (status.codigo == codigo) {
        return status;
      }
    }
    throw new IllegalArgumentException("Código de status inválido: " + codigo);
  }
}