package org.example.javafx.reports;

import com.itextpdf.io.font.FontConstants;
import com.itextpdf.kernel.color.Color;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Text;
import org.example.javafx.db.entidades.Pedido;

import java.awt.*;
import java.io.File;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PedidoReports {
    public static void pedidosPeriodo(List<Pedido> pedidoList, java.time.LocalDate inicio, java.time.LocalDate fim){
        String dest = "pedidos.pdf";
        try (PdfWriter writer = new PdfWriter(dest)) {

            PdfDocument pdf = new PdfDocument(writer);
            Document doc = new Document(pdf);

            PdfFont fonteTitulo = PdfFontFactory.createFont(FontConstants.HELVETICA_BOLD);
            Text titulo = new Text("Relação de Pedidos por Período");
            titulo.setFont(fonteTitulo);
            titulo.setFontSize(20);
            Paragraph paragraph = new Paragraph(titulo);
            doc.add(paragraph);

            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            String periodo = "Período: " + inicio.format(dtf) + "  até  " + fim.format(dtf);
            doc.add(new Paragraph(periodo));

            // Colunas: ID, Data, Cliente, Telefone, Total, Entregue, TipoPagamento, Local, Número
            float[] pointColumnWidths = {40F, 80F, 150F, 100F, 60F, 60F, 100F, 80F, 60F};
            Table table = new Table(pointColumnWidths);

            // Header
            table.addHeaderCell(new Cell().add("ID").setBackgroundColor(Color.LIGHT_GRAY));
            table.addHeaderCell(new Cell().add("Data").setBackgroundColor(Color.LIGHT_GRAY));
            table.addHeaderCell(new Cell().add("Cliente").setBackgroundColor(Color.LIGHT_GRAY));
            table.addHeaderCell(new Cell().add("Fone").setBackgroundColor(Color.LIGHT_GRAY));
            table.addHeaderCell(new Cell().add("Total").setBackgroundColor(Color.LIGHT_GRAY));
            table.addHeaderCell(new Cell().add("Entregue").setBackgroundColor(Color.LIGHT_GRAY));
            table.addHeaderCell(new Cell().add("Tipo Pagto").setBackgroundColor(Color.LIGHT_GRAY));
            table.addHeaderCell(new Cell().add("Local").setBackgroundColor(Color.LIGHT_GRAY));
            table.addHeaderCell(new Cell().add("Nº").setBackgroundColor(Color.LIGHT_GRAY));

            DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            for (Pedido p : pedidoList) {
                table.addCell(new Cell().add(String.valueOf(p.getId())));
                table.addCell(new Cell().add(p.getData() != null ? p.getData().format(df) : ""));
                table.addCell(new Cell().add(p.getNomeCliente()));
                table.addCell(new Cell().add(p.getFoneCliente()));
                table.addCell(new Cell().add(String.format("%.2f", p.getTotal())));
                table.addCell(new Cell().add(p.getEntregue()));
                table.addCell(new Cell().add(p.getTipoPagamento() != null ? p.getTipoPagamento().getNome() : ""));
                table.addCell(new Cell().add(p.getLocal()));
                table.addCell(new Cell().add(p.getNumero()));
            }

            doc.add(table);
            doc.close();
            Desktop.getDesktop().open(new File(dest));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
