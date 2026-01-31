package com.example.invoice.service;

import com.example.invoice.model.Invoice;
import com.example.invoice.model.InvoiceItem;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
public class PdfService {
    
    private static final Logger logger = LoggerFactory.getLogger(PdfService.class);
    private static final String INVOICE_FOLDER = "invoices";

    public String createInvoice(Invoice invoice) throws IOException {
        if (invoice == null || invoice.getCustomerName() == null || invoice.getCustomerName().isEmpty()) {
            throw new IllegalArgumentException("Invoice and customer name cannot be null");
        }
        
        if (invoice.getItems() == null || invoice.getItems().isEmpty()) {
            throw new IllegalArgumentException("Invoice must contain at least one item");
        }

        String fileName = sanitizeFileName(invoice.getCustomerName()) + "_" + System.currentTimeMillis() + ".pdf";
        String folder = System.getProperty("user.dir") + File.separator + INVOICE_FOLDER;
        new File(folder).mkdirs();
        String filePath = folder + File.separator + fileName;

        try (PDDocument document = new PDDocument()) {
            addInvoicePages(document, invoice);
            document.save(filePath);
            logger.info("Invoice generated successfully: {} with {} items", filePath, invoice.getItems().size());
            
        } catch (IOException e) {
            logger.error("Failed to generate invoice", e);
            throw new IOException("Error generating PDF: " + e.getMessage(), e);
        }
        
        return filePath;
    }
    
    private void addInvoicePages(PDDocument document, Invoice invoice) throws IOException {
        PDPage page = new PDPage();
        document.addPage(page);
        
        try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
            float pageWidth = 595;
            float pageHeight = 842;
            float leftMargin = 40;
            float rightMargin = 40;
            float contentWidth = pageWidth - leftMargin - rightMargin;
            
            // Store Name - Centered and Bold - MOVED DOWN
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA_BOLD, 18);
            float storeTitleWidth = PDType1Font.HELVETICA_BOLD.getStringWidth("RISING GENERAL STORE") / 1000 * 18;
            float centerX = (pageWidth - storeTitleWidth) / 2;
            contentStream.newLineAtOffset(centerX, 750);
            contentStream.showText("RISING GENERAL STORE");
            contentStream.endText();
            
            // Invoice Title - Centered
            float yPosition = 720;
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA_BOLD, 16);
            float invoiceTitleWidth = PDType1Font.HELVETICA_BOLD.getStringWidth("INVOICE") / 1000 * 16;
            centerX = (pageWidth - invoiceTitleWidth) / 2;
            contentStream.newLineAtOffset(centerX, yPosition);
            contentStream.showText("INVOICE");
            contentStream.endText();
            
            yPosition = 700;
            // Separator line
            contentStream.setLineWidth(2f);
            contentStream.moveTo(leftMargin, yPosition);
            contentStream.lineTo(pageWidth - rightMargin, yPosition);
            contentStream.stroke();
            
            // Customer and Date info
            yPosition = 680;
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA, 11);
            contentStream.newLineAtOffset(leftMargin, yPosition);
            contentStream.showText("Customer Name: " + invoice.getCustomerName());
            contentStream.endText();
            
            yPosition -= 18;
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA, 11);
            contentStream.newLineAtOffset(leftMargin, yPosition);
            contentStream.showText("Date: " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
            contentStream.endText();
            
            yPosition -= 25;
            
            // Table Header Background and Lines
            float tableYStart = yPosition;
            float col1 = leftMargin;
            float col2 = leftMargin + 250;
            float col3 = leftMargin + 320;
            float col4 = leftMargin + 400;
            
            // Header background line
            contentStream.setLineWidth(1.5f);
            contentStream.moveTo(col1, yPosition);
            contentStream.lineTo(pageWidth - rightMargin, yPosition);
            contentStream.stroke();
            
            // Table Headers
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA_BOLD, 12);
            contentStream.newLineAtOffset(col1, yPosition - 12);
            contentStream.showText("Item Name");
            contentStream.newLineAtOffset(col2 - col1, 0);
            contentStream.showText("Qty");
            contentStream.newLineAtOffset(col3 - col2, 0);
            contentStream.showText("Price");
            contentStream.newLineAtOffset(col4 - col3, 0);
            contentStream.showText("Total");
            contentStream.endText();
            
            yPosition -= 25;
            
            // Header bottom line
            contentStream.setLineWidth(1f);
            contentStream.moveTo(col1, yPosition);
            contentStream.lineTo(pageWidth - rightMargin, yPosition);
            contentStream.stroke();
            
            yPosition -= 15;
            double grandTotal = 0;
            int itemCount = 0;
            
            // Items - Each item in its own text block with proper table formatting
            for (InvoiceItem item : invoice.getItems()) {
                double itemTotal = item.getTotal();
                grandTotal += itemTotal;
                
                // Item row
                contentStream.beginText();
                contentStream.setFont(PDType1Font.HELVETICA, 11);
                contentStream.newLineAtOffset(col1, yPosition);
                contentStream.showText(truncate(item.getName(), 30));
                contentStream.endText();
                
                contentStream.beginText();
                contentStream.setFont(PDType1Font.HELVETICA, 11);
                contentStream.newLineAtOffset(col2, yPosition);
                contentStream.showText(String.valueOf(item.getQuantity()));
                contentStream.endText();
                
                contentStream.beginText();
                contentStream.setFont(PDType1Font.HELVETICA, 11);
                contentStream.newLineAtOffset(col3, yPosition);
                contentStream.showText(String.format("Rs. %.2f", item.getPrice()));
                contentStream.endText();
                
                contentStream.beginText();
                contentStream.setFont(PDType1Font.HELVETICA, 11);
                contentStream.newLineAtOffset(col4, yPosition);
                contentStream.showText(String.format("Rs. %.2f", itemTotal));
                contentStream.endText();
                
                // Item separator line
                contentStream.setLineWidth(0.3f);
                yPosition -= 18;
                contentStream.moveTo(col1, yPosition);
                contentStream.lineTo(pageWidth - rightMargin, yPosition);
                contentStream.stroke();
                
                yPosition -= 12;
                itemCount++;
                
                logger.debug("Added item {} to PDF at y={}: {} qty={} price={} total={}", 
                    itemCount, yPosition + 30, item.getName(), item.getQuantity(), item.getPrice(), itemTotal);
            }
            
            // Total line - Bold
            yPosition -= 5;
            contentStream.setLineWidth(2f);
            contentStream.moveTo(col1, yPosition);
            contentStream.lineTo(pageWidth - rightMargin, yPosition);
            contentStream.stroke();
            
            yPosition -= 20;
            
            // Grand Total - Fixed spacing so text doesn't overlap
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA_BOLD, 13);
            contentStream.newLineAtOffset(col2 + 50, yPosition);
            contentStream.showText("TOTAL AMOUNT:");
            contentStream.endText();
            
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA_BOLD, 13);
            contentStream.newLineAtOffset(col2 + 180, yPosition);
            contentStream.showText("Rs. " + String.format("%.2f", grandTotal));
            contentStream.endText();
            
            yPosition -= 40;
            
            // Footer
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA, 9);
            contentStream.newLineAtOffset(leftMargin, yPosition);
            contentStream.showText("Thank you for your business!");
            contentStream.endText();
            
            logger.info("✅ Invoice created with {} items, Total: Rs. {}", itemCount, grandTotal);
        }
    }
    
    private String sanitizeFileName(String name) {
        return name.replaceAll("[^a-zA-Z0-9_-]", "_")
                   .replaceAll("_+", "_")
                   .replaceAll("^_|_$", "");
    }
    
    private String truncate(String str, int length) {
        return str.length() > length ? str.substring(0, length) : str;
    }
}
