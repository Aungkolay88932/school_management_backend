package org.example.school_management_backend.service;

import org.apache.poi.ss.usermodel.*;
import org.example.school_management_backend.excel.DTO.ExcelPreviewDTO;
import org.example.school_management_backend.excel.ExcelImportStrategy;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class ExcelValidationService {
    private static final Pattern DATE_PATTERN = Pattern.compile("^\\d{1,2}-\\d{1,2}-\\d{4}$");
    /**
     * 通用的 Excel 校验方法，传入文件和对应的业务策略
     */
    public String validateTemplate(MultipartFile file, ExcelImportStrategy strategy) {
        String fileName = file.getOriginalFilename();
        if (fileName == null || !fileName.endsWith(".xlsx")) {
            return "only .xlsx files are allowed";
        }

        List<String> expectedHeaders = strategy.getExpectedHeaders();
        int baseSize = expectedHeaders.size();


        // 自动管理资源
        try (InputStream is = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(is)) {

            if (workbook.getNumberOfSheets() == 0) {
                return "Excel sheet not found";
            }
            Sheet sheet = workbook.getSheetAt(0);

            // 1. 校验表头结构是否存在
            Row headerRow = sheet.getRow(0);
            if (headerRow == null || headerRow.getLastCellNum() < baseSize) {
                return "Invalid template. Expected at least " + baseSize + " columns.";
            }

            DataFormatter formatter = new DataFormatter();
            int totalColumns= headerRow.getLastCellNum();


            // 2. 动态校验表头文字是否匹配
            for (int i = 0; i < baseSize; i++) {
                Cell cell = headerRow.getCell(i);
                String cellValue = (cell == null) ? "" : formatter.formatCellValue(cell).trim();
                if (!expectedHeaders.get(i).equalsIgnoreCase(cellValue)) {
                    return "Invalid template. Please use the official " + strategy.getBusinessName() + " template.";
                }
            }

            // 3. 校验是否有数据行
            if (sheet.getLastRowNum() < 1) {
                return "No records found. Please add at least one row.";
            }

            // 4. 循环校验每一行数据
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);

                // 过滤掉伪空行
                if (row == null || isRowEmpty(row, headerRow.getLastCellNum(), formatter)) {
                    continue;
                }

                //5. 动态校验每一列是否必填
                for (int j = 0; j < baseSize; j++) {
                    Cell cell = row.getCell(j);
                    String cellValue = formatter.formatCellValue(cell).trim();
                    if (cellValue.isEmpty()) {
                        return "Row " + (i + 1) + ": " + expectedHeaders.get(j) + " is required.";
                    }
                }
                for(int j= baseSize;j <totalColumns;j++){
                    Cell cell=row.getCell(j);
                    String cellValue = (cell == null)? "" : formatter.formatCellValue(cell).trim().toLowerCase();

                    String dateHeader = formatter.formatCellValue(headerRow.getCell(j)).trim();
                    if(cellValue.isEmpty()){
                        return "Row"+(i +1 )+"["+dateHeader+"]:Invalid value'"+cellValue+"'.only 'present','absent','1','0' are allowed.";
                    }
                }
            }

            return "VALID";

        } catch (Exception e) {
            return "Excel validation failed: " + e.getMessage();
        }
    }
    public ExcelPreviewDTO parseForPreview(MultipartFile file, ExcelImportStrategy strategy) throws Exception {
        ExcelPreviewDTO previewDTO = new ExcelPreviewDTO();
        List<String> headers = strategy.getExpectedHeaders();
        previewDTO.setHeaders(headers);

        List<List<String>> rows = new ArrayList<>();
        DataFormatter formatter = new DataFormatter();

        try (InputStream is = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            int maxColumns = headers.size();

            // 从第 1 行（数据行）开始读取
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || isRowEmpty(row, maxColumns, formatter)) {
                    continue;
                }

                List<String> rowData = new ArrayList<>();
                for (int j = 0; j < maxColumns; j++) {
                    Cell cell = row.getCell(j);
                    String cellValue = (cell == null) ? "" : formatter.formatCellValue(cell).trim();
                    rowData.add(cellValue);
                }
                rows.add(rowData);
            }
        }
        previewDTO.setRows(rows);
        return previewDTO;
    }



    private boolean isRowEmpty(Row row, int maxColumns, DataFormatter formatter) {
        for (int c = 0; c < maxColumns; c++) {
            Cell cell = row.getCell(c);
            if (cell != null && !formatter.formatCellValue(cell).trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }
}