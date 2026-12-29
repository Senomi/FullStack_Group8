package com.university.sfis.result.upload.excel;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

@Component
public class ExcelTemplateGenerator {

    public byte[] generate() {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Sheet instructions = workbook.createSheet("Instructions");
            instructions.createRow(0).createCell(0)
                    .setCellValue("Enter one registered student and their marks per row.");
            instructions.createRow(1).createCell(0)
                    .setCellValue("Keep registration numbers as text; marks must be numeric.");
            instructions.createRow(3).createCell(0).setCellValue("Example");
            Row exampleHeader = instructions.createRow(4);
            exampleHeader.createCell(0).setCellValue("Registration Number");
            exampleHeader.createCell(1).setCellValue("Marks");
            Row example = instructions.createRow(5);
            example.createCell(0).setCellValue("SC/2023/001");
            example.createCell(1).setCellValue(85);
            instructions.setColumnWidth(0, 32 * 256);
            instructions.setColumnWidth(1, 16 * 256);

            Sheet results = workbook.createSheet("Results");
            Row header = results.createRow(0);
            header.createCell(0).setCellValue("Registration Number");
            header.createCell(1).setCellValue("Marks");
            CellStyle textStyle = workbook.createCellStyle();
            CreationHelper helper = workbook.getCreationHelper();
            textStyle.setDataFormat(helper.createDataFormat().getFormat("@"));
            results.setDefaultColumnStyle(0, textStyle);
            results.setColumnWidth(0, 32 * 256);
            results.setColumnWidth(1, 16 * 256);
            results.createFreezePane(0, 1);

            workbook.write(output);
            return output.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Could not generate the result upload template", ex);
        }
    }
}
