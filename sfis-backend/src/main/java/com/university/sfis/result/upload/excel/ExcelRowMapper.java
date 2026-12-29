package com.university.sfis.result.upload.excel;

import com.university.sfis.result.upload.entity.ResultUpload;
import com.university.sfis.result.upload.entity.ResultUploadRow;
import lombok.experimental.UtilityClass;

@UtilityClass
public class ExcelRowMapper {

    public static ResultUploadRow toEntity(
            ExcelResultReader.ParsedResultRow parsedRow, ResultUpload upload) {
        ResultUploadRow row = new ResultUploadRow();
        row.setUpload(upload);
        row.setExcelRowNumber(parsedRow.excelRowNumber());
        row.setRegistrationNumber(parsedRow.registrationNumber());
        row.setMarks(parsedRow.marks());
        row.setMarksError(parsedRow.marksError());
        return row;
    }
}
