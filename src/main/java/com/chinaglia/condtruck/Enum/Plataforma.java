package com.chinaglia.condtruck.Enum;

/**
 * Representa as plataformas ou canais de venda de origem das encomendas no
 * sistema CondTruck.
 * Utiliza códigos numéricos padronizados da família 8000 para persistência
 * segura e otimizada no banco de dados.
 *
 * @author Chinaglia
 */
public enum Plataforma {

  MERCADO_LIVRE(8080, "Mercado Livre"),
  SHOPEE(8081, "Shopee"),
  AMAZON(8082, "Amazon"),
  SHEIN(8083, "Shein"),
  ALIEXPRESS(8084, "AliExpress"),
  TEMU(8085, "Temu"),
  MAGALU(8086, "Magazine Luiza"),
  CASAS_BAHIA(8087, "Casas Bahia"),
  AMERICANAS(8088, "Americanas"),
  NETSHOES(8089, "Netshoes"),
  KABUM(8090, "KaBuM!"),
  LOJAS_MODA(8091, "Lojas de Moda (Renner/C&A/Riachuelo)"),
  IFOOD(8092, "iFood"),
  RAPPI(8093, "Rappi"),
  SUPERMERCADO(8094, "Supermercado Online"),
  FARMACIA(8095, "Farmácia"),
  PETSHOP(8096, "Pet Shop"),
  CORREIOS_DIRETO(8098, "Correios / Envio Direto"),
  OUTROS(8099, "Outros");

  private final int codigo;
  private final String descricao;

  Plataforma(int codigo, String descricao) {
    this.codigo = codigo;
    this.descricao = descricao;
  }

  public int getCodigo() {
    return codigo;
  }

  public String getDescricao() {
    return descricao;
  }

  public static Plataforma fromCodigo(int codigo) {
    for (Plataforma plataforma : values()) {
      if (plataforma.codigo == codigo) {
        return plataforma;
      }
    }
    throw new IllegalArgumentException("Código de plataforma inválido: " + codigo);
  }
}
