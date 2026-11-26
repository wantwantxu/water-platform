package com.bixww.forecast.api.utils;

import com.bixww.forecast.api.model.SsFcstPR;
import org.apache.poi.ss.usermodel.*;
import java.io.InputStream;
import java.util.*;

public class FcstPRExcelImportUtil {
    public static List<SsFcstPR> parsePRSheet(InputStream input, String objectsId) throws Exception {
        List<SsFcstPR> result = new ArrayList<>();
        Workbook workbook = WorkbookFactory.create(input);
        Sheet sheet = workbook.getSheetAt(0);

        // 第一行：列头，如 "P", "Pa=10.0", "Pa=20.0", ...
        Row header = sheet.getRow(0);
        if (header == null) throw new RuntimeException("Excel 表头为空");

        // 提取所有 Pa 值（从第2列开始）
        List<Double> paList = new ArrayList<>();
        for (int i = 1; i < header.getLastCellNum(); i++) {
            String text = header.getCell(i).getStringCellValue();
            if (text != null && text.startsWith("Pa=")) {
                paList.add(Double.parseDouble(text.replace("Pa=", "")));
            }
        }

        // 遍历数据行
        for (int r = 1; r <= sheet.getLastRowNum(); r++) {
            Row row = sheet.getRow(r);
            if (row == null) continue;

            Cell pCell = row.getCell(0);
            if (pCell == null) continue;
            Double p = getNumericValue(pCell);
            if (p == null) continue;

            for (int j = 1; j < paList.size() + 1; j++) {
                Cell rCell = row.getCell(j);
                Double rVal = getNumericValue(rCell);
                if (rVal == null) continue;

                SsFcstPR record = new SsFcstPR();
                record.setObjectsId(objectsId);
                record.setPa(paList.get(j - 1));
                record.setP(p);
                record.setR(rVal);
                result.add(record);
            }
        }
        workbook.close();
        return result;
    }

    private static Double getNumericValue(Cell cell) {
        if (cell == null) return null;
        switch (cell.getCellTypeEnum()) {
            case NUMERIC:
                return cell.getNumericCellValue();
            case STRING:
                try {
                    return Double.parseDouble(cell.getStringCellValue());
                } catch (Exception e) {
                    return null;
                }
            default:
                return null;
        }
    }
}
