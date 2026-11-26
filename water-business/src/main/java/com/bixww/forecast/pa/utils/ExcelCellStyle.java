package com.bixww.forecast.pa.utils;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFFont;

public class ExcelCellStyle {
    /**
     * 创建标题样式
     * @param wb
     * @return
     */
    public static XSSFCellStyle createTitleCellStyle(SXSSFWorkbook wb) {
        XSSFCellStyle cellStyle = wb.getXSSFWorkbook().createCellStyle();
        //SXSSFCellStyle cellStyle = wb.createCellStyle();
        cellStyle.setAlignment(HorizontalAlignment.CENTER);//水平居中
        cellStyle.setVerticalAlignment(VerticalAlignment.CENTER);//垂直对齐
        //cellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
       // cellStyle.setFillForegroundColor(IndexedColors.GREY_40_PERCENT.getIndex());//背景颜色

        XSSFFont headerFont1 = (XSSFFont) wb.createFont(); // 创建字体样式
      //  headerFont1.setBold(true); //字体加粗
       // headerFont1.setFontName("黑体"); // 设置字体类型
        headerFont1.setFontHeightInPoints((short) 15); // 设置字体大小
        cellStyle.setFont(headerFont1); // 为标题样式设置字体样式
        return cellStyle;
    }

    /**
     * 创建表头样式
     * @param wb
     * @return
     */
    public static XSSFCellStyle createHeadCellStyle(SXSSFWorkbook wb) {
        //XSSFCellStyle cellStyle = wb.createCellStyle();
        XSSFCellStyle cellStyle = wb.getXSSFWorkbook().createCellStyle();
        cellStyle.setWrapText(true);// 设置自动换行
       // cellStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());//背景颜色
       // cellStyle.setAlignment(HorizontalAlignment.CENTER); //水平居中
       // cellStyle.setVerticalAlignment(VerticalAlignment.CENTER); //垂直对齐
      //  cellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
      //  cellStyle.setBottomBorderColor(IndexedColors.BLACK.index);
      //  cellStyle.setBorderBottom(BorderStyle.THIN); //下边框
      //  cellStyle.setBorderLeft(BorderStyle.THIN); //左边框
       // cellStyle.setBorderRight(BorderStyle.THIN); //右边框
       // cellStyle.setBorderTop(BorderStyle.THIN); //上边框
        //XSSFFont headerFont = (XSSFFont) wb.createFont(); // 创建字体样式
       // headerFont.setBold(true); //字体加粗
      //  headerFont.setFontName("黑体"); // 设置字体类型
       // headerFont.setFontHeightInPoints((short) 12); // 设置字体大小
       // cellStyle.setFont(headerFont); // 为标题样式设置字体样式

        return cellStyle;
    }

    /**
     * 创建内容样式
     * @param wb
     * @return
     */
    public static XSSFCellStyle createContentCellStyle(SXSSFWorkbook wb) {
        //XSSFCellStyle cellStyle = wb.createCellStyle();
        XSSFCellStyle cellStyle = wb.getXSSFWorkbook().createCellStyle();
        cellStyle.setVerticalAlignment(VerticalAlignment.CENTER);// 垂直居中
        cellStyle.setAlignment(HorizontalAlignment.CENTER);// 水平居中
        cellStyle.setWrapText(true);// 设置自动换行
        cellStyle.setBorderBottom(BorderStyle.THIN); //下边框
        cellStyle.setBorderLeft(BorderStyle.THIN); //左边框
        cellStyle.setBorderRight(BorderStyle.THIN); //右边框
        cellStyle.setBorderTop(BorderStyle.THIN); //上边框
        // 生成12号字体
       // XSSFFont font = wb.createFont();
        //font.setColor((short)8);
       // font.setFontHeightInPoints((short) 12);
       // cellStyle.setFont(font);
        return cellStyle;
    }
}
