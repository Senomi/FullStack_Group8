package com.sis.analytics.transcript.pdf;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.sis.analytics.transcript.model.TranscriptData;
import com.sis.analytics.transcript.model.TranscriptSemester;
import com.sis.analytics.transcript.model.TranscriptSubject;
import com.sis.analytics.transcript.model.TranscriptYear;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfTemplate;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.Map;

/**
 * Renders a transcript to PDF with OpenPDF and draws the verification QR code with ZXing.
 * <p>
 * Targets OpenPDF 3.x (package {@code org.openpdf}, Java 21). If the team pins an older
 * OpenPDF (1.x or 2.0.x, package {@code com.lowagie}) for Java 17, replace {@code org.openpdf}
 * with {@code com.lowagie} in the imports of this one class; nothing else uses OpenPDF.
 */
@Component
public class TranscriptPdfGenerator {

    /** Present on official copies only. */
    public record OfficialMark(String transcriptNo, LocalDateTime issuedAt, String verifyUrl, String snapshotHash) {
    }

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMMM yyyy");

    private static final Font TITLE = new Font(Font.HELVETICA, 14, Font.BOLD);
    private static final Font SUBTITLE = new Font(Font.HELVETICA, 11, Font.NORMAL);
    private static final Font HEADING = new Font(Font.HELVETICA, 10.5f, Font.BOLD);
    private static final Font LABEL = new Font(Font.HELVETICA, 9, Font.BOLD);
    private static final Font TEXT = new Font(Font.HELVETICA, 9, Font.NORMAL);
    private static final Font SMALL = new Font(Font.HELVETICA, 7.5f, Font.NORMAL);

    /** Renders an official copy when {@code mark} is given, otherwise a watermarked provisional print. */
    public byte[] render(TranscriptData data, OfficialMark mark) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 42, 42, 48, 54);
        try {
            PdfWriter writer = PdfWriter.getInstance(document, out);
            writer.setPageEvent(new PageDecorations(mark));
            document.open();

            header(document, data, mark);
            studentDetails(document, data, mark);
            for (TranscriptSemester semester : data.semesters()) {
                semester(document, semester);
            }
            summary(document, data);
            legend(document);
            if (mark != null) {
                verification(document, writer, mark);
            }
            document.close();
        } catch (Exception ex) {
            throw new IllegalStateException("Transcript PDF could not be generated", ex);
        }
        return out.toByteArray();
    }

    // ------------------------------------------------------------------ sections

    private static void header(Document document, TranscriptData data, OfficialMark mark) throws Exception {
        document.add(centered(text(data.universityName()), TITLE, 2));
        document.add(centered(text(data.facultyName()), SUBTITLE, 8));
        document.add(centered("ACADEMIC TRANSCRIPT", HEADING, 2));
        document.add(centered(mark != null ? "Official copy" : "Provisional print - not an official transcript",
                SMALL, 10));
    }

    private static void studentDetails(Document document, TranscriptData data, OfficialMark mark) throws Exception {
        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{18, 32, 18, 32});
        table.setSpacingAfter(8);
        detail(table, "Name", data.studentName());
        detail(table, "Registration No", data.registrationNo());
        detail(table, "Programme", data.programme());
        detail(table, "Batch (intake)", data.intakeYear() == null ? "-" : String.valueOf(data.intakeYear()));
        detail(table, "Transcript No", mark == null ? "-" : mark.transcriptNo());
        detail(table, mark == null ? "Generated on" : "Issue date",
                mark == null ? format(data.generatedOn() == null ? null : data.generatedOn().atStartOfDay())
                        : format(mark.issuedAt()));
        document.add(table);
    }

    private static void semester(Document document, TranscriptSemester semester) throws Exception {
        Paragraph title = new Paragraph(semester.label(), HEADING);
        title.setSpacingBefore(4);
        title.setSpacingAfter(3);
        document.add(title);

        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{14, 52, 10, 10, 14});
        table.setHeaderRows(1);
        headerCell(table, "Code");
        headerCell(table, "Subject");
        headerCell(table, "Credits");
        headerCell(table, "Grade");
        headerCell(table, "Grade point");
        for (TranscriptSubject subject : semester.subjects()) {
            String name = text(subject.name())
                    + (subject.gpaSubject() ? "" : " *")
                    + (subject.repeat() ? " (R)" : "")
                    + (subject.medicalResit() ? " (M)" : "");
            cell(table, text(subject.code()), Element.ALIGN_LEFT);
            cell(table, name, Element.ALIGN_LEFT);
            cell(table, String.valueOf(subject.credits()), Element.ALIGN_CENTER);
            cell(table, text(subject.grade()), Element.ALIGN_CENTER);
            cell(table, decimal(subject.gradePoint(), 1), Element.ALIGN_CENTER);
        }
        PdfPCell gpa = new PdfPCell(new Phrase("Semester GPA: " + decimal(semester.gpa(), 2)
                + "   (" + semester.credits() + " GPA credits)", LABEL));
        gpa.setColspan(5);
        gpa.setHorizontalAlignment(Element.ALIGN_RIGHT);
        gpa.setPadding(4);
        gpa.setBorder(Rectangle.NO_BORDER);
        table.addCell(gpa);
        document.add(table);
    }

    private static void summary(Document document, TranscriptData data) throws Exception {
        Paragraph title = new Paragraph("Summary", HEADING);
        title.setSpacingBefore(8);
        title.setSpacingAfter(3);
        document.add(title);

        PdfPTable years = new PdfPTable(3);
        years.setWidthPercentage(60);
        years.setHorizontalAlignment(Element.ALIGN_LEFT);
        years.setWidths(new float[]{40, 30, 30});
        headerCell(years, "Year");
        headerCell(years, "Year GPA");
        headerCell(years, "GPA credits");
        for (TranscriptYear year : data.years()) {
            cell(years, "Year " + year.level(), Element.ALIGN_LEFT);
            cell(years, decimal(year.gpa(), 2), Element.ALIGN_CENTER);
            cell(years, String.valueOf(year.credits()), Element.ALIGN_CENTER);
        }
        years.setSpacingAfter(6);
        document.add(years);

        PdfPTable totals = new PdfPTable(2);
        totals.setWidthPercentage(60);
        totals.setHorizontalAlignment(Element.ALIGN_LEFT);
        totals.setWidths(new float[]{55, 45});
        detail(totals, "Computer Science GPA", applicable(data.computerScienceGpa()));
        detail(totals, "Electronics GPA", applicable(data.electronicsGpa()));
        detail(totals, "Overall CGPA", decimal(data.cgpa(), 2));
        detail(totals, "Credits counted in CGPA", String.valueOf(data.gpaCredits()));
        detail(totals, "Credits earned", String.valueOf(data.creditsEarned()));
        detail(totals, "Class", data.degreeClass() == null ? "-" : data.degreeClass());
        document.add(totals);
    }

    private static void legend(Document document) throws Exception {
        Paragraph legend = new Paragraph("* Non-GPA subject    (R) Repeat attempt: grade counted at the repeat cap    "
                + "(M) Medical re-sit: counted as a first attempt    Only published results are shown.", SMALL);
        legend.setSpacingBefore(8);
        document.add(legend);
    }

    private static void verification(Document document, PdfWriter writer, OfficialMark mark) throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{18, 82});
        table.setSpacingBefore(12);

        PdfPCell qr = new PdfPCell(Image.getInstance(qrTemplate(writer, mark.verifyUrl(), 78)), false);
        qr.setBorder(Rectangle.NO_BORDER);
        qr.setPadding(2);
        table.addCell(qr);

        PdfPCell text = new PdfPCell(new Phrase(
                "Verify this transcript by scanning the code or opening:\n" + mark.verifyUrl()
                        + "\n\nTranscript No: " + mark.transcriptNo()
                        + "\nData fingerprint (SHA-256): " + mark.snapshotHash(), TEXT));
        text.setBorder(Rectangle.NO_BORDER);
        text.setVerticalAlignment(Element.ALIGN_MIDDLE);
        table.addCell(text);
        document.add(table);
    }

    // ------------------------------------------------------------------ QR code

    /** Draws the QR code as vector squares in a template (no AWT or image files needed). */
    private static PdfTemplate qrTemplate(PdfWriter writer, String content, float size) throws Exception {
        Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
        hints.put(EncodeHintType.MARGIN, 1);
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
        BitMatrix matrix = new QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, 0, 0, hints);

        PdfTemplate template = writer.getDirectContent().createTemplate(size, size);
        float module = size / Math.max(matrix.getWidth(), matrix.getHeight());
        template.setGrayFill(0f);
        for (int y = 0; y < matrix.getHeight(); y++) {
            for (int x = 0; x < matrix.getWidth(); x++) {
                if (matrix.get(x, y)) {
                    template.rectangle(x * module, size - (y + 1) * module, module, module);
                }
            }
        }
        template.fill();
        return template;
    }

    // ------------------------------------------------------------------ page decorations

    /** Page footer on every page, and the PROVISIONAL watermark on unofficial prints. */
    private static final class PageDecorations extends PdfPageEventHelper {

        private final OfficialMark mark;

        PageDecorations(OfficialMark mark) {
            this.mark = mark;
        }

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            PdfContentByte canvas = writer.getDirectContent();
            String footer = (mark == null ? "Provisional print" : "Transcript No " + mark.transcriptNo())
                    + "  |  Page " + writer.getPageNumber();
            ColumnText.showTextAligned(canvas, Element.ALIGN_CENTER, new Phrase(footer, SMALL),
                    (document.left() + document.right()) / 2, document.bottom() - 20, 0);
            if (mark == null) {
                try {
                    BaseFont font = BaseFont.createFont(BaseFont.HELVETICA_BOLD, BaseFont.WINANSI, BaseFont.NOT_EMBEDDED);
                    canvas.saveState();
                    canvas.setGrayFill(0.88f);
                    canvas.beginText();
                    canvas.setFontAndSize(font, 64);
                    canvas.showTextAligned(PdfContentByte.ALIGN_CENTER, "PROVISIONAL",
                            document.getPageSize().getWidth() / 2, document.getPageSize().getHeight() / 2, 45);
                    canvas.endText();
                    canvas.restoreState();
                } catch (IOException | DocumentException ex) {
                    // The watermark is cosmetic; the "Provisional print" header and footer remain.
                }
            }
        }
    }

    // ------------------------------------------------------------------ small helpers

    private static Paragraph centered(String value, Font font, float spacingAfter) {
        Paragraph paragraph = new Paragraph(value, font);
        paragraph.setAlignment(Element.ALIGN_CENTER);
        paragraph.setSpacingAfter(spacingAfter);
        return paragraph;
    }

    private static void detail(PdfPTable table, String label, String value) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, LABEL));
        labelCell.setBorder(Rectangle.NO_BORDER);
        labelCell.setPadding(3);
        table.addCell(labelCell);
        PdfPCell valueCell = new PdfPCell(new Phrase(text(value), TEXT));
        valueCell.setBorder(Rectangle.NO_BORDER);
        valueCell.setPadding(3);
        table.addCell(valueCell);
    }

    private static void headerCell(PdfPTable table, String value) {
        PdfPCell cell = new PdfPCell(new Phrase(value, LABEL));
        cell.setGrayFill(0.9f);
        cell.setPadding(4);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);
    }

    private static void cell(PdfPTable table, String value, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(value, TEXT));
        cell.setPadding(3.5f);
        cell.setHorizontalAlignment(alignment);
        table.addCell(cell);
    }

    private static String decimal(BigDecimal value, int scale) {
        return value == null ? "-" : value.setScale(scale, RoundingMode.HALF_UP).toPlainString();
    }

    private static String applicable(BigDecimal gpa) {
        return gpa == null ? "Not applicable" : decimal(gpa, 2);
    }

    private static String format(LocalDateTime dateTime) {
        return dateTime == null ? "-" : dateTime.format(DATE);
    }

    private static String text(String value) {
        return value == null ? "-" : value;
    }
}
