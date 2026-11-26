package com.bixww.xcommon.converter;

import cn.hutool.core.collection.CollectionUtil;
import org.springframework.core.convert.converter.Converter;

import java.util.List;

public class ListToStringConverter implements Converter<List<String>,String> {

    @Override
    public String convert(List<String> strings) {
        if(CollectionUtil.isNotEmpty(strings)){
            return CollectionUtil.join(strings,";");
        }
        return null;
    }
}
