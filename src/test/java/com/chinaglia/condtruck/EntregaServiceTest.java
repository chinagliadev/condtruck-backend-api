package com.chinaglia.condtruck;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.chinaglia.condtruck.DTO.request.EntregaRequest;
import com.chinaglia.condtruck.DTO.request.RegistrarRetiradaRequest;
import com.chinaglia.condtruck.DTO.response.EntregaResponse;
import com.chinaglia.condtruck.Enum.Status;
import com.chinaglia.condtruck.Enum.StatusEntrega;
import com.chinaglia.condtruck.globalException.OperacaoNaoPermitidaException;
import com.chinaglia.condtruck.globalException.RecursoNaoEncontradoException;
import com.chinaglia.condtruck.mapper.EntregaMapper;
import com.chinaglia.condtruck.model.Entrega;
import com.chinaglia.condtruck.model.Morador;
import com.chinaglia.condtruck.model.Usuario;
import com.chinaglia.condtruck.repository.EntregaRepository;
import com.chinaglia.condtruck.repository.MoradorRepository;
import com.chinaglia.condtruck.service.EntregaService;
import com.chinaglia.condtruck.service.UsuarioLogadoService;

@ExtendWith(MockitoExtension.class)
class EntregaServiceTest {

  private static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");
  private static final byte[] PNG = { (byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a };

  @Mock private MoradorRepository moradorRepository;
  @Mock private EntregaRepository entregaRepository;
  @Mock private EntregaMapper mapper;
  @Mock private UsuarioLogadoService usuarioLogadoService;
  @Mock private EntregaRequest entregaRequest;
  @Mock private EntregaResponse entregaResponse;
  @Mock private Usuario usuario;

  @TempDir
  Path pasta; // pasta temporária para as fotos

  private EntregaService service;
  private final RegistrarRetiradaRequest retirada = new RegistrarRetiradaRequest(2L);
  private final Morador morador = new Morador();
  private final Pageable pageable = PageRequest.of(0, 10);

  @BeforeEach
  void setup() {
    service = new EntregaService(moradorRepository, entregaRepository, mapper,
        usuarioLogadoService, pasta.toString());
  }

  @Test
  @DisplayName("Salvar: deve registrar a entrega aguardando retirada")
  void salvarSucesso() throws IOException {
    Entrega entrega = prepararCadastro();

    service.salvarEntrega(entregaRequest, null);

    assertSame(morador, entrega.getDestinatario());
    assertSame(usuario, entrega.getRecebidaPor());
    assertEquals(StatusEntrega.AGUARDANDO_RETIRADA, entrega.getStatus());
    assertNotNull(entrega.getDataHoraChegada());
    verify(entregaRepository).save(entrega);
  }

  @Test
  @DisplayName("Salvar: deve gravar a foto válida")
  void salvarComFoto() throws IOException {
    Entrega entrega = prepararCadastro();

    service.salvarEntrega(entregaRequest, foto(PNG));

    assertTrue(Files.exists(pasta.resolve(entrega.getCaminhoFoto())));
    verify(entregaRepository).save(entrega);
  }

  @Test
  @DisplayName("Salvar: deve recusar arquivo que não é imagem")
  void salvarComFotoInvalida() {
    prepararCadastro();

    assertThrows(OperacaoNaoPermitidaException.class,
        () -> service.salvarEntrega(entregaRequest, foto("texto".getBytes())));

    verify(entregaRepository, never()).save(any());
  }

  @Test
  @DisplayName("Salvar: deve falhar quando o morador não é encontrado")
  void salvarSemMorador() {
    moradorNaoEncontrado();

    assertThrows(RecursoNaoEncontradoException.class,
        () -> service.salvarEntrega(entregaRequest, null));

    verify(entregaRepository, never()).save(any());
  }

  @Test
  @DisplayName("Atualizar: deve salvar os novos dados")
  void atualizarSucesso() throws IOException {
    Entrega entrega = entrega(StatusEntrega.AGUARDANDO_RETIRADA);
    moradorEncontrado();
    when(entregaRepository.findById(1L)).thenReturn(Optional.of(entrega));

    service.atualizar(entregaRequest, null, 1L);

    assertSame(morador, entrega.getDestinatario());
    verify(entregaRepository).save(entrega);
  }

  @Test
  @DisplayName("Atualizar: deve substituir a foto anterior")
  void atualizarTrocaFoto() throws IOException {
    Path antiga = Files.write(pasta.resolve("antiga.png"), PNG);
    Entrega entrega = entrega(StatusEntrega.AGUARDANDO_RETIRADA);
    entrega.setCaminhoFoto("antiga.png");
    moradorEncontrado();
    when(entregaRepository.findById(1L)).thenReturn(Optional.of(entrega));

    service.atualizar(entregaRequest, foto(PNG), 1L);

    assertFalse(Files.exists(antiga));
    assertTrue(Files.exists(pasta.resolve(entrega.getCaminhoFoto())));
  }

  @Test
  @DisplayName("Atualizar: deve falhar quando o morador não é encontrado")
  void atualizarSemMorador() {
    moradorNaoEncontrado();

    assertThrows(RecursoNaoEncontradoException.class,
        () -> service.atualizar(entregaRequest, null, 1L));

    verify(entregaRepository, never()).save(any());
  }

  @Test
  @DisplayName("Atualizar: deve falhar quando a entrega não existe")
  void atualizarSemEntrega() {
    moradorEncontrado();
    when(entregaRepository.findById(1L)).thenReturn(Optional.empty());

    assertThrows(RecursoNaoEncontradoException.class,
        () -> service.atualizar(entregaRequest, null, 1L));

    verify(entregaRepository, never()).save(any());
  }

  @Test
  @DisplayName("Atualizar: não deve editar entrega já entregue")
  void atualizarEntregaEntregue() {
    moradorEncontrado();
    when(entregaRepository.findById(1L))
        .thenReturn(Optional.of(entrega(StatusEntrega.ENTREGUE)));

    assertThrows(OperacaoNaoPermitidaException.class,
        () -> service.atualizar(entregaRequest, null, 1L));

    verify(entregaRepository, never()).save(any());
  }

  @Test
  @DisplayName("Retirar: deve marcar a entrega como entregue")
  void retirarSucesso() {
    Entrega entrega = entrega(StatusEntrega.AGUARDANDO_RETIRADA);
    when(entregaRepository.findById(1L)).thenReturn(Optional.of(entrega));
    when(moradorRepository.findByIdAndStatusNot(2L, Status.INATIVO)).thenReturn(Optional.of(morador));

    service.retirarEntrega(retirada, 1L);

    assertEquals(StatusEntrega.ENTREGUE, entrega.getStatus());
    assertSame(morador, entrega.getRetiradoPor());
    assertNotNull(entrega.getDataHoraRetirada());
    verify(entregaRepository).save(entrega);
  }

  @Test
  @DisplayName("Retirar: deve falhar quando a entrega não existe")
  void retirarSemEntrega() {
    when(entregaRepository.findById(1L)).thenReturn(Optional.empty());

    assertThrows(RecursoNaoEncontradoException.class,
        () -> service.retirarEntrega(retirada, 1L));

    verify(entregaRepository, never()).save(any());
  }

  @Test
  @DisplayName("Retirar: deve falhar quando o morador está indisponível")
  void retirarSemMorador() {
    when(entregaRepository.findById(1L))
        .thenReturn(Optional.of(entrega(StatusEntrega.AGUARDANDO_RETIRADA)));
    when(moradorRepository.findByIdAndStatusNot(2L, Status.INATIVO)).thenReturn(Optional.empty());

    assertThrows(RecursoNaoEncontradoException.class,
        () -> service.retirarEntrega(retirada, 1L));

    verify(entregaRepository, never()).save(any());
  }

  @Test
  @DisplayName("Retirar: não deve retirar entrega já entregue")
  void retirarEntregaEntregue() {
    when(entregaRepository.findById(1L))
        .thenReturn(Optional.of(entrega(StatusEntrega.ENTREGUE)));
    when(moradorRepository.findByIdAndStatusNot(2L, Status.INATIVO)).thenReturn(Optional.of(morador));

    assertThrows(OperacaoNaoPermitidaException.class,
        () -> service.retirarEntrega(retirada, 1L));

    verify(entregaRepository, never()).save(any());
  }

  @Test
  @DisplayName("Listar: deve buscar o período informado incluindo o dia final")
  void listarPorPeriodo() {
    LocalDate inicio = LocalDate.of(2026, 12, 1);
    LocalDate fim = LocalDate.of(2026, 12, 10);
    Instant de = inicio.atStartOfDay(ZONA).toInstant();
    Instant ate = fim.plusDays(1).atStartOfDay(ZONA).toInstant();
    Entrega entrega = new Entrega();
    when(entregaRepository.buscar(Status.ATIVO, "", "", "", null, de, ate, pageable))
        .thenReturn(new PageImpl<>(List.of(entrega)));
    when(mapper.toDto(entrega)).thenReturn(entregaResponse);

    var pagina = service.findAllMorador(pageable, null, null, null, null, inicio, fim);

    assertEquals(List.of(entregaResponse), pagina.getContent());
  }

  @Test
  @DisplayName("Listar: pesquisa por termo sem datas não deve filtrar período")
  void listarPorTermo() {
    when(entregaRepository.buscar(Status.ATIVO, "ana", "", "", null, null, null, pageable))
        .thenReturn(new PageImpl<>(List.of()));

    var pagina = service.findAllMorador(pageable, " ana ", null, null, null, null, null);

    assertTrue(pagina.isEmpty());
  }

  @Test
  @DisplayName("Listar: deve recusar data final anterior à inicial")
  void listarPeriodoInvalido() {
    assertThrows(ResponseStatusException.class,
        () -> service.findAllMorador(pageable, null, null, null, null,
            LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 1)));

    verifyNoInteractions(entregaRepository);
  }

  @Test
  @DisplayName("Buscar por id: deve retornar o DTO")
  void buscarPorIdSucesso() {
    Entrega entrega = new Entrega();
    when(entregaRepository.buscarPorIdEStatus(1L, StatusEntrega.AGUARDANDO_RETIRADA))
        .thenReturn(Optional.of(entrega));
    when(mapper.toDto(entrega)).thenReturn(entregaResponse);

    assertSame(entregaResponse, service.findByIdEntrega(1L));
  }

  @Test
  @DisplayName("Buscar por id: deve falhar quando não encontra")
  void buscarPorIdNaoEncontrado() {
    when(entregaRepository.buscarPorIdEStatus(1L, StatusEntrega.AGUARDANDO_RETIRADA))
        .thenReturn(Optional.empty());

    assertThrows(RecursoNaoEncontradoException.class, () -> service.findByIdEntrega(1L));
  }

  @Test
  @DisplayName("Foto: deve retornar o caminho do arquivo")
  void buscarFotoSucesso() throws IOException {
    Path arquivo = Files.write(pasta.resolve("foto.png"), PNG);
    Entrega entrega = new Entrega();
    entrega.setCaminhoFoto("foto.png");
    when(entregaRepository.findById(1L)).thenReturn(Optional.of(entrega));

    assertEquals(arquivo.toAbsolutePath().normalize(), service.buscarCaminhoFoto(1L));
  }

  @Test
  @DisplayName("Foto: deve falhar quando a entrega não tem foto")
  void buscarFotoInexistente() {
    when(entregaRepository.findById(1L)).thenReturn(Optional.of(new Entrega()));

    assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarCaminhoFoto(1L));
  }

  private Entrega entrega(StatusEntrega status) {
    Entrega entrega = new Entrega();
    entrega.setStatus(status);
    return entrega;
  }

  private Entrega prepararCadastro() {
    Entrega entrega = new Entrega();
    moradorEncontrado();
    when(mapper.toEntity(entregaRequest)).thenReturn(entrega);
    when(usuarioLogadoService.get()).thenReturn(usuario);
    return entrega;
  }

  private void moradorEncontrado() {
    when(entregaRequest.moradorId()).thenReturn(2L);
    when(moradorRepository.findByIdAndStatusNot(2L, Status.REMOVIDO)).thenReturn(Optional.of(morador));
  }

  private void moradorNaoEncontrado() {
    when(entregaRequest.moradorId()).thenReturn(2L);
    when(moradorRepository.findByIdAndStatusNot(2L, Status.REMOVIDO)).thenReturn(Optional.empty());
  }

  private MockMultipartFile foto(byte[] conteudo) {
    return new MockMultipartFile("foto", "foto.png", "image/png", conteudo);
  }
}