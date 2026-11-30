package com.bixww.ss.service.impl;

import com.bixww.ss.convert.SsMessagePersonConvert;
import com.bixww.ss.dao.SsMessagePersonDao;
import com.bixww.ss.dto.SsMessagePersonDto;
import com.bixww.ss.mapper.SsMessagePersonMapper;
import com.bixww.ss.query.SsQuery;
import com.bixww.ss.service.SsMessagePersonService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SsMessagePersonServiceImpl implements SsMessagePersonService {

    @Autowired
    private SsMessagePersonMapper mapper;
    @Autowired
    private SsMessagePersonDao dao;

    @Override
    public List<SsMessagePersonDto> list(SsQuery query) {
        return SsMessagePersonConvert.INSTANCE.convert(mapper.list(query));
    }

    @Override
    public int deleteMultiple(ArrayList<String> idList) {
        return mapper.deleteMultiple(idList);
    }

    @Override
    public int deleteByID(SsQuery query) {
        return mapper.deleteById(query.getId());
    }

    @Override
    public int update(SsMessagePersonDto ssMessagePersonDto) {
        return mapper.updateById(SsMessagePersonConvert.INSTANCE.convert(ssMessagePersonDto));
    }

    @Override
    public int insert(SsMessagePersonDto ssMessagePersonDto) {
        return mapper.insert(SsMessagePersonConvert.INSTANCE.convert(ssMessagePersonDto));
    }

    @Override
    @Transactional
    public int batchTagging(SsMessagePersonDto ssMessagePersonDto) {
        List<Integer> ids = ssMessagePersonDto == null ? null : ssMessagePersonDto.getIds();
        if (ssMessagePersonDto == null || ids == null || ids.isEmpty()
                || StringUtils.isBlank(ssMessagePersonDto.getTagIds())) {
            return 0;
        }
        int i = 0;
        for (Integer id : ids) {
            SsMessagePersonDto dto = new SsMessagePersonDto();
            dto.setId(id);
            String tag = dao.tag(id);
            if (StringUtils.isNoneBlank(tag)){
                tag = tag+","+ssMessagePersonDto.getTagIds();
            }else {
                tag = ssMessagePersonDto.getTagIds();
            }
            dto.setTagIds(tag);
            i += mapper.updateById(SsMessagePersonConvert.INSTANCE.convert(dto));
        }
        return i;
    }

    @Override
    @Transactional
    public int batchUnTagging(SsMessagePersonDto ssMessagePersonDto) {
        List<Integer> ids = ssMessagePersonDto == null ? null : ssMessagePersonDto.getIds();
        if (ssMessagePersonDto == null || ids == null || ids.isEmpty()
                || StringUtils.isBlank(ssMessagePersonDto.getTagIds())) {
            return 0;
        }
        int i = 0;
        for (Integer id : ids) {
            SsMessagePersonDto dto = new SsMessagePersonDto();
            dto.setId(id);
            String tag = dao.tag(id);
            if (StringUtils.isNoneBlank(tag)){
                List<String> list = new ArrayList<>(Arrays.asList(tag.split(",")));
                Set<String> tagsToRemove = Arrays.stream(ssMessagePersonDto.getTagIds().split(","))
                        .map(String::trim)
                        .collect(Collectors.toSet());
                list.removeIf(tagsToRemove::contains);
                if (list.size() == 0){
                    tag = "";
                }else {
                    tag = String.join(",",list);
                }
            }
            dto.setTagIds(tag);
            i += mapper.updateById(SsMessagePersonConvert.INSTANCE.convert(dto));
        }
        return i;
    }
}
