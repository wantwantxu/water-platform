package com.bixww.ss.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bixww.auth.core.context.DataScopeContext;
import com.bixww.ss.convert.SsStcdFilesConvert;
import com.bixww.ss.dao.SsStcdFilesDao;
import com.bixww.ss.dto.SsStcdFilesDto;
import com.bixww.ss.mapper.SsStcdFilesMapper;
import com.bixww.ss.model.SsStcdFiles;
import com.bixww.ss.query.SsStcdFilesQuery;
import com.bixww.ss.service.SsStcdFilesService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;

import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SsStcdFilesServiceImpl implements SsStcdFilesService {

    @Autowired
    private SsStcdFilesMapper mapper;
    @Autowired
    private SsStcdFilesDao dao;
    @Value("${file.download.path}")
    private String downloadPath;

    @Override
    public List<SsStcdFilesDto> list(SsStcdFilesQuery query) {
        return dao.list(query);
    }

    @Override
    public int save(SsStcdFilesDto ssStcdFilesDto) {
        if (ssStcdFilesDto == null || !canAccessStation(ssStcdFilesDto.getStcd())) {
            return 0;
        }
        Date tm = new Date();
        ssStcdFilesDto.setTm(tm);
        return mapper.insert(SsStcdFilesConvert.INSTANCE.convert(ssStcdFilesDto));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int delete(SsStcdFilesQuery query) {
        if (query == null || query.getId() == null) {
            return 0;
        }
        SsStcdFiles stcdFiles = mapper.selectList(scopedQuery().eq("id", query.getId()))
                .stream().findFirst().orElse(null);
        if (stcdFiles == null) {
            return 0;
        }
        int deleted = mapper.deleteById(query.getId());
        if (deleted > 0) {
            deleteFile(stcdFiles.getFilePath());
        }
        return deleted;
    }

    @Override
    public int update(SsStcdFilesDto ssStcdFilesDto) {
        if (ssStcdFilesDto == null || ssStcdFilesDto.getId() == null
                || (ssStcdFilesDto.getStcd() != null && !canAccessStation(ssStcdFilesDto.getStcd()))) {
            return 0;
        }
        SsStcdFiles stcdFiles = mapper.selectList(scopedQuery().eq("id", ssStcdFilesDto.getId()))
                .stream().findFirst().orElse(null);
        if (stcdFiles == null) {
            return 0;
        }
        boolean replaced = ssStcdFilesDto.getFilePath() != null
                && !ssStcdFilesDto.getFilePath().trim().isEmpty()
                && !Objects.equals(ssStcdFilesDto.getFilePath(), stcdFiles.getFilePath());
        if (replaced) {
            Date tm = new Date();
            ssStcdFilesDto.setTm(tm);
        }
        int updated = mapper.updateById(SsStcdFilesConvert.INSTANCE.convert(ssStcdFilesDto));
        if (updated > 0 && replaced) {
            deleteFile(stcdFiles.getFilePath());
        }
        return updated;
    }

    @Override
    @Transactional
    public int deleteMultiple(List<Integer> idList) {
        if (idList == null || idList.isEmpty()) {
            return 0;
        }
        List<Integer> ids = idList.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (ids.isEmpty()) {
            return 0;
        }
        List<SsStcdFiles> files = mapper.selectList(scopedQuery().in("id", ids));
        if (files.isEmpty()) {
            return 0;
        }
        List<Integer> allowedIds = files.stream().map(SsStcdFiles::getId).collect(Collectors.toList());
        int deleted = mapper.deleteBatchIds(allowedIds);
        for (SsStcdFiles file : files) {
            deleteFile(file.getFilePath());
        }
        return deleted;
    }

    private QueryWrapper<SsStcdFiles> scopedQuery() {
        QueryWrapper<SsStcdFiles> query = new QueryWrapper<>();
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

    private void deleteFile(String relativePath) {
        if (relativePath == null || relativePath.trim().isEmpty()) {
            return;
        }
        try {
            File baseDir = new File(downloadPath).getCanonicalFile();
            File target = new File(baseDir, relativePath).getCanonicalFile();
            if (!target.getPath().startsWith(baseDir.getPath() + File.separator)) {
                log.warn("Skip deleting file outside download directory: {}", relativePath);
                return;
            }
            if (target.isFile() && !target.delete()) {
                log.warn("Failed to delete file: {}", target.getAbsolutePath());
            }
        } catch (IOException e) {
            log.warn("Failed to resolve file path: {}", relativePath, e);
        }
    }
}
