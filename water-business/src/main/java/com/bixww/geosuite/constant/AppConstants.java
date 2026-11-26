package com.bixww.geosuite.constant;

public class AppConstants {

    public static final String NC_DATA_TYPE_TIFF = "TIF";
    public static final String NC_DATA_TYPE_PNG = "PNG";

    // 颜色常量（用于等值面渲染）
//    public static final String COLOR_WHITE = "#FFFFFF";
//    public static final String COLOR_GREEN = "#A9F18D";
//    public static final String COLOR_BLUE  = "#61B8FF";

    // 文件路径常量
//    public static final String OUTPUT_DIR = "output/images/";
//    public static final String TEMP_DIR   = System.getProperty("java.io.tmpdir");

    // 时间格式
//    public static final String DATE_PATTERN = "yyyyMMddHHmmss";

    // 禁止实例化
    private AppConstants() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
