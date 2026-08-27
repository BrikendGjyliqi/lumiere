package com.lumiere.api.pos;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.lumiere.api.pos.dto.ReceiptResponse;
import com.lumiere.api.pos.dto.SaleItemResponse;
import com.lumiere.api.pos.dto.SalePaymentResponse;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

/**
 * Renders a simple, clean 80mm-width receipt — this is a POS handout, not a fiscal document,
 * so it deliberately skips fiscalization concerns (see phase scope).
 */
@Service
public class ReceiptPdfService {

    private static final float PAGE_WIDTH = 227f; // ~80mm
    private static final float PAGE_HEIGHT = 1400f; // generous fixed height; content simply ends short
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    public byte[] generate(ReceiptResponse receipt) {
        Document document = new Document(new Rectangle(PAGE_WIDTH, PAGE_HEIGHT), 12, 12, 14, 14);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
            Font smallFont = FontFactory.getFont(FontFactory.HELVETICA, 8);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 9);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9);
            Font totalFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);

            Paragraph title = new Paragraph(receipt.storeName(), titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            Paragraph address = new Paragraph(receipt.storeAddress(), smallFont);
            address.setAlignment(Element.ALIGN_CENTER);
            address.setSpacingAfter(8f);
            document.add(address);

            document.add(divider());

            document.add(line("Sale #", receipt.saleNumber(), boldFont));
            document.add(line("Date", receipt.createdAt().format(TIMESTAMP_FORMAT), bodyFont));
            document.add(line("Cashier", receipt.cashierName() == null ? "—" : receipt.cashierName(), bodyFont));
            if (receipt.customerName() != null) {
                document.add(line("Customer", receipt.customerName(), bodyFont));
            }

            document.add(divider());

            for (SaleItemResponse item : receipt.items()) {
                Paragraph itemName = new Paragraph(item.productName(), boldFont);
                itemName.setSpacingBefore(4f);
                document.add(itemName);
                String qtyLine = item.quantity() + " x €" + item.unitPrice().setScale(2, java.math.RoundingMode.HALF_UP);
                document.add(line(qtyLine, "€" + item.lineTotal().setScale(2, java.math.RoundingMode.HALF_UP), bodyFont));
                if (item.discount() != null && item.discount().signum() > 0) {
                    document.add(line("  Discount", "-€" + item.discount().setScale(2, java.math.RoundingMode.HALF_UP), smallFont));
                }
            }

            document.add(divider());

            document.add(line("Subtotal", "€" + receipt.subtotal().setScale(2, java.math.RoundingMode.HALF_UP), bodyFont));
            if (receipt.discount() != null && receipt.discount().signum() > 0) {
                document.add(line("Discount", "-€" + receipt.discount().setScale(2, java.math.RoundingMode.HALF_UP), bodyFont));
            }
            document.add(line("VAT", "€" + receipt.vatTotal().setScale(2, java.math.RoundingMode.HALF_UP), bodyFont));
            PdfPTable totalLine = line("TOTAL", "€" + receipt.total().setScale(2, java.math.RoundingMode.HALF_UP), totalFont);
            totalLine.setSpacingBefore(4f);
            document.add(totalLine);

            document.add(divider());

            for (SalePaymentResponse payment : receipt.payments()) {
                document.add(line(paymentLabel(payment.method()), "€" + payment.amount().setScale(2, java.math.RoundingMode.HALF_UP), bodyFont));
            }
            if (receipt.changeDue() != null && receipt.changeDue().signum() > 0) {
                document.add(line("Change", "€" + receipt.changeDue().setScale(2, java.math.RoundingMode.HALF_UP), boldFont));
            }

            document.add(divider());

            Paragraph thanks = new Paragraph("Thank you for shopping with us!", smallFont);
            thanks.setAlignment(Element.ALIGN_CENTER);
            thanks.setSpacingBefore(10f);
            document.add(thanks);

            document.close();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate receipt PDF.", e);
        }
        return out.toByteArray();
    }

    private String paymentLabel(String method) {
        return switch (method == null ? "" : method.toUpperCase()) {
            case "CASH" -> "Cash";
            case "CARD" -> "Card";
            case "BANK" -> "Bank";
            case "DEPOSIT" -> "Deposit";
            default -> method;
        };
    }

    private PdfPTable divider() {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(100);
        table.setSpacingBefore(4f);
        table.setSpacingAfter(4f);
        PdfPCell cell = new PdfPCell();
        cell.setBorder(PdfPCell.TOP);
        cell.setBorderWidthTop(0.5f);
        cell.setFixedHeight(1f);
        table.addCell(cell);
        return table;
    }

    // Simple two-column text line — receipts at this width don't need a full table layout
    // for a two-cell row, but PdfPTable is the simplest way to right-align a price reliably.
    private PdfPTable line(String left, String right, Font font) {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        try {
            table.setWidths(new float[]{6f, 4f});
        } catch (com.lowagie.text.DocumentException e) {
            throw new IllegalStateException(e);
        }
        PdfPCell leftCell = new PdfPCell(new Paragraph(left, font));
        leftCell.setBorder(PdfPCell.NO_BORDER);
        leftCell.setPadding(1f);
        PdfPCell rightCell = new PdfPCell(new Paragraph(right, font));
        rightCell.setBorder(PdfPCell.NO_BORDER);
        rightCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        rightCell.setPadding(1f);
        table.addCell(leftCell);
        table.addCell(rightCell);
        return table;
    }
}
