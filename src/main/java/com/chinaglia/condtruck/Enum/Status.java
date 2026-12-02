package com.chinaglia.condtruck.Enum;

public enum Status {
    ATIVO(0),
    INATIVO(50),
    REMOVIDO(999);

    private final int codigo;

    Status(int codigo) {
        this.codigo = codigo;
    }

    public int getCodigo() {
        return codigo;
    }

    public static Status fromCodigo(int codigo) {
        for (Status s : values()) {
            if (s.codigo == codigo) return s;
        }
        throw new IllegalArgumentException("Status inválido: " + codigo);
    }
}
