package com.medicare.service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import org.springframework.stereotype.Service;

import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.medicare.entity.Order;
import com.medicare.entity.OrderItem;

@Service
public class InvoiceService {

	    public ByteArrayInputStream generateInvoice(Order order) {
	        Document document = new Document();
	        ByteArrayOutputStream out = new ByteArrayOutputStream();

	        try {
	            PdfWriter.getInstance(document, out);
	            document.open();

	            // Title
	            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20);
	            Paragraph title = new Paragraph("Invoice - Medicare", titleFont);
	            title.setAlignment(Element.ALIGN_CENTER);
	            document.add(title);

	            document.add(new Paragraph("Order ID: #" + order.getId()));
	            document.add(new Paragraph("Order Date: " + order.getOrderDate()));
	            document.add(new Paragraph("Customer: " + order.getFullName()));
	            document.add(new Paragraph("Address: " + order.getAddress()));
	            document.add(new Paragraph("Phone: " + order.getPhone()));
	            document.add(new Paragraph("-----------------------------------------------------------"));

	            // Table
	            PdfPTable table = new PdfPTable(4);
	            table.setWidthPercentage(100);
	            table.setSpacingBefore(10f);
	            table.setWidths(new int[]{3, 1, 1, 1});

	            Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
	            table.addCell(new PdfPCell(new Phrase("Product", headFont)));
	            table.addCell(new PdfPCell(new Phrase("Qty", headFont)));
	            table.addCell(new PdfPCell(new Phrase("Price", headFont)));
	            table.addCell(new PdfPCell(new Phrase("Total", headFont)));

	            for (OrderItem item : order.getItems()) {
	                table.addCell(item.getProduct().getName());
	                table.addCell(String.valueOf(item.getQuantity()));
	                table.addCell("₹" + item.getPrice());
	                table.addCell("₹" + (item.getPrice() * item.getQuantity()));
	            }

	            document.add(table);
	            document.add(new Paragraph("-----------------------------------------------------------"));
	            document.add(new Paragraph("Total Amount: ₹" + order.getTotalAmount()));

	            document.close();
	        } catch (Exception e) {
	            e.printStackTrace();
	        }

	        return new ByteArrayInputStream(out.toByteArray());
	    }
	}

