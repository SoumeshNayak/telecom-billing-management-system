package com.telecom.invoice.service;

import com.telecom.invoice.entity.Invoice;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class InvoicePdfService {

    public byte[] generatePdf(Invoice invoice) {

        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            PDPage page = new PDPage();
            document.addPage(page);

            try (PDPageContentStream contentStream =
                         new PDPageContentStream(document, page)) {

                PDType1Font boldFont =
                        new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

                PDType1Font regularFont =
                        new PDType1Font(Standard14Fonts.FontName.HELVETICA);

                // Invoice heading
                addText(contentStream, boldFont, 22,
                        220, 750, "TELECOM BILLING INVOICE");

                // Invoice details
                addText(contentStream, regularFont, 12,
                        50, 700, "Invoice Number: " + invoice.getInvoiceNumber());

                addText(contentStream, regularFont, 12,
                        50, 675, "Invoice Date: " + invoice.getCreatedAt());

                addText(contentStream, regularFont, 12,
                        50, 650, "Customer ID: " + invoice.getCustomerId());

                addText(contentStream, regularFont, 12,
                        50, 625, "Subscription ID: " + invoice.getSubscriptionId());

                addText(contentStream, regularFont, 12,
                        50, 600, "Billing Month: " + invoice.getBillingMonth());

                // Charge details
                addText(contentStream, boldFont, 14,
                        50, 545, "BILLING SUMMARY");

                addText(contentStream, regularFont, 12,
                        50, 510, "Subtotal: Rs. " + invoice.getSubtotal());

                addText(contentStream, regularFont, 12,
                        50, 485, "GST (" + invoice.getTaxPercentage() + "%): Rs. "
                                + invoice.getTaxAmount());

                addText(contentStream, boldFont, 16,
                        50, 440, "TOTAL AMOUNT: Rs. " + invoice.getTotalAmount());

                addText(contentStream, regularFont, 11,
                        50, 390, "Invoice Status: " + invoice.getStatus());

                addText(contentStream, regularFont, 10,
                        50, 100, "Thank you for choosing our telecom services!");

            }

            document.save(outputStream);

            return outputStream.toByteArray();

        } catch (IOException exception) {
            throw new RuntimeException("Failed to generate invoice PDF", exception);
        }
    }

    private void addText(
            PDPageContentStream contentStream,
            PDType1Font font,
            int fontSize,
            float x,
            float y,
            String text
    ) throws IOException {

        contentStream.beginText();
        contentStream.setFont(font, fontSize);
        contentStream.newLineAtOffset(x, y);
        contentStream.showText(text);
        contentStream.endText();
    }
}