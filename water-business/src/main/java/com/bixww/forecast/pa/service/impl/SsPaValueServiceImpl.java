package com.bixww.forecast.pa.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bixww.forecast.pa.dao.SsPaValueDao;
import com.bixww.forecast.pa.dto.SsPaValueDTO;
import com.bixww.forecast.pa.mapper.SsPaValueMapper;
import com.bixww.forecast.pa.model.SsPaValue;
import com.bixww.forecast.pa.query.SsPaValueQuery;
import com.bixww.forecast.pa.service.SsPaPlanParamsService;
import com.bixww.forecast.pa.service.SsPaValueService;
import com.bixww.xcommon.vo.IPage;
import com.bixww.xcommon.vo.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 计算后的前期影响雨量结果;(ss_pa_value)表服务接口实现类
 * @date : 2025-11-5
 */
@Service
public class SsPaValueServiceImpl extends ServiceImpl<SsPaValueMapper, SsPaValue> implements SsPaValueService {
    private static final int BATCH_SIZE = 500;
    @Autowired
    private SsPaValueMapper mapper;
    @Autowired
    private SsPaValueDao ssPaValueDao;
    @Autowired
    private SsPaPlanParamsService ssPaPlanParamsService;


    // 查询缺失Pa计算结果的日期
    public List<LocalDate> getMissingCalcDates(LocalDate start, LocalDate end) {
        if (start.isAfter(end)) {
            return Collections.emptyList();
        }

        List<LocalDate> allDates = new ArrayList<>();
        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
            allDates.add(date);
        }

        if (allDates.isEmpty()) {
            return Collections.emptyList();
        }

        Set<LocalDate> existSet = new HashSet<>();

        // 自动分批，永不超 IN 参数上限
        for (int i = 0; i < allDates.size(); i += BATCH_SIZE) {
            int toIndex = Math.min(i + BATCH_SIZE, allDates.size());
            List<LocalDate> batch = allDates.subList(i, toIndex);

            List<LocalDate> batchExist = ssPaValueDao.selectExistCalcDates(batch);
            existSet.addAll(batchExist);
        }

        // 差集 = 真正缺失的日期
        return allDates.stream()
                .filter(date -> !existSet.contains(date))
                .sorted()
                .collect(Collectors.toList());
    }

    /*@Override
    public void exportData(HttpServletResponse response, SsPaQuery query) {
        try {
            // -------------------- 1. 准备数据 --------------------
            List<SsPaValueDTO> listSspa = list(query);
            List<List<SsPaValueDTO>> dataList = groupPaValuesByRow(listSspa);

            // -------------------- 2. 初始化 Excel --------------------
            SXSSFWorkbook workbook = new SXSSFWorkbook();
            Sheet sheet = workbook.createSheet("sheet1");
            sheet.setColumnWidth(4, 3000);

            // 样式
            XSSFCellStyle titleStyle = ExcelCellStyle.createTitleCellStyle(workbook);
            XSSFCellStyle contentStyle = ExcelCellStyle.createContentCellStyle(workbook);
            XSSFCellStyle wrapStyle = workbook.getXSSFWorkbook().createCellStyle();
            wrapStyle.setWrapText(true);

            int rowNum = 0;
            // -------------------- 3. 写标题 --------------------
            Row titleRow = sheet.createRow(rowNum++);
            sheet.addMergedRegion(new CellRangeAddress(0, 1, 0, 11));
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("岷江流域各雨情站 Pa 值计算表");
            titleCell.setCellStyle(titleStyle);

            // 日期与制表时间
            Row infoRow = sheet.createRow(rowNum++);
            sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 0, 3));
            sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 8, 11));
            Cell dateCell = infoRow.createCell(0);
            dateCell.setCellValue("日期: " + query.getTm());
            Cell timeCell = infoRow.createCell(8);
            timeCell.setCellValue("制表时间: " + DateUtils.formatDateTime(new Date()));

            // -------------------- 4. 写最大值、K值、单位 --------------------
            ssPaPlanParamsService.list();
            // 最大值
            Row maxRow = sheet.createRow(rowNum++);
            sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 0, 11));
            Cell maxCell = maxRow.createCell(0);
            maxCell.setCellValue(buildMaxValueSummary(listK));
            maxCell.setCellStyle(wrapStyle);

            // K 值
            Row kRow = sheet.createRow(rowNum++);
            sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 0, 11));
            Cell kCell = kRow.createCell(0);
            kCell.setCellValue(buildKValueSummary(listK));
            kCell.setCellStyle(wrapStyle);

            // 单位
            Row unitRow = sheet.createRow(rowNum++);
            sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 0, 11));
            Cell unitCell = unitRow.createCell(0);
            unitCell.setCellValue("单位:mm");
            XSSFCellStyle rightStyle = workbook.getXSSFWorkbook().createCellStyle();
            rightStyle.setAlignment(HorizontalAlignment.RIGHT);
            unitCell.setCellStyle(rightStyle);

            // -------------------- 5. 写数据 --------------------
            for (List<SsPaValueDTO> rowList : dataList) {
                // 站名行
                Row stationRow = sheet.createRow(rowNum++);
                for (int j = 0; j < rowList.size(); j++) {
                    sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, j * 2, j * 2 + 1));
                    Cell stCell = stationRow.createCell(j * 2);
                    stCell.setCellValue(rowList.get(j).getStnm());
                    stCell.setCellStyle(contentStyle);
                }

                // 雨量与 Pa 行
                Row valueRow = sheet.createRow(rowNum++);
                for (int j = 0; j < rowList.size(); j++) {
                    SsPaValueDTO ssPa = rowList.get(j);
                    Cell rainCell = valueRow.createCell(j * 2);
                    double rain = new BigDecimal(ssPa.getRainfall()).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
                    rainCell.setCellValue(rain);

                    Cell paCell = valueRow.createCell(j * 2 + 1);
                    double pa = ssPa.getPaValue().setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
                    paCell.setCellValue(pa);

                    rainCell.setCellStyle(contentStyle);
                    paCell.setCellStyle(contentStyle);
                }
            }

            // 备注
            Row remarkRow = sheet.createRow(rowNum++);
            sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 0, 11));
            Cell remarkCell = remarkRow.createCell(0);
            remarkCell.setCellValue("备注: Pa值顺序为彭山、五通、(岷)夹江、(省)夹江、清水溪、峨边");

            // -------------------- 6. 输出 --------------------
            response.setContentType("application/vnd.ms-excel");
            response.setCharacterEncoding("utf-8");
            String fileName = "Pa.xlsx";
            response.setHeader("Content-Disposition", "attachment;filename=" + fileName);
            workbook.write(response.getOutputStream());
            workbook.dispose();

        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("导出 Excel 失败", e);
        }
    }

    *//**
     * 构建当日 K 值汇总信息字符串
     * 例如："本日K值: 测站A k=0.85 测站B k=0.90"
     *//*
    public String buildKValueSummary(List<SsPaStationParams> stationKList) {
        if (stationKList == null || stationKList.isEmpty()) {
            return "本日K值: 无数据";
        }

        Map<String, String> stationMap = getStcd(); // stnm -> stcd
        // 反转映射，方便根据 stcd 查站名
        Map<String, String> stcdToName = new HashMap<>();
        for (Map.Entry<String, String> entry : stationMap.entrySet()) {
            stcdToName.put(entry.getValue(), entry.getKey());
        }

        StringJoiner joiner = new StringJoiner(" ");
        joiner.add("本日K值:");

        for (SsPaStationParams k : stationKList) {
            String stnm = stcdToName.get(k.getStcd());
            if (stnm != null) {
                joiner.add(stnm + " k=" + k.getMaxValue());
            }
        }

        return joiner.toString();
    }*/

    /**
     * 构建最大值 Im 汇总字符串
     * 例如："测站A:Im=23.5; 测站B:Im=21.7;"
     *//*
    public String buildMaxValueSummary(List<SsPaStationParams> stationParamsList) {
        if (stationParamsList == null || stationParamsList.isEmpty()) {
            return "无Im数据";
        }

        Map<String, String> stationMap = getStcd();
        Map<String, String> stcdToName = new HashMap<>();
        for (Map.Entry<String, String> entry : stationMap.entrySet()) {
            stcdToName.put(entry.getValue(), entry.getKey());
        }

        StringJoiner joiner = new StringJoiner(" ");
        for (SsPaStationParams k : stationParamsList) {
            String stnm = stcdToName.get(k.getStcd());
            if (stnm != null) {
                joiner.add(stnm + ":Im=" + k.getMaxValue() + ";");
            }
        }

        return joiner.toString();
    }


    *//**
     * 将 Pa 数据按每行 6 个分组，用于 Excel 导出展示
     *//*
    private List<List<SsPaValueDTO>> groupPaValuesByRow(List<SsPaValueDTO> paValues) {
        List<List<SsPaValueDTO>> grouped = new ArrayList<>();
        if (paValues == null || paValues.isEmpty()) {
            return grouped;
        }

        // 按测站编码排序，保证每次顺序一致（可按 stnm 或 stcd）
        paValues.sort(Comparator.comparing(SsPaValueDTO::getStcd, Comparator.nullsLast(String::compareTo)));

        List<SsPaValueDTO> currentRow = new ArrayList<>();
        for (SsPaValueDTO value : paValues) {
            currentRow.add(value);
            if (currentRow.size() == 6) {
                grouped.add(new ArrayList<>(currentRow));
                currentRow.clear();
            }
        }
        if (!currentRow.isEmpty()) {
            grouped.add(new ArrayList<>(currentRow));
        }

        return grouped;
    }*/


    @Override
    public List<SsPaValueDTO> listByPartitionId(Integer partitionId) {
        LambdaQueryWrapper<SsPaValue> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SsPaValue::getPartitionId, partitionId)
                .orderByAsc(SsPaValue::getCreateTime);

        List<SsPaValue> list = mapper.selectList(wrapper);
        return BeanUtil.copyToList(list, SsPaValueDTO.class);
    }

    /**
     * 获取从指定日期开始（含当天）之后的所有 Pa 记录
     * @param planId
     * @param stcd
     * @param startDate
     * @return
     */
    @Override
    public List<SsPaValueDTO> listPaAfter(Integer planId, String stcd, LocalDate startDate) {
        LambdaQueryWrapper<SsPaValue> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SsPaValue::getPlanId, planId)
                .eq(SsPaValue::getStcd, stcd)
                .eq(SsPaValue::getCalcTime, startDate)
                .orderByAsc(SsPaValue::getCreateTime);

        List<SsPaValue> list = ssPaValueDao.selectList(wrapper);
        return BeanUtil.copyToList(list, SsPaValueDTO.class);
    }


    /**
     * 获取指定方案和测站的 Pa 值
     *
     * @param planId 方案ID
     * @param stcd 测站编码
     * @param date 指定日期，如果只想按“某一天”获取，传入日期即可
     * @return SsPaValueDTO 或 null
     */
    public SsPaValueDTO getPaValue(Integer planId, String stcd, LocalDate date) {
        if (planId == null) {
            throw new IllegalArgumentException("方案ID不能为空");
        }
        if (stcd == null || stcd.isEmpty()) {
            throw new IllegalArgumentException("测站编码不能为空");
        }
        LambdaQueryWrapper<SsPaValue> query = new LambdaQueryWrapper<>();
        query.eq(SsPaValue::getPlanId, planId)
                .eq(SsPaValue::getStcd, stcd)
                .eq(SsPaValue::getCalcTime, date)
                .orderByDesc(SsPaValue::getCreateTime)
                .last("LIMIT 1"); // 取最新一条

        SsPaValue po = ssPaValueDao.selectOne(query);
        if (po != null) {
            return BeanUtil.copyProperties(po, SsPaValueDTO.class);
        }
        return null;
    }


    /** 
     * 通过ID查询单条数据 
     *
     * @param id 主键
     * @return 实例对象
     */
    public SsPaValueDTO getById(Integer id) {
         SsPaValue poRow = ssPaValueDao.selectById(id);
         SsPaValueDTO dtoRow = BeanUtil.copyProperties(poRow,SsPaValueDTO.class);
         BeanUtil.copyProperties(poRow,dtoRow,true);
         return dtoRow;
     }

    @Override
    public List<SsPaValueDTO> list(SsPaValueQuery query) {
        List<SsPaValue> list = mapper.list(query);
        return BeanUtil.copyToList(list, SsPaValueDTO.class);
    }

    /** 
     * 分页查询
     *
     * @param ssPaValue 筛选条件
     * @param current 当前页码
     * @param size  每页大小
     * @return 分页查询结果
     */
     public Page<SsPaValueDTO> listPage(SsPaValueDTO ssPaValue, long current, long size) {
         IPage<SsPaValue> page = ssPaValueDao.selectByPage(new Page<>(current, size), new LambdaQueryWrapper<SsPaValue>());
         Page<SsPaValueDTO> pagin = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
         pagin.setRecords(BeanUtil.copyToList(page.getRecords(), SsPaValueDTO.class));
         return pagin;
     }
    
    /**
     * 插入并返回带主键的 DTO（兼容 MySQL + PostgreSQL + 达梦）
     */
    @Transactional(rollbackFor = Exception.class)
    public SsPaValueDTO insert(SsPaValueDTO dto) {
        SsPaValue entity = BeanUtil.copyProperties(dto, SsPaValue.class);
        entity.setId(null);
        ssPaValueDao.insert(entity);
        return BeanUtil.copyProperties(entity, SsPaValueDTO.class);
    }
    
    /** 
     * 更新数据
     *
     * @param ssPaValue 实例对象
     * @return 实例对象
     */
    public SsPaValueDTO update(SsPaValueDTO ssPaValue){
        SsPaValue poRow = BeanUtil.copyProperties(ssPaValue,SsPaValue.class);
        ssPaValueDao.updateById(poRow);
        SsPaValueDTO dtoRow = BeanUtil.copyProperties(ssPaValue,SsPaValueDTO.class);
        return dtoRow;
    }
    
    /** 
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 是否成功
     */
    public Integer deleteById(Integer id){
        int total = ssPaValueDao.deleteById(id);
        return total ;
    }

    @Override
    public Integer deleteByPartitionId(Integer partitionId) {
        QueryWrapper ssPaValueQueryWrapper = new QueryWrapper<>();
        ssPaValueQueryWrapper.eq("partition_id", partitionId);
        return mapper.delete(ssPaValueQueryWrapper);
    }

    @Override
    public Integer deleteByPlanId(Integer planId) {
        QueryWrapper ssPaValueQueryWrapper = new QueryWrapper<>();
        ssPaValueQueryWrapper.eq("plan_id", planId);
        return mapper.delete(ssPaValueQueryWrapper);
    }
}