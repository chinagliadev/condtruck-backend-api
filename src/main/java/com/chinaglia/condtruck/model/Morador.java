package com.chinaglia.condtruck.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.chinaglia.condtruck.Enum.Status;
import com.chinaglia.condtruck.Util.CpfUtil;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "tb_moradores")
public class Morador implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String nome;

  @Column(nullable = false, unique = true, length = 11)
  private String cpf;

  @Column(nullable = false)
  private String telefone;

  @Column(nullable = false)
  private String bloco;

  @Column(nullable = false)
  private String apartamento;

  @ManyToOne
  @JoinColumn(name = "usuario_id", nullable = false)
  private Usuario usuario;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Status status = Status.ATIVO;

  @JsonIgnore
  @OneToMany(mappedBy = "destinatario")
  private List<Entrega> entregas = new ArrayList<>();

  public Morador() {
  }

  public Long getId() {
    return id;
  }

  public String getNome() {
    return nome;
  }

  public void setNome(String nome) {
    this.nome = nome;
  }

  public String getCpf() {
    return cpf;
  }

  public void setCpf(String cpf) {
    this.cpf = CpfUtil.normalizar(cpf);
  }

  public String getTelefone() {
    return telefone;
  }

  public void setTelefone(String telefone) {
    this.telefone = telefone;
  }

  public String getBloco() {
    return bloco;
  }

  public void setBloco(String bloco) {
    this.bloco = bloco;
  }

  public String getApartamento() {
    return apartamento;
  }

  public void setApartamento(String apartamento) {
    this.apartamento = apartamento;
  }

  public Usuario getUsuario() {
    return usuario;
  }

  public void setUsuario(Usuario usuario) {
    this.usuario = usuario;
  }

  public Status getStatus() {
    return status;
  }

  public void setStatus(Status status) {
    this.status = status;
  }

  public List<Entrega> getEntregas() {
    return entregas;
  }

  @Override
  public int hashCode() {
    return Objects.hash(cpf, id);
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj)
      return true;
    if (obj == null)
      return false;
    if (getClass() != obj.getClass())
      return false;
    Morador other = (Morador) obj;
    return Objects.equals(cpf, other.cpf) && Objects.equals(id, other.id);
  }
}