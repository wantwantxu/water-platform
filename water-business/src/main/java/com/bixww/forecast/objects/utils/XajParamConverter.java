package com.bixww.forecast.objects.utils;

import com.bixww.forecast.objects.dto.XajParamDTO;
import com.bixww.forecast.objects.model.SsFcstPlanParams;
import com.bixww.xcommon.util.NumberUtils;
import com.bixww.xcommon.util.StringUtils;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class XajParamConverter {

    public static XajParamDTO toDto(List<SsFcstPlanParams> paramsList) {
        Map<String, SsFcstPlanParams> map = paramsList.stream()
                .collect(Collectors.toMap(SsFcstPlanParams::getParamsName, Function.identity(), (a, b) -> a));

        XajParamDTO dto = new XajParamDTO();
        dto.setK(get(map, "K"));
        dto.setWUM(get(map, "WUM"));
        dto.setWLM(get(map, "WLM"));
        dto.setC(get(map, "C"));
        dto.setWM(get(map, "WM"));
        dto.setB(get(map, "B"));
        dto.setIMP(get(map, "IMP"));
        dto.setSM(get(map, "SM"));
        dto.setEX(get(map, "EX"));
        dto.setKSS(get(map, "KSS"));
        dto.setKKSS(get(map, "KKSS"));
        dto.setKKG(get(map, "KKG"));
        dto.setCR(get(map, "CR"));
        dto.setL(get(map, "L"));
        dto.setXE(get(map, "XE"));
        dto.setKE(get(map, "KE"));

        dto.setComments(paramsList.stream()
                .map(SsFcstPlanParams::getComments)
                .filter(Objects::nonNull)
                .collect(Collectors.joining("; ")));

        return dto;
    }

    private static Double get(Map<String, SsFcstPlanParams> map, String key) {
        SsFcstPlanParams p = map.get(key);
        return p != null ? NumberUtils.parseDouble(p.getParamsValue()) : null;
    }
}
