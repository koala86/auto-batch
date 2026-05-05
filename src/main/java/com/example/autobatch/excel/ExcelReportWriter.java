package com.example.autobatch.excel;

import com.example.autobatch.model.CustomerResult;
import com.example.autobatch.model.SqlResult;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ExcelReportWriter {
    private ExcelReportWriter() {
    }

    public static void write(File outputFile, List<CustomerResult> results) throws Exception {
        Files.createDirectories(outputFile.toPath().getParent());
        Workbook workbook = new XSSFWorkbook();
        try {
            CellStyle titleStyle = workbook.createCellStyle();
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleStyle.setFont(titleFont);

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            Set<String> usedSheetNames = new HashSet<String>();
            for (CustomerResult result : results) {
                Sheet sheet = workbook.createSheet(uniqueSheetName(result.getCustomerCode(), usedSheetNames));
                writeCustomer(sheet, result, titleStyle, headerStyle);
            }

            FileOutputStream out = new FileOutputStream(outputFile);
            try {
                workbook.write(out);
            } finally {
                out.close();
            }
        } finally {
            workbook.close();
        }
    }

    private static void writeCustomer(Sheet sheet, CustomerResult result, CellStyle titleStyle, CellStyle headerStyle) {
        Row beforeTitle = row(sheet, 1);
        cell(beforeTitle, 0).setCellValue("実行前");
        cell(beforeTitle, 0).setCellStyle(titleStyle);

        int rowIndex = 3;
        rowIndex = writeResults(sheet, rowIndex, result.getBeforeResults(), headerStyle);
        rowIndex++;

        Row afterTitle = row(sheet, rowIndex++);
        cell(afterTitle, 0).setCellValue("実行後");
        cell(afterTitle, 0).setCellStyle(titleStyle);
        rowIndex++;
        writeResults(sheet, rowIndex, result.getAfterResults(), headerStyle);

        if (!result.isSuccess()) {
            Row errorTitle = row(sheet, Math.max(sheet.getLastRowNum() + 2, rowIndex + 1));
            cell(errorTitle, 0).setCellValue("ERROR");
            cell(errorTitle, 0).setCellStyle(titleStyle);
            Row errorRow = row(sheet, errorTitle.getRowNum() + 1);
            cell(errorRow, 1).setCellValue(result.getErrorMessage() == null ? "Unknown error" : result.getErrorMessage());
        }

        sheet.setColumnWidth(0, 14 * 256);
        for (int i = 1; i < 20; i++) {
            sheet.setColumnWidth(i, 24 * 256);
        }
    }

    private static int writeResults(Sheet sheet, int rowIndex, List<SqlResult> results, CellStyle headerStyle) {
        for (SqlResult result : results) {
            Row nameRow = row(sheet, rowIndex++);
            cell(nameRow, 1).setCellValue(result.getName());
            cell(nameRow, 1).setCellStyle(headerStyle);

            if (result.hasResultSet()) {
                Row header = row(sheet, rowIndex++);
                for (int i = 0; i < result.getColumns().size(); i++) {
                    Cell c = cell(header, i + 1);
                    c.setCellValue(result.getColumns().get(i));
                    c.setCellStyle(headerStyle);
                }
                for (List<String> dataRow : result.getRows()) {
                    Row row = row(sheet, rowIndex++);
                    for (int i = 0; i < dataRow.size(); i++) {
                        cell(row, i + 1).setCellValue(dataRow.get(i));
                    }
                }
                if (result.getRows().isEmpty()) {
                    Row row = row(sheet, rowIndex++);
                    cell(row, 1).setCellValue("(no rows)");
                }
            } else {
                Row row = row(sheet, rowIndex++);
                cell(row, 1).setCellValue("updateCount");
                cell(row, 2).setCellValue(result.getUpdateCount() == null ? -1 : result.getUpdateCount());
            }
            rowIndex++;
        }
        return rowIndex;
    }

    private static Row row(Sheet sheet, int rowIndex) {
        Row row = sheet.getRow(rowIndex);
        return row == null ? sheet.createRow(rowIndex) : row;
    }

    private static Cell cell(Row row, int columnIndex) {
        Cell cell = row.getCell(columnIndex);
        return cell == null ? row.createCell(columnIndex) : cell;
    }

    private static String uniqueSheetName(String source, Set<String> used) {
        String base = source.replaceAll("[\\\\/\\?\\*\\[\\]:]", "_");
        if (base.trim().isEmpty()) {
            base = "sheet";
        }
        if (base.length() > 31) {
            base = base.substring(0, 31);
        }
        String candidate = base;
        int index = 1;
        while (used.contains(candidate)) {
            String suffix = "_" + index++;
            int maxBaseLength = 31 - suffix.length();
            candidate = base.substring(0, Math.min(base.length(), maxBaseLength)) + suffix;
        }
        used.add(candidate);
        return candidate;
    }
}
