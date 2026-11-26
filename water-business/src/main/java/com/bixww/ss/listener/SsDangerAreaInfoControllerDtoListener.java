package com.bixww.ss.listener;

import cn.hutool.json.JSONUtil;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SsDangerAreaInfoControllerDtoListener extends AnalysisEventListener {

    //自定义用于暂时存储data
    private List<Object> datas = new ArrayList<>();
    //导入表头
    private String importHeads = "";

    @Override
    public void invoke(Object o, AnalysisContext analysisContext) {

        System.out.println("读取到"+o);
        Integer currentRowNum = analysisContext.getCurrentRowNum();
        //获取导入表头，默认第一行为表头
        if(currentRowNum == 0){
            try {
                Map<String, Object> m = objToMap(o);
                for (Object v : m.values()) {
                    System.out.println(v);
                    System.out.println(m.values());
                    importHeads += String.valueOf(v).trim() + ",";
                }
                System.out.println(importHeads);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }else{
            JSONUtil.toJsonStr(o);
            datas.add(o);
            System.out.println("data:"+datas);
        }

    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {

    }

    //Object转换为Map
    public Map<String, Object> objToMap(Object obj) throws Exception {
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        Field[] fields = obj.getClass().getDeclaredFields();
        for(Field field : fields){
            field.setAccessible(true);
            map.put(field.getName(), field.get(obj));
        }
        return map;
    }
}
