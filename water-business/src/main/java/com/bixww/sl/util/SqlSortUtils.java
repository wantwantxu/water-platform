package com.bixww.sl.util;

import java.util.Locale;

public final class SqlSortUtils {

    private SqlSortUtils() {
    }

    public static String normalizeColumn(String value, String... allowedColumns) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        for (String allowedColumn : allowedColumns) {
            if (allowedColumn.equals(normalized)) {
                return allowedColumn;
            }
        }
        return null;
    }

    public static String normalizeDirection(String value) {
        if (value == null) {
            return "ASC";
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        return "ASC".equals(normalized) || "DESC".equals(normalized) ? normalized : "ASC";
    }
}
