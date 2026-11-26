package com.bixww.notify.notifyRule.service.impl;

import com.bixww.notify.notifyRule.dao.SsRelPersonnelTagDao;
import com.bixww.notify.notifyRule.dto.RelPersonnelAndTagDTO;
import com.bixww.notify.notifyRule.dto.TagWithPersonnelDTO;
import com.bixww.notify.notifyRule.mapper.SsRelPersonnelTagMapper;
import com.bixww.notify.notifyRule.model.SsPersonnelInfo;
import com.bixww.notify.notifyRule.model.SsRelPersonnelTag;
import com.bixww.notify.notifyRule.query.PersonnelTagQuery;
import com.bixww.notify.notifyRule.service.SsPersonnelInfoService;
import com.bixww.notify.notifyRule.service.SsRelPersonnelTagService;
import com.bixww.xcommon.util.CollectionUtils;
import com.bixww.xcommon.util.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service
public class SsRelPersonnelTagServiceImpl implements SsRelPersonnelTagService {
    @Autowired
    private SsRelPersonnelTagMapper mapper;
    @Autowired
    private SsRelPersonnelTagDao dao;
    @Autowired
    private SsPersonnelInfoService ssPersonnelInfoService;


    @Override
    public List<RelPersonnelAndTagDTO> list(PersonnelTagQuery query) {
        List<RelPersonnelAndTagDTO> list = dao.list(query);
            Map<Integer, RelPersonnelAndTagDTO> resultMap = new LinkedHashMap<>();

            for (RelPersonnelAndTagDTO item : list) {
                RelPersonnelAndTagDTO dto = resultMap.computeIfAbsent(
                        item.getId(), k -> {
                            RelPersonnelAndTagDTO copy = new RelPersonnelAndTagDTO();
                            copy.setId(item.getId());
                            copy.setWechatId(item.getWechatId());
                            copy.setWechatworkId(item.getWechatworkId());
                            copy.setFullName(item.getFullName());
                            copy.setTel(item.getTel());
                            return copy;
                        });

                if (item.getTagId() != null) {
                    dto.getTagIdList().add(item.getTagId());
                }
                if (StringUtils.isNotBlank(item.getTagName())) {
                    dto.getTagNameList().add(item.getTagName());
                }
            }

            for (RelPersonnelAndTagDTO dto : resultMap.values()) {
                List<Integer> tagIdList = dto.getTagIdList();
                List<String> tagNameList = dto.getTagNameList();
                if(CollectionUtils.isNotEmpty(tagIdList)){
                    dto.setTagIds(tagIdList.stream()
                            .map(String::valueOf)
                            .collect(Collectors.joining(",")));
                }
                if(CollectionUtils.isNotEmpty(tagNameList)){
                    dto.setTagNames(String.join(",", dto.getTagNameList()));
                }
            }

            return new ArrayList<>(resultMap.values());
    }

    /**
     * 按标签分组查询人员树。
     * <p>
     * 以 ss_tag 为驱动表左连人员，按 tagId 聚合；同一人员可出现在多个标签下。
     * </p>
     *
     * @return 标签列表，每个标签的 children 为其下人员
     */
    @Override
    public List<TagWithPersonnelDTO> treeList() {
        List<Map<String, Object>> rows = dao.listGroupByTag();
        Map<Integer, TagWithPersonnelDTO> tagMap = new LinkedHashMap<>();

        for (Map<String, Object> row : rows) {
            Integer tagId = toInt(row.get("tagId"));
            TagWithPersonnelDTO tag = tagMap.computeIfAbsent(tagId, k -> {
                TagWithPersonnelDTO t = new TagWithPersonnelDTO();
                t.setTagId(tagId);
                t.setTagName((String) row.get("tagName"));
                t.setComments((String) row.get("comments"));
                Object flag = row.get("systemFlag");
                t.setSystemFlag(Boolean.TRUE.equals(flag));
                return t;
            });

            Object personnelId = row.get("personnelId");
            if (personnelId != null) {
                TagWithPersonnelDTO.PersonnelNode node = new TagWithPersonnelDTO.PersonnelNode();
                node.setId(toInt(personnelId));
                node.setFullName((String) row.get("fullName"));
                node.setTel((String) row.get("tel"));
                node.setWechatId((String) row.get("wechatId"));
                tag.getChildren().add(node);
            }
        }

        return new ArrayList<>(tagMap.values());
    }

    private Integer toInt(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return NumberUtils.toInt(String.valueOf(value), 0);
    }

    @Override
    @Transactional
    public int save(RelPersonnelAndTagDTO relPersonnelAndTagDTO) {
        int result = 0;
        String fullName = relPersonnelAndTagDTO.getFullName();
        String tel = relPersonnelAndTagDTO.getTel();
        String tagIds = relPersonnelAndTagDTO.getTagIds();
        String tagName = relPersonnelAndTagDTO.getTagNames();

        SsPersonnelInfo ssPersonnelInfo = new SsPersonnelInfo();
        ssPersonnelInfo.setFullName(fullName);
        ssPersonnelInfo.setTel(tel);
        ssPersonnelInfo.setWechatId(relPersonnelAndTagDTO.getWechatId());
        result += ssPersonnelInfoService.save(ssPersonnelInfo);

        List<String> ids = StringUtils.split(tagIds, ',');
        for(String id : ids){
            SsRelPersonnelTag ssRelPersonnelTag = new SsRelPersonnelTag();
            ssRelPersonnelTag.setPersonnelId(ssPersonnelInfo.getId());
            ssRelPersonnelTag.setTagId(parseTagId(id));
            result += mapper.insert(ssRelPersonnelTag);
        }
        return result;
    }

    @Override
    public int update(RelPersonnelAndTagDTO relStaffAndTag) {
        int result = 0;
        Integer id = relStaffAndTag.getId();
        String fullName = relStaffAndTag.getFullName();
        String tel = relStaffAndTag.getTel();
        String tagIds = relStaffAndTag.getTagIds();
        String tagName = relStaffAndTag.getTagNames();

        SsPersonnelInfo existStaffInfo = ssPersonnelInfoService.get(id);

        if(null != existStaffInfo) {
            existStaffInfo.setFullName(fullName);
            existStaffInfo.setTel(tel);
            existStaffInfo.setWechatId(relStaffAndTag.getWechatId());
            result += ssPersonnelInfoService.update(existStaffInfo);

            result += mapper.deleteByStaffId(id);
            List<String> ids = StringUtils.split(tagIds, ',');
            List<String> names = StringUtils.split(tagName, ',');
            for(String _id : ids){
                SsRelPersonnelTag ssRelPersonnelTag = new SsRelPersonnelTag();
                ssRelPersonnelTag.setPersonnelId(existStaffInfo.getId());
                ssRelPersonnelTag.setTagId(parseTagId(_id));
                result += mapper.insert(ssRelPersonnelTag);
            }
        }

        return result;
    }

    private Integer parseTagId(String tagIdStr) {
        // 多层防御：
        // 1. 空值处理
        if (StringUtils.isNotBlank(tagIdStr)) {
            // 2. 清理输入
            String cleaned = tagIdStr.trim();

            // 3. 数字验证
            if (!cleaned.matches("\\d+")) {
                return 0;
            }

            // 4. 安全转换（三种方式选其一）
            // 方式一：使用NumberUtils（推荐）
            return NumberUtils.toInt(cleaned, 0);
        }
        return null;
    }

    @Override
    public int delete(Integer id) {
        int result = ssPersonnelInfoService.delete(id);
        result += mapper.deleteByStaffId(id);
        return result;
    }
}
