package com.bixww.forecast.api.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bixww.forecast.api.dao.SsFcstPRDao;
import com.bixww.forecast.api.dto.PRMatrixDTO;
import com.bixww.forecast.api.dto.SsFcstPRDTO;
import com.bixww.forecast.api.mapper.SsFcstPRMapper;
import com.bixww.forecast.api.model.SsFcstPR;
import com.bixww.forecast.api.service.SsFcstPRService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 降雨径流关系表;(ss_fcst_p_r)表服务接口实现类
 * @date : 2025-9-1
 */
@Service
public class SsFcstPRServiceImpl implements SsFcstPRService {
    @Autowired
    private SsFcstPRMapper mapper;
    @Autowired
    private SsFcstPRDao dao;

    @Override
    @Transactional
    public int insertBatch(String objectsId, List<SsFcstPR> list) {
        mapper.delete(new QueryWrapper<SsFcstPR>().eq("objects_id", objectsId));
        int result =dao.insertBatch(list);
        return result;
    }

    @Override
    public List<SsFcstPR> list(String objectsId) {
        return mapper.selectList(new QueryWrapper<SsFcstPR>().eq("objects_id", objectsId));
    }
    @Override
    public PRMatrixDTO getMatrix(String objectsId) {
        List<SsFcstPR> list = mapper.selectList(new QueryWrapper<SsFcstPR>().eq("objects_id", objectsId));

        // 1️⃣ 提取 pa 列表（动态或默认）
        List<Double> paList = list.stream()
                .map(SsFcstPR::getPa)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        if (paList.isEmpty()) {
            // 默认给几个标准列头（根据业务调整）
            paList = Arrays.asList(10d, 20d, 30d, 40d, 50d);
        }

        // 2️⃣ 构建列头
        List<String> columns = new ArrayList<>();
        columns.add("P");
        paList.forEach(pa -> columns.add("Pa=" + pa));

        // 3️⃣ 构建数据
        Map<Double, Map<Double, Double>> grouped = new TreeMap<>();
        for (SsFcstPR item : list) {
            grouped.computeIfAbsent(item.getP(), k -> new HashMap<>())
                    .put(item.getPa(), item.getR());
        }

        List<Map<String, Object>> rows = new ArrayList<>();

        if (grouped.isEmpty()) {
            // 空表：仍返回表头和一行空数据
            Map<String, Object> emptyRow = new LinkedHashMap<>();
            emptyRow.put("P", 0);
            paList.forEach(pa -> emptyRow.put("Pa=" + pa, 0));
            rows.add(emptyRow);
        } else {
            for (Map.Entry<Double, Map<Double, Double>> entry : grouped.entrySet()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("P", entry.getKey());
                for (Double pa : paList) {
                    row.put("Pa=" + pa, entry.getValue().getOrDefault(pa, 0.0));
                }
                rows.add(row);
            }
        }

        // 4️⃣ 返回结果
        PRMatrixDTO dto = new PRMatrixDTO();
        dto.setColumns(columns);
        dto.setData(rows);

        return dto;
    }

    /**
     * 通过ID查询单条数据 
     *
     * @param id 主键
     * @return 实例对象
     */
    public SsFcstPRDTO getById(int id) {
         SsFcstPR poRow = mapper.selectById(id);
         SsFcstPRDTO dtoRow = BeanUtil.copyProperties(poRow,SsFcstPRDTO.class);
         BeanUtil.copyProperties(poRow,dtoRow,true);
         return dtoRow;
     }    

    
    /** 
     * 新增数据
     *
     * @param ssFcstPR 实例对象
     * @return 实例对象
     */
    public SsFcstPRDTO save(SsFcstPRDTO ssFcstPR){
        SsFcstPR poRow = BeanUtil.copyProperties(ssFcstPR,SsFcstPR.class);
        mapper.insert(poRow);
        SsFcstPRDTO dtoRow = BeanUtil.copyProperties(ssFcstPR,SsFcstPRDTO.class);
        return dtoRow;
    }
    
    /** 
     * 更新数据
     *
     * @param ssFcstPR 实例对象
     * @return 实例对象
     */
    public SsFcstPRDTO update(SsFcstPRDTO ssFcstPR){
        SsFcstPR poRow = BeanUtil.copyProperties(ssFcstPR,SsFcstPR.class);
        mapper.updateById(poRow);
        SsFcstPRDTO dtoRow = BeanUtil.copyProperties(ssFcstPR,SsFcstPRDTO.class);
        return dtoRow;
    }
    
    /** 
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 是否成功
     */
    public Integer deleteById(int id){
        int total = mapper.deleteById(id);
        return total ;
    }
}