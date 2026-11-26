package com.bixww.xcommon.util;

public class SyqUtils {

    public static int getRainGrade (Double val) {
        if (val == null) {
            return 0;
        }
        if (val > 250) {
            return 6;
        } else if (val > 100) {
            return 5;
        } else if (val > 50) {
            return 4;
        } else if (val > 25) {
            return 3;
        } else if (val > 10) {
            return 2;
        } else if (val > 0.1) {
            return 1;
        } else {
            return 0;
        }
    }
}
