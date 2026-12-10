package com.chinaglia.condtruck.service.export;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.util.WorkbookUtil;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import com.chinaglia.condtruck.model.Entrega;

@Component
public class ExcelExport {

  private static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");
  private static final String FORMATO_DATA_HORA = "dd/MM/yyyy HH:mm";

  public byte[] gerarRelatorio(List<Entrega> entregas, String nomePlanilha, List<String> cabecalhos) {

    try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream saida = new ByteArrayOutputStream()) {

      XSSFSheet planilha = criarPlanilha(workbook, nomePlanilha);
      criarCabecalho(workbook, planilha, cabecalhos);
      criarLinhas(workbook, planilha, entregas);

      ajustarLarguras(planilha, cabecalhos.size());
      planilha.createFreezePane(0, 1);

      workbook.write(saida);
      return saida.toByteArray();

    } catch (IOException e) {
      throw new UncheckedIOException("Erro ao gerar a planilha", e);
    }
  }

  private XSSFSheet criarPlanilha(XSSFWorkbook workbook, String nomePlanilha) {
    return workbook.createSheet(WorkbookUtil.createSafeSheetName(nomePlanilha));
  }

  private void criarCabecalho(XSSFWorkbook workbook, XSSFSheet planilha, List<String> cabecalhos) {

    Font negrito = workbook.createFont();
    negrito.setBold(true);

    CellStyle estilo = workbook.createCellStyle();
    estilo.setFont(negrito);
    estilo.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
    estilo.setFillPattern(FillPatternType.SOLID_FOREGROUND);

    XSSFRow cabecalho = planilha.createRow(0);

    for (int i = 0; i < cabecalhos.size(); i++) {
      XSSFCell celula = criarCelula(cabecalho, i, cabecalhos.get(i));
      celula.setCellStyle(estilo);
    }
  }

  private XSSFCell criarCelula(XSSFRow row, int indice, String valor) {
    XSSFCell cell = row.createCell(indice);
    cell.setCellValue(valor == null ? "" : valor);
    return cell;
  }

  private void criarCelulaData(XSSFRow row, int indice, Instant valor, CellStyle estilo) {
    XSSFCell cell = row.createCell(indice);
    if (valor == null) {
      return; 
    }
    cell.setCellValue(LocalDateTime.ofInstant(valor, ZONA));
    cell.setCellStyle(estilo);
  }

  private void criarLinhas(XSSFWorkbook workbook, XSSFSheet planilha, List<Entrega> entregas) {

    DataFormat formato = workbook.createDataFormat();
    CellStyle estiloDataHora = workbook.createCellStyle();
    estiloDataHora.setDataFormat(formato.getFormat(FORMATO_DATA_HORA));

    for (int i = 0; i < entregas.size(); i++) {
      Entrega entrega = entregas.get(i);
      XSSFRow linha = planilha.createRow(i + 1);

      criarCelula(linha, 0, ( entrega.getDestinatario() != null ? entrega.getDestinatario().getNome() : "" ));
      criarCelula(linha, 1, ( entrega.getDestinatario() != null ? entrega.getDestinatario().getBloco() : "" ));
      criarCelula(linha, 2, ( entrega.getDestinatario() != null ? entrega.getDestinatario().getApartamento() : "" ));
      criarCelula(linha, 3, entrega.getStatus() == null ? null : entrega.getStatus().name());
      criarCelulaData(linha, 4, entrega.getDataHoraChegada(), estiloDataHora);
    }
  }

  private void ajustarLarguras(XSSFSheet planilha, int quantidadeColunas) {
    for (int i = 0; i < quantidadeColunas; i++) {
      planilha.autoSizeColumn(i);
    }
  }
}