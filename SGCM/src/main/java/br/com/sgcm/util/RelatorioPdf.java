package br.com.sgcm.util;

import br.com.sgcm.exception.SgcmException;
import br.com.sgcm.model.Consulta;
import br.com.sgcm.model.StatusConsulta;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Gera relatório detalhado de consultas em PDF usando OpenPDF. */
public final class RelatorioPdf {

    private RelatorioPdf() { }

    public static void gerar(List<Consulta> consultas, File destino, String periodo,
                             String filtroMedico, String filtroStatus, String geradoPor) {
        Font fTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
        Font fSubtitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
        Font fNormal = FontFactory.getFont(FontFactory.HELVETICA, 9);
        Font fNegrito = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9);
        Font fCabecalho = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Font.NORMAL, Color.WHITE);

        Document doc = new Document(PageSize.A4.rotate(), 30, 30, 30, 30);
        FileOutputStream saida = null;
        try {
            saida = new FileOutputStream(destino);
            PdfWriter.getInstance(doc, saida);
            doc.open();

            Paragraph titulo = new Paragraph("RELATÓRIO DE CONSULTAS - SGCM", fTitulo);
            titulo.setAlignment(Element.ALIGN_CENTER);
            titulo.setSpacingAfter(5);
            doc.add(titulo);

            Paragraph identificacao = new Paragraph("Sistema de Gerenciamento de Clínica Médica", fSubtitulo);
            identificacao.setAlignment(Element.ALIGN_CENTER);
            identificacao.setSpacingAfter(14);
            doc.add(identificacao);

            doc.add(new Paragraph("Período: " + periodo, fNormal));
            doc.add(new Paragraph("Médico: " + filtroMedico, fNormal));
            doc.add(new Paragraph("Situação selecionada: " + filtroStatus, fNormal));
            doc.add(new Paragraph("Emitido por: " + geradoPor + "    |    Emissão: "
                    + Formatador.dataHora(LocalDateTime.now()), fNormal));

            Map<StatusConsulta, Integer> totais = new EnumMap<>(StatusConsulta.class);
            for (StatusConsulta status : StatusConsulta.values()) totais.put(status, 0);
            for (Consulta consulta : consultas) {
                totais.put(consulta.getStatus(), totais.get(consulta.getStatus()) + 1);
            }

            PdfPTable resumo = new PdfPTable(4);
            resumo.setWidthPercentage(100);
            resumo.setSpacingBefore(12);
            resumo.setSpacingAfter(12);
            adicionarResumo(resumo, "TOTAL", consultas.size(), fNegrito);
            adicionarResumo(resumo, "REALIZADAS", totais.getOrDefault(StatusConsulta.REALIZADA, 0), fNegrito);
            adicionarResumo(resumo, "AGENDADAS", totais.getOrDefault(StatusConsulta.AGENDADA, 0), fNegrito);
            adicionarResumo(resumo, "CANCELADAS", totais.getOrDefault(StatusConsulta.CANCELADA, 0), fNegrito);
            doc.add(resumo);

            PdfPTable tabela = new PdfPTable(new float[]{2.2f, 3.0f, 3.0f, 2.5f, 1.8f});
            tabela.setWidthPercentage(100);
            tabela.setHeaderRows(1);
            for (String coluna : new String[]{"Data/Hora", "Paciente", "Médico", "Especialidade", "Situação"}) {
                PdfPCell celula = new PdfPCell(new Phrase(coluna, fCabecalho));
                celula.setBackgroundColor(new Color(31, 78, 121));
                celula.setPadding(6);
                tabela.addCell(celula);
            }
            for (Consulta consulta : consultas) {
                tabela.addCell(celula(Formatador.dataHora(consulta.getDataHora()), fNormal));
                tabela.addCell(celula(consulta.getPaciente().getNome(), fNormal));
                tabela.addCell(celula(consulta.getMedico().getNome(), fNormal));
                tabela.addCell(celula(consulta.getMedico().getEspecialidade(), fNormal));
                tabela.addCell(celula(consulta.getStatus().toString(), fNormal));
            }
            doc.add(tabela);

            Paragraph rodape = new Paragraph(
                    "Documento gerado automaticamente pelo SGCM. Total de registros listados: " + consultas.size(),
                    fNormal);
            rodape.setSpacingBefore(12);
            doc.add(rodape);

            // Finaliza o documento enquanto o fluxo de saída ainda está aberto.
            doc.close();
        } catch (DocumentException | IOException e) {
            throw new SgcmException("Erro ao gerar o PDF: " + e.getMessage(), e);
        } finally {
            if (doc.isOpen()) {
                doc.close();
            }
            if (saida != null) {
                try {
                    saida.close();
                } catch (IOException e) {
                    throw new SgcmException("Erro ao fechar o arquivo PDF: " + e.getMessage(), e);
                }
            }
        }
    }

    private static void adicionarResumo(PdfPTable tabela, String titulo, int total, Font fonte) {
        PdfPCell celula = new PdfPCell(new Phrase(titulo + ": " + total, fonte));
        celula.setPadding(7);
        celula.setHorizontalAlignment(Element.ALIGN_CENTER);
        tabela.addCell(celula);
    }

    private static PdfPCell celula(String texto, Font fonte) {
        PdfPCell celula = new PdfPCell(new Phrase(texto == null ? "" : texto, fonte));
        celula.setPadding(5);
        return celula;
    }
}