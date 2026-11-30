package com.bixww.sl.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.builder.ExcelReaderBuilder;
import com.alibaba.excel.read.builder.ExcelReaderSheetBuilder;
import com.bixww.auth.core.context.DataScopeContext;
import com.bixww.sl.conf.ExcelListener;
import com.bixww.sl.dao.StZqrlBDao;
import com.bixww.sl.dto.StZqrlBDto;
import com.bixww.sl.mapper.StZqrlBMapper;
import com.bixww.sl.model.StZqrlB;
import com.bixww.sl.service.StZqrlBService;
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
import java.util.*;


/**
 * (StZqrlB)表服务实现类
 *
 * @author makejava
 * @since 2022-12-28 11:31:20
 */
@Service("stZqrlBService")
public class StZqrlBServiceImpl implements StZqrlBService {

    @Autowired
    private StZqrlBMapper stZqrlBMapper;

    @Autowired
    private StZqrlBDao stZqrlBDao;

    @Override
    public List<StZqrlB> list(String stcd) {
        return stZqrlBDao.listPoints(stcd);
    }


    /**
     * 根据站码和水位，计算流量（线性插值）
     * @param stcd 测站编码
     * @param z 水位
     * @return 插值得到的流量；如果超出范围，取最接近的端点流量
     */
    public Double getQByZ(String stcd, Double z) {
        // 查询该测站的ZQ关系表
        List<StZqrlB> list = new ArrayList<>(list(stcd));
        list.sort(Comparator.comparing(StZqrlB::getZ, Comparator.nullsLast(Comparator.naturalOrder())));

        if (list == null || list.isEmpty()) {
            return null;
        }

        // 遍历找区间
        for (int i = 0; i < list.size() - 1; i++) {
            double z1 = list.get(i).getZ().doubleValue();
            double q1 = list.get(i).getQ().doubleValue();
            double z2 = list.get(i + 1).getZ().doubleValue();
            double q2 = list.get(i + 1).getQ().doubleValue();

            if (z >= z1 && z <= z2) {
                // 线性插值
                return q1 + (z - z1) * (q2 - q1) / (z2 - z1);
            }
        }

        // 如果小于最小Z，返回第一个Q
        if (z < list.get(0).getZ().doubleValue()) {
            return list.get(0).getQ().doubleValue();
        }

        // 如果大于最大Z，返回最后一个Q
        return list.get(list.size() - 1).getQ().doubleValue();
    }



    /**
     * 根据流量 Q，计算水位 Z（线性插值，健壮版）
     * @param stcd 测站编码
     * @param q 流量
     * @return 插值得到的水位
     */
    public Double getZByQ(String stcd, Double q) {
        if (stcd == null || q == null) return null;

        // 查询该测站的ZQ关系表，并按数据库升序排序（按Q升序比较稳妥）
        List<StZqrlB> list = new ArrayList<>(list(stcd));
        list.sort(Comparator.comparing(StZqrlB::getQ, Comparator.nullsLast(Comparator.naturalOrder())));

        if (list == null || list.isEmpty()) return null;

        // 遍历找区间
        for (int i = 0; i < list.size() - 1; i++) {
            double q1 = list.get(i).getQ().doubleValue();
            double z1 = list.get(i).getZ().doubleValue();
            double q2 = list.get(i + 1).getQ().doubleValue();
            double z2 = list.get(i + 1).getZ().doubleValue();

            if (q >= q1 && q <= q2) {
                // 线性插值
                return z1 + (q - q1) * (z2 - z1) / (q2 - q1);
            }
        }

        // 小于最小Q，返回第一个有效Z
        if (q < list.get(0).getQ().doubleValue()) {
            return list.get(0).getZ().doubleValue();
        }

        // 大于最大Q，返回最后一个有效Z
        return list.get(list.size() - 1).getZ().doubleValue();
    }

    /**
     * 导入
     * @param file
     * @return
     */
    @Transactional
    public Map<String, Object> importData(MultipartFile file) {
        return importData(file, null);
    }

    @Transactional
    public Map<String, Object> importData(MultipartFile file, String stcd) {
        Map<String, Object> result = new HashMap<>();

        int successCount = 0;
        int failCount = 0;
        List<Map<String, Object>> failList = new ArrayList<>();

        try {
            if (StringUtils.isNotBlank(stcd)) {
                assertStationAccess(stcd.trim());
            }
            ExcelReaderBuilder read = EasyExcel.read(file.getInputStream(), StZqrlBDto.class, new ExcelListener());
            ExcelReaderSheetBuilder sheet;
            try {
                sheet = read.sheet();
            } catch (Exception e) {
                result.put("success", 0);
                result.put("fail", 0);
                result.put("failList", Collections.singletonList("Excel sheet 读取失败"));
                return result;
            }

            List<StZqrlBDto> dtoList = sheet.doReadSync();
            List<StZqrlB> batchList = new ArrayList<>();
            int batchSize = 1000;

            for (int i = 0; i < dtoList.size(); i++) {
                StZqrlBDto dto = dtoList.get(i);
                StZqrlB entity = new StZqrlB();
                BeanUtils.copyProperties(dto, entity);
                // 指定站码时覆盖 Excel 的测站编码（导入绑定所选站点）
                if (StringUtils.isNotBlank(stcd)) {
                    entity.setStcd(stcd.trim());
                }
                // ptno/z/q：DTO 为字符串（Excel 单元格），实体为数值（表列 numeric），手动转换
                try {
                    entity.setPtno(toBigDecimal(dto.getPtno(), true));
                    entity.setZ(toBigDecimal(dto.getZ(), false));
                    entity.setQ(toBigDecimal(dto.getQ(), false));
                } catch (NumberFormatException e) {
                    Map<String, Object> fail = new HashMap<>();
                    fail.put("line", i + 2);
                    fail.put("reason", "数值列格式错误：" + e.getMessage());
                    failList.add(fail);
                    failCount++;
                    continue;
                }

                batchList.add(entity);

                // 满批或最后一条
                if (batchList.size() >= batchSize || i == dtoList.size() - 1) {
                    try {
                        // 每批用独立事务
                        saveBatch(batchList, i - batchList.size() + 2);
                        successCount += batchList.size();
                    } catch (BatchSaveException e) {
                        // 部分行失败
                        failCount += e.getFailInfos().size();
                        failList.addAll(e.getFailInfos());

                        // 计算成功的行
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
    public void saveBatch(List<StZqrlB> list, int startRowNum) {
        List<Map<String, Object>> failInfos = new ArrayList<>();

        for (int i = 0; i < list.size(); i++) {
            StZqrlB row = list.get(i);
            try {
                assertStationAccess(row.getStcd());
                stZqrlBMapper.insert(row);
            } catch (Exception e) {
                // 记录失败行号（Excel 行数从 2 开始算，1 是表头）
                Map<String, Object> fail = new HashMap<>();
                fail.put("line", startRowNum + i);
                fail.put("reason", e.getMessage());
                failInfos.add(fail);
            }
        }

        if (!failInfos.isEmpty()) {
            // 抛出自定义异常，把失败信息抛回去
            throw new BatchSaveException(failInfos);
        }
    }


    /**
     * 导出
     */
    public void exportData(HttpServletResponse response,String stcd) {
        //设置下载信息
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
        String fileName = "水位流量关系曲线";
        try {
            fileName = java.net.URLEncoder.encode(fileName, "UTF-8");
        } catch (Exception ignored) {
        }
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        //查询数据库
        List<StZqrlB> list = list(stcd);
        // model 的 ptno/z/q 为数值，DTO 为字符串，转换后写出（表头按 @ExcelProperty 中文档名）
        List<StZqrlBDto> dtoList = new ArrayList<>(list.size());
        for (StZqrlB row : list) {
            StZqrlBDto dto = new StZqrlBDto();
            BeanUtils.copyProperties(row, dto);
            dto.setPtno(row.getPtno() == null ? null : row.getPtno().toPlainString());
            dto.setZ(row.getZ() == null ? null : row.getZ().toPlainString());
            dto.setQ(row.getQ() == null ? null : row.getQ().toPlainString());
            dtoList.add(dto);
        }
        //调用方法进行写操作
        try {
            EasyExcel.write(response.getOutputStream(), StZqrlBDto.class).sheet("水位流量关系曲线")
                    .doWrite(dtoList);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /** Excel 字符串转数值；blank 返回 null（必填时抛出格式错误） */
    private static java.math.BigDecimal toBigDecimal(String v, boolean required) {
        if (v == null || v.trim().isEmpty()) {
            if (required) {
                throw new NumberFormatException("数值列不能为空");
            }
            return null;
        }
        return new java.math.BigDecimal(v.trim());
    }

    @Override
    @Transactional
    public void save(StZqrlB point, String oldLnnm, Date oldBgtm, java.math.BigDecimal oldPtno) {
        if (point == null || StringUtils.isBlank(point.getStcd())) {
            throw new IllegalArgumentException("站码不能为空");
        }
        if (point.getPtno() == null) {
            throw new IllegalArgumentException("点序号不能为空");
        }
        if (point.getZ() == null && point.getQ() == null) {
            throw new IllegalArgumentException("水位和流量至少填写一项");
        }
        String stcd = point.getStcd().trim();
        assertStationAccess(stcd);
        point.setStcd(stcd);
        // 编辑：显式携带 old* 标识时按原键删除（原键缺省回退新值），允许改键后迁移；
        // 新增：新键已存在则拒绝，避免静默覆盖
        boolean isEdit = oldLnnm != null || oldBgtm != null || oldPtno != null;
        if (isEdit) {
            String oldL = StringUtils.isBlank(oldLnnm) ? point.getLnnm() : oldLnnm;
            java.math.BigDecimal oldP = oldPtno != null ? oldPtno : point.getPtno();
            Date oldB = oldBgtm != null ? oldBgtm : point.getBgtm();
            stZqrlBMapper.deleteByKey(stcd, oldL, oldB, oldP);
        } else if (stZqrlBMapper.findByKey(stcd, point.getLnnm(), point.getBgtm(), point.getPtno()) != null) {
            throw new IllegalArgumentException("该点据（曲线编号/启用时间/点序号）已存在，请直接编辑");
        }
        point.setModitime(new Date());
        if (stZqrlBMapper.insert(point) <= 0) {
            throw new IllegalStateException("保存失败");
        }
    }

    @Override
    @Transactional
    public void delete(String stcd, String lnnm, Date bgtm, java.math.BigDecimal ptno) {
        if (StringUtils.isBlank(stcd)) {
            throw new IllegalArgumentException("站码不能为空");
        }
        assertStationAccess(stcd.trim());
        int rows = stZqrlBMapper.deleteByKey(stcd.trim(), lnnm, bgtm, ptno);
        if (rows <= 0) {
            throw new IllegalArgumentException("点据不存在");
        }
    }

    @Override
    @Transactional
    public int deleteByStcd(String stcd) {
        if (StringUtils.isBlank(stcd)) {
            return 0;
        }
        assertStationAccess(stcd.trim());
        return stZqrlBMapper.deleteByStcd(stcd.trim());
    }

    @Override
    public List<Map<String, Object>> stations() {
        return stZqrlBDao.stationList();
    }

    @Override
    @Transactional
    public int deleteCurve(String stcd, String lnnm, Date bgtm) {
        if (StringUtils.isBlank(stcd)) {
            throw new IllegalArgumentException("站码不能为空");
        }
        assertStationAccess(stcd.trim());
        int rows = stZqrlBMapper.deleteCurve(stcd.trim(), lnnm, bgtm);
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

