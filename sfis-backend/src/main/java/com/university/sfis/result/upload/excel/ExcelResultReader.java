package com.university.sfis.result.upload.excel;

import com.university.sfis.exception.BadRequestException;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.apache.poi.ooxml.POIXMLException;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.poifs.filesystem.FileMagic;
import org.apache.poi.EncryptedDocumentException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import static org.apache.poi.poifs.filesystem.FileMagic.OLE2;
import static org.apache.poi.poifs.filesystem.FileMagic.OOXML;

@Component
public class ExcelResultReader {

    private static final String RESULTS_SHEET = "Results";
    private static final List<String> EXPECTED_HEADERS = List.of("Registration Number", "Marks");
    private final int maximumRows;

    public ExcelResultReader(@Value("${app.results.maximum-rows}") int maximumRows) {
        this.maximumRows = maximumRows;
    }

    public List<ParsedResultRow> read(MultipartFile file) {
        validateFileType(file);
        try (InputStream input = FileMagic.prepareToCheckMagic(file.getInputStream());
             Workbook workbook = WorkbookFactory.create(input)) {
            Sheet sheet = workbook.getSheet(RESULTS_SHEET);
            if (sheet == null) {
                throw new BadRequestException("Workbook must contain a 'Results' worksheet");
            }
            if (sheet.getLastRowNum() > maximumRows) {
                throw new BadRequestException(
                        "Workbook exceeds the maximum of " + maximumRows + " result rows");
            }
            DataFormatter formatter = new DataFormatter();
            validateHeaders(sheet, formatter);
            List<ParsedResultRow> parsed = new ArrayList<>();
            for (int index = 1; index <= sheet.getLastRowNum(); index++) {
                Row row = sheet.getRow(index);
                if (isEmpty(row, formatter)) {
                    continue;
                }
                String registrationNumber = formattedValue(row, 0, formatter).trim();
                String rawMarks = formattedValue(row, 1, formatter).trim();
                ParsedMarks parsedMarks = parseMarks(rawMarks);
                parsed.add(new ParsedResultRow(index + 1, registrationNumber,
                        parsedMarks.value(), parsedMarks.error()));
            }
            if (parsed.isEmpty()) {
                throw new BadRequestException("Workbook contains no student records");
            }
            return parsed;
        } catch (BadRequestException ex) {
            throw ex;
        } catch (IOException | EncryptedDocumentException | POIXMLException ex) {
            throw new BadRequestException("The uploaded workbook is malformed or corrupted");
        }
    }

    private void validateFileType(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Uploaded file is empty");
        }
        String filename = file.getOriginalFilename();
        String extension = filename == null ? "" : filename.toLowerCase(java.util.Locale.ROOT);
        boolean xlsx = extension.endsWith(".xlsx");
        boolean xls = extension.endsWith(".xls") && !extension.endsWith(".xlsx");
        if (!xlsx && !xls) {
            throw new BadRequestException("Only .xlsx and .xls workbooks are supported");
        }
        try (InputStream input = FileMagic.prepareToCheckMagic(file.getInputStream())) {
            FileMagic fileMagic = FileMagic.valueOf(input);
            if ((xlsx && fileMagic != OOXML) || (xls && fileMagic != OLE2)) {
                throw new BadRequestException("File extension does not match the workbook content");
            }
        } catch (IOException ex) {
            throw new BadRequestException("Could not inspect the uploaded workbook");
        }
    }

    private void validateHeaders(Sheet sheet, DataFormatter formatter) {
        Row header = sheet.getRow(0);
        if (header == null) {
            throw new BadRequestException("Results worksheet is missing its header row");
        }
        for (int index = 0; index < EXPECTED_HEADERS.size(); index++) {
            String actual = formattedValue(header, index, formatter).trim();
            if (!EXPECTED_HEADERS.get(index).equalsIgnoreCase(actual)) {
                throw new BadRequestException(
                        "Results worksheet must contain the columns: Registration Number, Marks");
            }
        }
    }

    private ParsedMarks parseMarks(String value) {
        if (value.isBlank()) {
            return new ParsedMarks(null, null);
        }
        try {
            return new ParsedMarks(new BigDecimal(value), null);
        } catch (NumberFormatException ex) {
            return new ParsedMarks(null, "Marks must be numeric");
        }
    }

    private boolean isEmpty(Row row, DataFormatter formatter) {
        return row == null
                || formattedValue(row, 0, formatter).isBlank()
                && formattedValue(row, 1, formatter).isBlank();
    }

    private String formattedValue(Row row, int cellIndex, DataFormatter formatter) {
        Cell cell = row.getCell(cellIndex, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        return cell == null ? "" : formatter.formatCellValue(cell);
    }

    private record ParsedMarks(BigDecimal value, String error) {
    }

    public record ParsedResultRow(
            int excelRowNumber, String registrationNumber, BigDecimal marks, String marksError) {
    }
}
