package com.bixww.ss.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bixww.auth.core.context.DataScopeContext;
import com.bixww.ss.convert.SsMessageConfigConvert;
import com.bixww.ss.dao.SsMessageConfigDao;
import com.bixww.ss.dto.SsMessageConfigDto;
import com.bixww.ss.mapper.SsMessageConfigMapper;
import com.bixww.ss.model.SsMessageConfig;
import com.bixww.ss.query.SsMessageQuery;
import com.bixww.ss.query.SsQuery;
import com.bixww.ss.service.SsMessageConfigService;
import com.bixww.xcommon.util.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SsMessageConfigServiceImpl implements SsMessageConfigService {

    @Autowired
    private SsMessageConfigMapper mapper;
    @Autowired
    private SsMessageConfigDao dao;


    @Override
    public List<SsMessageConfigDto> list(SsMessageQuery query) {

        List<SsMessageConfigDto> list = dao.list(query);

        if (list.size() > 0) {
            for (SsMessageConfigDto ssMessageConfigDto : list) {

                // 数据不为空
                if (StringUtils.isNotBlank(ssMessageConfigDto.getReceiptPerson())){
                    String receiptPerson = ssMessageConfigDto.getReceiptPerson();
                    // 包含","说明有多个人员名称
                    if (receiptPerson.contains(",")){
                        List<String> receiptPersonList = Arrays.stream(receiptPerson.split(","))
                                .collect(Collectors.toList());
                        ssMessageConfigDto.setPushPersonnelList(receiptPersonList);
                    }else {
                        List<String> receiptPersonList = new ArrayList<>();
                        receiptPersonList.add(receiptPerson);
                        ssMessageConfigDto.setPushPersonnelList(receiptPersonList);
                    }
                }else {

                    List<String> receiptPersonList = new ArrayList<>();
                    ssMessageConfigDto.setPushPersonnelList(receiptPersonList);
                }
            }
        }

        return list;
    }

    @Override
    public int deleteMultiple(ArrayList<String> idList) {
        if (idList == null || idList.isEmpty()) {
            return 0;
        }
        List<SsMessageConfig> allowed = mapper.selectList(scopedQuery().in("id", idList));
        if (allowed.isEmpty()) {
            return 0;
        }
        return mapper.deleteBatchIds(allowed.stream().map(SsMessageConfig::getId).collect(Collectors.toList()));
    }

    @Override
    public int deleteByID(SsQuery query) {
        if (query == null || query.getId() == null) {
            return 0;
        }
        List<SsMessageConfig> allowed = mapper.selectList(scopedQuery().eq("id", query.getId()));
        return allowed.isEmpty() ? 0 : mapper.deleteById(query.getId());
    }

    @Override
    public int update(SsMessageConfigDto ssMessageConfigDto) {
        if (ssMessageConfigDto == null || ssMessageConfigDto.getId() == null
                || !canAccessStation(ssMessageConfigDto.getStcd())) {
            return 0;
        }
        List<SsMessageConfig> existing = mapper.selectList(scopedQuery().eq("id", ssMessageConfigDto.getId()));
        if (existing.isEmpty()) {
            return 0;
        }
        Integer count = dao.count(ssMessageConfigDto);
        if (count > 0){
            return 0;
        }
        return mapper.updateById(SsMessageConfigConvert.INSTANCE.convert(ssMessageConfigDto));
    }

    @Override
    public int insert(SsMessageConfigDto ssMessageConfigDto) {
        if (ssMessageConfigDto == null || !canAccessStation(ssMessageConfigDto.getStcd())) {
            return 0;
        }
        String stcd = ssMessageConfigDto.getStcd();
        Integer count = dao.count(ssMessageConfigDto);
        if (count > 0){
            return 0;
        }
        if ("all".equals(ssMessageConfigDto.getStcd())){
            // 新增全部站点中查询该报警类型下有没有其他指点站点
            ssMessageConfigDto.setStcd("");
            Integer countByStcd = dao.count(ssMessageConfigDto);
            if (countByStcd > 0){
                return -1;
            }else {
                ssMessageConfigDto.setStcd("all");
            }
        }else {
            ssMessageConfigDto.setStcd("all");
            Integer countByAll = dao.count(ssMessageConfigDto);
            if (countByAll > 0){
                return -2;
            }else {
                ssMessageConfigDto.setStcd(stcd);
            }
        }

        // if (ssMessageConfigDto.getMsgType().equals("all")){
        List<SsMessageConfig> list = new ArrayList<>();
        // if (ssMessageConfigDto.getMsgTypeList().size() > 0){
        //     if (CollectionUtils.isNotEmpty(ssMessageConfigDto.getMsgTypeList())){
        //         List<String> msgTypeList = ssMessageConfigDto.getMsgTypeList();
        //         for (String s: msgTypeList){
        //             ssMessageConfigDto.setMsgType(s);
        //             Integer countByMsgType = dao.count(ssMessageConfigDto);
        //             // 报警类型选择全部时，查询数据库有没有已经存在了的，如果有则跳过
        //             if (countByMsgType >0 ){
        //                 continue;
        //             }
        //             list.add(new SsMessageConfig(s,ssMessageConfigDto.getStcd(),
        //                     ssMessageConfigDto.getSendType(),
        //                     ssMessageConfigDto.getReceiptPerson(),
        //                     ssMessageConfigDto.getContactWay()));
        //         }
        //         return dao.insertAll(list);
        //     }
        // }else {
        Integer Quantity = dao.selectReceiptPerson(ssMessageConfigDto);
        if (Quantity > 0) {
            return 0;
        }
        list.add(new SsMessageConfig(null,
                ssMessageConfigDto.getInside(),
                ssMessageConfigDto.getStcd(),
                ssMessageConfigDto.getSendType(),
                ssMessageConfigDto.getReceiptPerson(),
                ssMessageConfigDto.getContactWay()));
            // }
        // }
        return mapper.insert(SsMessageConfigConvert.INSTANCE.convert(ssMessageConfigDto));
    }

    @Override
    public Integer insertAll(SsMessageConfigDto ssMessageConfigDto) {
        List<String> stcdList = ssMessageConfigDto.getStcdList();
        List<SsMessageConfig> list = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(stcdList)){
            for (String s: stcdList){
                if (!canAccessStation(s)) {
                    continue;
                }
                ssMessageConfigDto.setStcd(s);
                Integer count = dao.count(ssMessageConfigDto);
                // 判断如果已经存在该站点信息则跳过
                if (count>0){
                    continue;
                }
                list.add(new SsMessageConfig(ssMessageConfigDto.getMsgType(),s,ssMessageConfigDto.getSendType(),ssMessageConfigDto.getReceiptPerson(),ssMessageConfigDto.getContactWay(),ssMessageConfigDto.getInside()));
            }
            if (!list.isEmpty()) {
                return dao.insertAll(list);
            }
            return 0;
        }
        return 0;
    }


    @Override
    public List<String> selectNameList(SsMessageConfigDto ssMessageConfigDto) {
        List<SsMessageConfigDto> SsMessageConfigDtoList = dao.selectNameList(ssMessageConfigDto);

        List<String> list = new ArrayList<>();
        for (SsMessageConfigDto data : SsMessageConfigDtoList) {
            String receiptPerson = data.getReceiptPerson();
            list.add(receiptPerson);
        }

        return list;
    }

    private QueryWrapper<SsMessageConfig> scopedQuery() {
        QueryWrapper<SsMessageConfig> query = new QueryWrapper<>();
        if (!DataScopeContext.isSuperAdmin()) {
            Set<String> allowed = DataScopeContext.getAllowedStcds();
            if (allowed == null) {
                if (RequestContextHolder.getRequestAttributes() != null) {
                    query.apply("1 = 0");
                }
            } else if (allowed.isEmpty()) {
                query.apply("1 = 0");
            } else {
                query.in("stcd", allowed);
            }
        }
        return query;
    }

    private boolean canAccessStation(String stcd) {
        if (DataScopeContext.isSuperAdmin()) {
            return true;
        }
        Set<String> allowed = DataScopeContext.getAllowedStcds();
        if (allowed == null) {
            return RequestContextHolder.getRequestAttributes() == null;
        }
        return !allowed.isEmpty() && allowed.contains(stcd);
    }
}
