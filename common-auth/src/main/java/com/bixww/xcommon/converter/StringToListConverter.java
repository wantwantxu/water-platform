package com.bixww.xcommon.converter;

import cn.hutool.core.util.StrUtil;
import org.springframework.core.convert.converter.Converter;

import java.util.ArrayList;
import java.util.List;

public class StringToListConverter implements Converter<String, List<String>> {

    @Override
    public List<String> convert(String s) {
        List<String> list = new ArrayList<>();
        if (StrUtil.indexOf(s, ',') >= 0) {
            List<String> splits = StrUtil.split(s, ",");
            return splits;
        }else{
            list.add(s);
        }
        return list;
    }
}
