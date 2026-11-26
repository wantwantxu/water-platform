package com.bixww.utils;

public class ConvertUtil {
    public ConvertUtil() {
    }

    public static String convertCharToHex(char aChar) {
        return Integer.toHexString(aChar);
    }

    public static String convertStringToHex(String str) {
        char[] chars = str.toCharArray();
        StringBuilder hex = new StringBuilder();
        char[] var3 = chars;
        int var4 = chars.length;

        for(int var5 = 0; var5 < var4; ++var5) {
            char aChar = var3[var5];
            hex.append(Integer.toHexString(aChar));
        }

        return hex.toString();
    }

    public static String convertHexToString(String hex) {
        StringBuilder sb = new StringBuilder();
        char[] chars = hex.toCharArray();

        for(int i = 0; i < chars.length - 1; i += 2) {
            String output = new String(chars, i, 2);
            int decimal = Integer.parseInt(output, 16);
            sb.append((char)decimal);
        }

        return sb.toString();
    }
}
