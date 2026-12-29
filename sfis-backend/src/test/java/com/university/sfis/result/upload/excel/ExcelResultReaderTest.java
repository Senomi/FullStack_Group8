package com.university.sfis.result.upload.excel;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.university.sfis.exception.BadRequestException;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

class ExcelResultReaderTest {

    private final ExcelResultReader reader = new ExcelResultReader(100);

    @Test
    void readsRegistrationNumbersAsTextAndKeepsExcelRowNumbers() throws Exception {
        MockMultipartFile file = workbookFile("results.xlsx", true);

        var rows = reader.read(file);

        assertThat(rows).hasSize(1);
        assertThat(rows.getFirst().registrationNumber()).isEqualTo("000123");
        assertThat(rows.getFirst().marks()).isEqualByComparingTo(new BigDecimal("85.5"));
        assertThat(rows.getFirst().excelRowNumber()).isEqualTo(2);
    }

    @Test
    void rejectsExtensionThatDoesNotMatchTheWorkbookContent() throws Exception {
        MockMultipartFile file = workbookFile("results.xls", true);

        assertThatThrownBy(() -> reader.read(file))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("extension does not match");
    }

    @Test
    void rejectsWorkbooksWithoutStudentRecords() throws Exception {
        MockMultipartFile file = workbookFile("results.xlsx", false);

        assertThatThrownBy(() -> reader.read(file))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("no student records");
    }

    @Test
    void reportsNonNumericMarksAtRowLevelInsteadOfRejectingWholeWorkbook() throws Exception {
        MockMultipartFile file = workbookFileWithMarks("results.xlsx", "not a number");

        var row = reader.read(file).getFirst();

        assertThat(row.excelRowNumber()).isEqualTo(2);
        assertThat(row.marks()).isNull();
        assertThat(row.marksError()).isEqualTo("Marks must be numeric");
    }

    private MockMultipartFile workbookFile(String filename, boolean includeRow) throws Exception {
        return workbookFileWithMarks(filename, includeRow ? "85.5" : null);
    }

    private MockMultipartFile workbookFileWithMarks(String filename, String marks) throws Exception {
        byte[] content;
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            var sheet = workbook.createSheet("Results");
            var header = sheet.createRow(0);
            header.createCell(0).setCellValue("Registration Number");
            header.createCell(1).setCellValue("Marks");
            if (marks != null) {
                var row = sheet.createRow(1);
                row.createCell(0).setCellValue("000123");
                row.createCell(1).setCellValue(marks);
            }
            workbook.write(output);
            content = output.toByteArray();
        }
        return new MockMultipartFile("file", filename,
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", content);
    }
}
