package com.bixww.xcommon.util;

import cn.hutool.core.io.FileUtil;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

public class FileUtils extends FileUtil {

    public String urlEncoder(String name) throws UnsupportedEncodingException {
        return URLEncoder.encode(name, "UTF-8").replaceAll("\\+", "%20");
    }
}
