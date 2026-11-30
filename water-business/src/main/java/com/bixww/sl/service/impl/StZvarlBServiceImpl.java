package com.bixww.sl.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.builder.ExcelReaderBuilder;
import com.alibaba.excel.read.builder.ExcelReaderSheetBuilder;
import com.bixww.auth.core.context.DataScopeContext;
import com.bixww.sl.conf.ExcelListener;
import com.bixww.sl.dto.StZvarlBDto;
import com.bixww.sl.mapper.StZvarlBMapper;
import com.bixww.sl.model.StZvarlB;
import com.bixww.sl.service.StZvarlBService;
import com.bixww.xcommon.exception.BatchSaveException;
import com.bixww.xcommon.util.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * (StZvarlB)表服务实现类
 *
 * @author makejava
 * @since 2022-12-28 14:26:34
 */
@Service("stZvarlBService")
public class StZvarlBServiceImpl implements StZvarlBService {

    @Autowired
    private StZvarlBMapper stZvarlBMapper;

    @Autowired
    private com.bixww.sl.dao.StZvarlBDao stZvarlBDao;

    @Override
    public List<StZvarlB> list(String stcd) {
        return stZvarlBDao.listPoints(stcd);
    }

    @Override
    public BigDecimal getW(String stcd, BigDecimal rz) {
        if (null == rz) {
            return null;
        }
        List<StZvarlB> list = new ArrayList<>(list(stcd));
        list.sort(Comparator.comparing(StZvarlB::getRz, Comparator.nullsLast(Comparator.naturalOrder())));
        for (int i = 1; i < list.size(); i++) {
            StZvarlB f = list.get(i);
            StZvarlB g = list.get(i - 1);
            BigDecimal fz = f.getRz();
            BigDecimal gz = g.getRz();
            BigDecimal fq = f.getW();
            BigDecimal gq = g.getW();

            if (rz.compareTo(fz) < 0 && rz.compareTo(gz) > 0) {
                return gq.add(rz.subtract(gz).divide(fz.subtract(gz), RoundingMode.CEILING).multiply(fq.subtract(gq)));
            }
            if (rz.compareTo(f.getRz()) == 0) {
                return f.getW();
            }
            if (rz.compareTo(g.getRz()) == 0) {
                return g.getW();
            }
        }
        return null;
    }

    @Override
    @Transactional
    public void save(StZvarlB point, Date oldMstm, BigDecimal oldPtno) {
        if (point == null || StringUtils.isBlank(point.getStcd())) {
            throw new IllegalArgumentException("站码不能为空");
        }
        if (point.getRz() == null && point.getW() == null) {
            throw new IllegalArgumentException("库水位和蓄水量至少填写一项");
        }
        String stcd = point.getStcd().trim();
        assertStationAccess(stcd);
        point.setStcd(stcd);
        // 编辑：显式携带 old* 标识时按原键删除（原键缺省回退新值），允许改键后迁移；
        // 新增：新键已存在则拒绝，避免静默覆盖
        boolean isEdit = oldMstm != null || oldPtno != null;
        if (isEdit) {
            Date oldM = oldMstm != null ? oldMstm : point.getMstm();
            BigDecimal oldP = oldPtno != null ? oldPtno : point.getPtno();
            stZvarlBMapper.deleteByKey(stcd, oldM, oldP);
        } else if (stZvarlBMapper.findByKey(stcd, point.getMstm(), point.getPtno()) != null) {
            throw new IllegalArgumentException("该点据（施测时间/点序号）已存在，请直接编辑");
        }
        point.setModitime(new Date());
        if (stZvarlBMapper.insert(point) <= 0) {
            throw new IllegalStateException("保存失败");
        }
    }

    @Override
    @Transactional
    public void delete(String stcd, Date mstm, BigDecimal ptno) {
        if (StringUtils.isBlank(stcd)) {
            throw new IllegalArgumentException("站码不能为空");
        }
        assertStationAccess(stcd.trim());
        int rows = stZvarlBMapper.deleteByKey(stcd.trim(), mstm, ptno);
        if (rows <= 0) {
            throw new IllegalArgumentException("点据不存在");
        }
    }

    /**
     * 导入
     */
    @Transactional
    public Map<String, Object> importData(MultipartFile file) {
        return importData(file, null);
    }

    public Map<String, Object> importData(MultipartFile file, String stcd) {
        Map<String, Object> result = new HashMap<>();

        int successCount = 0;
        int failCount = 0;
        List<Map<String, Object>> failList = new ArrayList<>();

        try {
            if (StringUtils.isNotBlank(stcd)) {
                assertStationAccess(stcd.trim());
            }
            ExcelReaderBuilder read = EasyExcel.read(file.getInputStream(), StZvarlBDto.class, new ExcelListener());
            ExcelReaderSheetBuilder sheet;
            try {
                sheet = read.sheet();
            } catch (Exception e) {
                result.put("success", 0);
                result.put("fail", 0);
                result.put("failList", Collections.singletonList("Excel sheet 读取失败"));
                return result;
            }

            List<StZvarlBDto> dtoList = sheet.doReadSync();
            List<StZvarlB> batchList = new ArrayList<>();
            int batchSize = 1000;

            for (int i = 0; i < dtoList.size(); i++) {
                StZvarlBDto dto = dtoList.get(i);
                StZvarlB entity = new StZvarlB();
                BeanUtils.copyProperties(dto, entity);
                // 指定站码时覆盖 Excel 的测站编码（导入绑定所选站点）
                if (StringUtils.isNotBlank(stcd)) {
                    entity.setStcd(stcd.trim());
                }
                batchList.add(entity);

                // 满批或最后一条
                if (batchList.size() >= batchSize || i == dtoList.size() - 1) {
                    try {
                        saveBatch(batchList, i - batchList.size() + 2);
                        successCount += batchList.size();
                    } catch (BatchSaveException e) {
                        failCount += e.getFailInfos().size();
                        failList.addAll(e.getFailInfos());
                        successCount += (batchList.size() - e.getFailInfos().size());
                    }
                    batchList.clear();
                }
            }

        } catch (Exception e) {
            result.put("success", successCount);
            result.put("fail", failCount + 1);
            result.put("failList", Collections.singletonList(Collections.singletonMap("reason", e.getMessage())));
            return result;
        }

        result.put("success", successCount);
        result.put("fail", failCount);
        result.put("failList", failList);
        return result;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveBatch(List<StZvarlB> list, int startRowNum) {
        List<Map<String, Object>> failInfos = new ArrayList<>();

        for (int i = 0; i < list.size(); i++) {
            StZvarlB row = list.get(i);
            try {
                assertStationAccess(row.getStcd());
                stZvarlBMapper.insert(row);
            } catch (Exception e) {
                Map<String, Object> fail = new HashMap<>();
                fail.put("line", startRowNum + i);
                fail.put("reason", e.getMessage());
                failInfos.add(fail);
            }
        }

        if (!failInfos.isEmpty()) {
            throw new BatchSaveException(failInfos);
        }
    }

    /**
     * 导出
     */
    public void exportData(HttpServletResponse response, String stcd) {
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        String fileName = "水库库容关系曲线";
        try {
            fileName = java.net.URLEncoder.encode(fileName, "UTF-8");
        } catch (Exception ignored) {
        }
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        List<StZvarlB> list = new ArrayList<>(list(stcd));
        list.sort(Comparator.comparing(StZvarlB::getRz, Comparator.nullsLast(Comparator.naturalOrder())));
        try {
            EasyExcel.write(response.getOutputStream(), StZvarlBDto.class).sheet("水库库容关系曲线")
                    .doWrite(list);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    @Transactional
    public int deleteByStcd(String stcd) {
        if (StringUtils.isBlank(stcd)) {
            return 0;
        }
        assertStationAccess(stcd.trim());
        return stZvarlBMapper.deleteByStcd(stcd.trim());
    }

    @Override
    public List<Map<String, Object>> stations() {
        return stZvarlBDao.stationList();
    }

    @Override
    @Transactional
    public int deleteCurve(String stcd, Date mstm) {
        if (StringUtils.isBlank(stcd)) {
            throw new IllegalArgumentException("站码不能为空");
        }
        assertStationAccess(stcd.trim());
        int rows = stZvarlBMapper.deleteCurve(stcd.trim(), mstm);
        if (rows <= 0) {
            throw new IllegalArgumentException("曲线不存在或已被删除");
        }
        return rows;
    }

    private void assertStationAccess(String stcd) {
        if (DataScopeContext.isSuperAdmin()) {
            return;
        }
        Set<String> allowedStcds = DataScopeContext.getAllowedStcds();
        if (allowedStcds == null) {
            if (RequestContextHolder.getRequestAttributes() == null) {
                return;
            }
        } else if (StringUtils.isNotBlank(stcd) && allowedStcds.contains(stcd.trim())) {
            return;
        }
        throw new IllegalArgumentException("无权访问该测站");
    }
}
