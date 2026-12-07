package com.chinaglia.condtruck.model;

import java.io.Serializable;
import java.time.Instant;

import com.chinaglia.condtruck.Enum.Plataforma;
import com.chinaglia.condtruck.Enum.StatusEntrega;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "tb_entrega")
public class Entrega implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, updatable = false)
  private Instant dataHoraChegada;

  @Column
  private Instant dataHoraRetirada;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Plataforma plataforma = Plataforma.OUTROS;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "morador_id", nullable = false)
  private Morador destinatario;

  @Column(length = 255)
  private String descricao;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "recebido_por", nullable = false)
  private Usuario recebidaPor;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "retirado_por")
  private Morador retiradoPor;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private StatusEntrega status = StatusEntrega.AGUARDANDO_RETIRADA;

  private String caminhoFoto;

  public Entrega() {
  }

  @PrePersist
  public void antesDeSalvar() {
    if (this.status == null) {
      this.status = StatusEntrega.AGUARDANDO_RETIRADA;
    }
    if (this.dataHoraChegada == null) {
      this.dataHoraChegada = Instant.now();
    }
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Instant getDataHoraChegada() {
    return dataHoraChegada;
  }

  public void setDataHoraChegada(Instant dataHoraChegada) {
    this.dataHoraChegada = dataHoraChegada;
  }

  public Instant getDataHoraRetirada() {
    return dataHoraRetirada;
  }

  public void setDataHoraRetirada(Instant dataHoraRetirada) {
    this.dataHoraRetirada = dataHoraRetirada;
  }

  public Plataforma getPlataforma() {
    return plataforma;
  }

  public void setPlataforma(Plataforma plataforma) {
    this.plataforma = plataforma;
  }

  public Morador getDestinatario() {
    return destinatario;
  }

  public void setDestinatario(Morador destinatario) {
    this.destinatario = destinatario;
  }

  public String getDescricao() {
    return descricao;
  }

  public void setDescricao(String descricao) {
    this.descricao = descricao;
  }

  public Usuario getRecebidaPor() {
    return recebidaPor;
  }

  public void setRecebidaPor(Usuario recebidaPor) {
    this.recebidaPor = recebidaPor;
  }

  public Morador getRetiradoPor() {
    return retiradoPor;
  }

  public void setRetiradoPor(Morador retiradoPor) {
    this.retiradoPor = retiradoPor;
  }

  public StatusEntrega getStatus() {
    return status;
  }

  public void setStatus(StatusEntrega status) {
    this.status = status;
  }

  @Override
  public int hashCode() {
    final int prime = 31;
    int result = 1;
    result = prime * result + ((id == null) ? 0 : id.hashCode());
    return result;
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj)
      return true;
    if (obj == null)
      return false;
    if (getClass() != obj.getClass())
      return false;
    Entrega other = (Entrega) obj;
    if (id == null) {
      if (other.id != null)
        return false;
    } else if (!id.equals(other.id))
      return false;
    return true;
  }

  public String getCaminhoFoto() {
    return caminhoFoto;
  }

  public void setCaminhoFoto(String caminhoFoto) {
    this.caminhoFoto = caminhoFoto;
  }

}