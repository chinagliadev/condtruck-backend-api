package com.chinaglia.condtruck;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.chinaglia.condtruck.DTO.request.MoradorRequestDTO;
import com.chinaglia.condtruck.DTO.response.BlocoResponse;
import com.chinaglia.condtruck.DTO.response.EntregaResponse;
import com.chinaglia.condtruck.DTO.response.MoradorResponse;
import com.chinaglia.condtruck.Enum.Status;
import com.chinaglia.condtruck.globalException.CpfJaExisteException;
import com.chinaglia.condtruck.globalException.ObjetoNulloException;
import com.chinaglia.condtruck.globalException.RecursoNaoEncontradoException;
import com.chinaglia.condtruck.mapper.EntregaMapper;
import com.chinaglia.condtruck.mapper.MoradorMapper;
import com.chinaglia.condtruck.model.Entrega;
import com.chinaglia.condtruck.model.Morador;
import com.chinaglia.condtruck.model.Usuario;
import com.chinaglia.condtruck.repository.MoradorRepository;
import com.chinaglia.condtruck.service.MoradorService;
import com.chinaglia.condtruck.service.UsuarioLogadoService;

import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
class MoradorServiceTest {

  private static final String CPF = "12345678909";

  @Mock private MoradorRepository repository;
  @Mock private MoradorMapper mapper;
  @Mock private EntregaMapper mapperEntrega;
  @Mock private UsuarioLogadoService usuarioLogadoService;
  @Mock private MoradorRequestDTO request;
  @Mock private MoradorResponse response;
  @Mock private EntregaResponse entregaResponse;
  @Mock private Usuario usuario;

  @InjectMocks
  private MoradorService service;

  private final Pageable pageable = PageRequest.of(0, 10);

  @Test
  @DisplayName("Criar: deve salvar o morador com o usuário logado")
  void criarSucesso() {
    Morador morador = moradorComCpf();
    when(mapper.toEntity(request)).thenReturn(morador);
    when(repository.existsByCpf(CPF)).thenReturn(false);
    when(usuarioLogadoService.get()).thenReturn(usuario);

    service.criarMorador(request);

    assertSame(usuario, morador.getUsuario());
    verify(repository).save(morador);
  }

  @Test
  @DisplayName("Criar: não deve salvar CPF duplicado")
  void criarCpfDuplicado() {
    when(mapper.toEntity(request)).thenReturn(moradorComCpf());
    when(repository.existsByCpf(CPF)).thenReturn(true);

    assertThrows(CpfJaExisteException.class, () -> service.criarMorador(request));

    verify(repository, never()).save(any());
  }

  @Test
  @DisplayName("Listar: deve limpar os espaços dos filtros")
  void listarComFiltros() {
    Morador morador = new Morador();
    when(repository.buscar(Status.REMOVIDO, "ana", "A", "101", pageable))
        .thenReturn(new PageImpl<>(List.of(morador)));
    when(mapper.toDTO(morador)).thenReturn(response);

    var pagina = service.findAllMorador(pageable, " ana ", " A ", " 101 ");

    assertEquals(List.of(response), pagina.getContent());
  }

  @Test
  @DisplayName("Listar: sem filtros deve buscar com textos vazios")
  void listarSemFiltros() {
    when(repository.buscar(Status.REMOVIDO, "", "", "", pageable))
        .thenReturn(new PageImpl<>(List.of()));

    assertTrue(service.findAllMorador(pageable, null).isEmpty());
  }

  @Test
  @DisplayName("Buscar: deve retornar o DTO")
  void buscarSucesso() {
    Morador morador = new Morador();
    when(repository.findByIdAndStatusNot(1L, Status.REMOVIDO)).thenReturn(Optional.of(morador));
    when(mapper.toDTO(morador)).thenReturn(response);

    assertSame(response, service.buscaMoradorPorId(1L));
  }

  @Test
  @DisplayName("Buscar: deve recusar id nulo")
  void buscarIdNulo() {
    assertThrows(ObjetoNulloException.class, () -> service.buscaMoradorPorId(null));

    verifyNoInteractions(repository);
  }

  @Test
  @DisplayName("Buscar: deve falhar quando não encontra")
  void buscarNaoEncontrado() {
    when(repository.findByIdAndStatusNot(1L, Status.REMOVIDO)).thenReturn(Optional.empty());

    assertThrows(RecursoNaoEncontradoException.class, () -> service.buscaMoradorPorId(1L));
  }

  @Test
  @DisplayName("Atualizar: deve aplicar os dados e salvar")
  void atualizarSucesso() {
    Morador morador = new Morador();
    when(repository.findByIdAndStatusNot(1L, Status.REMOVIDO)).thenReturn(Optional.of(morador));
    when(request.cpf()).thenReturn(CPF);
    when(repository.existsByCpfAndIdNot(CPF, 1L)).thenReturn(false);

    service.atualizar(1L, request);

    verify(mapper).updateEntity(request, morador);
    verify(repository).save(morador);
  }

  @Test
  @DisplayName("Atualizar: não deve aceitar CPF de outro morador")
  void atualizarCpfDuplicado() {
    when(repository.findByIdAndStatusNot(1L, Status.REMOVIDO)).thenReturn(Optional.of(new Morador()));
    when(request.cpf()).thenReturn(CPF);
    when(repository.existsByCpfAndIdNot(CPF, 1L)).thenReturn(true);

    assertThrows(CpfJaExisteException.class, () -> service.atualizar(1L, request));

    verify(repository, never()).save(any());
  }

  @Test
  @DisplayName("Atualizar: deve falhar quando o morador não existe")
  void atualizarNaoEncontrado() {
    when(repository.findByIdAndStatusNot(1L, Status.REMOVIDO)).thenReturn(Optional.empty());

    assertThrows(RecursoNaoEncontradoException.class, () -> service.atualizar(1L, request));

    verify(repository, never()).save(any());
  }

  @Test
  @DisplayName("Atualizar: deve recusar id inválido")
  void atualizarIdInvalido() {
    assertThrows(ObjetoNulloException.class, () -> service.atualizar(0L, request));

    verifyNoInteractions(repository);
  }

  @Test
  @DisplayName("Remover: deve fazer a remoção lógica")
  void removerSucesso() {
    Morador morador = new Morador();
    when(repository.findByIdAndStatusNot(1L, Status.REMOVIDO)).thenReturn(Optional.of(morador));

    service.remover(1L);

    assertEquals(Status.REMOVIDO, morador.getStatus());
    verify(repository).save(morador);
  }

  @Test
  @DisplayName("Remover: deve falhar quando o morador não existe")
  void removerNaoEncontrado() {
    when(repository.findByIdAndStatusNot(1L, Status.REMOVIDO)).thenReturn(Optional.empty());

    assertThrows(RecursoNaoEncontradoException.class, () -> service.remover(1L));

    verify(repository, never()).save(any());
  }

  @Test
  @DisplayName("Remover: deve recusar id nulo")
  void removerIdNulo() {
    assertThrows(ObjetoNulloException.class, () -> service.remover(null));

    verifyNoInteractions(repository);
  }

  @Test
  @DisplayName("Entregas: deve retornar o morador com as entregas")
  void entregasSucesso() {
    Morador morador = new Morador();
    Entrega entrega = new Entrega();
    when(repository.findByIdAndStatusNot(1L, Status.INATIVO)).thenReturn(Optional.of(morador));
    when(mapper.toDTO(morador)).thenReturn(response);
    when(repository.buscaEntregasPorMorador(1L, "", pageable))
        .thenReturn(new PageImpl<>(List.of(entrega)));
    when(mapperEntrega.toDto(entrega)).thenReturn(entregaResponse);

    assertNotNull(service.buscarEntregasPorMorador(pageable, 1L, ""));

    verify(mapperEntrega).toDto(entrega);
  }

  @Test
  @DisplayName("Entregas: deve falhar quando o morador não existe")
  void entregasSemMorador() {
    when(repository.findByIdAndStatusNot(1L, Status.INATIVO)).thenReturn(Optional.empty());

    assertThrows(EntityNotFoundException.class,
        () -> service.buscarEntregasPorMorador(pageable, 1L, ""));
  }

  @Test
  @DisplayName("Blocos: deve converter cada bloco em DTO")
  void blocos() {
    when(repository.buscarBlocos()).thenReturn(List.of("A", "B"));

    assertEquals(List.of(new BlocoResponse("A"), new BlocoResponse("B")), service.buscarBlocos());
  }

  private Morador moradorComCpf() {
    Morador morador = new Morador();
    morador.setCpf(CPF);
    return morador;
  }
}