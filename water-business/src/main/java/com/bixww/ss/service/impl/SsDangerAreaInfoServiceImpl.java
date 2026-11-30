package com.bixww.ss.service.impl;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.builder.ExcelReaderBuilder;
import com.alibaba.excel.read.builder.ExcelReaderSheetBuilder;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.bixww.ss.dao.SsDangerAreaInfoDao;
import com.bixww.ss.dao.SsDangerareaWarnDao;
import com.bixww.ss.dto.SsDangerAreaInfoControllerDto;
import com.bixww.ss.dto.SsDangerAreaInfoDto;
import com.bixww.ss.dto.SsDangerAreaInfoExportDto;
import com.bixww.ss.dto.SsDangerAreaInfoReturnDto;
import com.bixww.ss.listener.SsDangerAreaInfoControllerDtoListener;
import com.bixww.ss.mapper.SsDangerAreaInfoMapper;
import com.bixww.ss.mapper.SsDangerareaWarnMapper;
import com.bixww.ss.model.SsDangerAreaInfo;
import com.bixww.ss.model.SsDangerareaWarn;
import com.bixww.ss.query.StQuery;
import com.bixww.ss.service.SsDangerAreaInfoService;
import com.bixww.common.vo.CommonResult;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.hssf.usermodel.HSSFDateUtil;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class SsDangerAreaInfoServiceImpl implements SsDangerAreaInfoService {

    @Autowired
    private SsDangerAreaInfoMapper ssDangerAreaInfoMapper;

    @Autowired
    private SsDangerareaWarnMapper ssDangerareaWarnMapper;

    @Autowired
    private SsDangerAreaInfoDao ssDangerAreaInfoDao;

    @Autowired
    private SsDangerareaWarnDao ssDangerareaWarnDao;


    /**
     * 查询
     *
     * @param stQuery
     * @return
     */
    public IPage<SsDangerAreaInfo> getPage(StQuery stQuery) {
        return ssDangerAreaInfoMapper.getPage(stQuery);
    }

    @Override
    public List<SsDangerAreaInfoExportDto> list(StQuery stQuery) {
        List<SsDangerAreaInfoExportDto> list = ssDangerAreaInfoDao.listData(stQuery);
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insert(SsDangerAreaInfoExportDto ssDangerAreaInfoExportDto) {

        // String id = ssDangerAreaInfoDao.getId();
        // Integer ids = null;
        // if (StringUtils.isNotBlank(id)){
        //     ids = Integer.valueOf(id) + 1;
        // }else {
        //     ids = 1;
        // }

        SsDangerAreaInfo ssDangerAreaInfo = new SsDangerAreaInfo();
        // ssDangerAreaInfo.setId(ids.toString());
        ssDangerAreaInfo.setName(ssDangerAreaInfoExportDto.getVillage());
        ssDangerAreaInfo.setLgtd(Double.valueOf(ssDangerAreaInfoExportDto.getLgtd()));
        ssDangerAreaInfo.setLttd(Double.valueOf(ssDangerAreaInfoExportDto.getLttd()));
        ssDangerAreaInfo.setDitchName(ssDangerAreaInfoExportDto.getDitchName());
        ssDangerAreaInfo.setRiskLevel(ssDangerAreaInfoExportDto.getRiskLevel());
        ssDangerAreaInfoMapper.insert(ssDangerAreaInfo);

        Integer ids = ssDangerAreaInfo.getId();

        // 将tdo对象的测试批量转成实体对象
        List<SsDangerareaWarn> ssDangerareaWarnList = this.batchRequestParametersIntoObjects(ssDangerAreaInfoExportDto, Integer.valueOf(ids));
        if (ssDangerareaWarnList.size() > 0){
            ssDangerareaWarnDao.insertBatch(ssDangerareaWarnList);
        }

        return 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int delete(StQuery query) {
        int status = ssDangerAreaInfoMapper.deleteById(query.getId());
        // ssDangerareaWarnMapper.deleteById(query.getId());
        ssDangerareaWarnDao.deleteByIdDangerareaId(Integer.valueOf(query.getId()));
        return status;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int update(SsDangerAreaInfoExportDto ssDangerAreaInfoExportDto) {
        SsDangerAreaInfo ssDangerAreaInfo = new SsDangerAreaInfo();
        ssDangerAreaInfo.setId(Integer.valueOf(ssDangerAreaInfoExportDto.getId()));
        ssDangerAreaInfo.setName(ssDangerAreaInfoExportDto.getVillage());
        ssDangerAreaInfo.setLgtd(Double.valueOf(ssDangerAreaInfoExportDto.getLgtd()));
        ssDangerAreaInfo.setLttd(Double.valueOf(ssDangerAreaInfoExportDto.getLttd()));
        ssDangerAreaInfo.setDitchName(ssDangerAreaInfoExportDto.getDitchName());
        ssDangerAreaInfo.setRiskLevel(ssDangerAreaInfoExportDto.getRiskLevel());
        int updateStatus = ssDangerAreaInfoMapper.updateById(ssDangerAreaInfo);
        if (updateStatus <= 0) {
            return updateStatus;
        }

        Integer dangerareaId = Integer.valueOf(ssDangerAreaInfoExportDto.getId());
        ssDangerareaWarnDao.deleteByIdDangerareaId(dangerareaId);
        List<SsDangerareaWarn> ssDangerareaWarnList = this.batchRequestParametersIntoObjects(ssDangerAreaInfoExportDto, dangerareaId);
        if (!ssDangerareaWarnList.isEmpty()) {
            ssDangerareaWarnDao.insertBatch(ssDangerareaWarnList);
        }

        return updateStatus;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteMultiple(ArrayList<String> shIdList) {
        if (shIdList == null || shIdList.isEmpty()) {
            return 0;
        }
        int deletedStatus = ssDangerAreaInfoMapper.deleteMultiple(shIdList);
        // ssDangerareaWarnMapper.deleteMultiple(shIdList);
        for (String id : shIdList){
            ssDangerareaWarnDao.deleteByIdDangerareaId(Integer.valueOf(id));
        }

        return deletedStatus;
    }

    @Override
    public void exportData(HttpServletResponse response, StQuery query) {

        //设置下载信息
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        String fileName = "SsDangerAreaInfo";
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".xlsx");

        // List<SsDangerAreaInfo> list = ssDangerAreaInfoMapper.list(query);
        List<SsDangerAreaInfoReturnDto> list = ssDangerAreaInfoDao.listDataId(query);
        try {
            EasyExcel.write(response.getOutputStream(), SsDangerAreaInfoReturnDto.class).sheet("SsDangerAreaInfoReturnDto").doWrite(list);
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String,Object> importData(MultipartFile file) {

        Map<String,Object> result = new HashMap<>();

        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(inputStream)) {
            if (workbook.getNumberOfSheets() == 0) {
                return invalidImportResult(result, 0);
            }
            // excel解析功能
            Sheet sheet = workbook.getSheetAt(0);
            if (!hasDangerAreaImportHeaders(sheet)) {
                return invalidImportResult(result, 0);
            }
            // 解析excell数据
            List<Map<String, Object>> fileDataList = buildTechiModelDatas(sheet);
            if (fileDataList.isEmpty()) {
                return invalidImportResult(result, 0);
            }

            //错误的消息
            int failNum = 0;
            //重复的信息条数
            int iterativeNum = 0;

            //重复的信息
            List<String> iterativeList = new ArrayList<>();

            List<String> failList = new ArrayList<>();
            boolean status = true;
            if (status) {
                //获取数据库的全部数据
                List<SsDangerAreaInfoExportDto> listData = ssDangerAreaInfoDao.listData(new StQuery());

                Set<String> ssDangerAreaVillages = new HashSet<>();
                for (SsDangerAreaInfoExportDto dto : listData) {
                    if (StringUtils.isNotBlank(dto.getVillage())) {
                        ssDangerAreaVillages.add(dto.getVillage());
                    }
                }

                // 迭代 fileDataList 并检查每个村庄是否在数据库或本文件中重复
                Iterator<Map<String, Object>> iterator = fileDataList.iterator();
                while (iterator.hasNext()) {
                    Map<String, Object> data = iterator.next();
                    String village = (String) data.get("village");
                    if (StringUtils.isNotBlank(village) && !ssDangerAreaVillages.add(village)) {
                        iterativeNum++;
                        iterativeList.add(village);
                        iterator.remove();
                    }
                }

                // 危险区基本信息表
                List<SsDangerAreaInfo> ssDangerAreaInfoList = new ArrayList<>();

                //将新的数据添加到数据库
                for (Map<String, Object> map : fileDataList) {
                    SsDangerAreaInfo ssDangerAreaInfo = new SsDangerAreaInfo();
                    ssDangerAreaInfo.setName(map.get("village").toString());
                    String lgtd = map.get("lgtd").toString();
                    ssDangerAreaInfo.setLgtd(Double.valueOf(lgtd));
                    String lttd = map.get("lttd").toString();
                    ssDangerAreaInfo.setLttd(Double.valueOf(lttd));
                    ssDangerAreaInfo.setDitchName((map.get("ditchName").toString()));
                    ssDangerAreaInfo.setRiskLevel((map.get("riskLevel").toString()));
                    ssDangerAreaInfoList.add(ssDangerAreaInfo);

                    ssDangerAreaInfoMapper.insert(ssDangerAreaInfo);
                    Integer ids = ssDangerAreaInfo.getId();

                    List<SsDangerareaWarn> ssDangerareaWarnList = new ArrayList<>();
                    // 雨量预警指标-准备转移-1小时
                    if (StringUtils.isNotBlank(map.get("preparation1").toString())){
                        SsDangerareaWarn ssDangerareaWarn1 = new SsDangerareaWarn();
                        ssDangerareaWarn1.setDangerareaId(ids);
                        ssDangerareaWarn1.setIntv(1);
                        ssDangerareaWarn1.setType("PREPARE");
                        ssDangerareaWarn1.setWarn(Double.valueOf(map.get("preparation1").toString()));
                        ssDangerareaWarnList.add(ssDangerareaWarn1);
                    }
                    // 雨量预警指标-准备转移-3小时
                    if (StringUtils.isNotBlank(map.get("preparation3").toString())){
                        SsDangerareaWarn ssDangerareaWarn3 = new SsDangerareaWarn();
                        ssDangerareaWarn3.setDangerareaId(ids);
                        ssDangerareaWarn3.setIntv(3);
                        ssDangerareaWarn3.setType("PREPARE");
                        ssDangerareaWarn3.setWarn(Double.valueOf(map.get("preparation3").toString()));
                        ssDangerareaWarnList.add(ssDangerareaWarn3);
                    }
                    // 雨量预警指标-准备转移-6小时
                    if (StringUtils.isNotBlank(map.get("preparation6").toString())){
                        SsDangerareaWarn ssDangerareaWarn6 = new SsDangerareaWarn();
                        ssDangerareaWarn6.setDangerareaId(ids);
                        ssDangerareaWarn6.setIntv(6);
                        ssDangerareaWarn6.setType("PREPARE");
                        ssDangerareaWarn6.setWarn(Double.valueOf(map.get("preparation6").toString()));
                        ssDangerareaWarnList.add(ssDangerareaWarn6);
                    }

                    // 雨量预警指标-立即转移-1小时
                    if (StringUtils.isNotBlank(map.get("immediately1").toString())){
                        SsDangerareaWarn prepare1 = new SsDangerareaWarn();
                        prepare1.setDangerareaId(ids);
                        prepare1.setIntv(1);
                        prepare1.setType("IMMEDIATELY");
                        prepare1.setWarn(Double.valueOf(map.get("immediately1").toString()));
                        ssDangerareaWarnList.add(prepare1);
                    }
                    // 雨量预警指标-立即转移-3小时
                    if (StringUtils.isNotBlank(map.get("immediately3").toString())){
                        SsDangerareaWarn prepare3 = new SsDangerareaWarn();
                        prepare3.setDangerareaId(ids);
                        prepare3.setIntv(3);
                        prepare3.setType("IMMEDIATELY");
                        prepare3.setWarn(Double.valueOf(map.get("immediately3").toString()));
                        ssDangerareaWarnList.add(prepare3);
                    }
                    // 雨量预警指标-立即转移-6小时
                    if (StringUtils.isNotBlank(map.get("immediately6").toString())){
                        SsDangerareaWarn prepare6 = new SsDangerareaWarn();
                        prepare6.setDangerareaId(ids);
                        prepare6.setIntv(6);
                        prepare6.setType("IMMEDIATELY");
                        prepare6.setWarn(Double.valueOf(map.get("immediately6").toString()));
                        ssDangerareaWarnList.add(prepare6);
                    }

                    if (!ssDangerareaWarnList.isEmpty()){
                        ssDangerareaWarnDao.insertBatch(ssDangerareaWarnList);
                    }
                }
            }

            result.put("error", status ? failNum : fileDataList.size());
            result.put("success", status ? fileDataList.size() : 0);
            result.put("repeat",iterativeNum);
            if (status){
                result.put("errorList", failList);
            }else {
                failList.add("导入文件格式错误");
                result.put("errorList", failList);
            }
            result.put("repeatList",iterativeList);
        } catch (IOException e) {
            result.put("error", 1);
            result.put("success", 0);
            result.put("repeat", 0);
            List<String> errorList = new ArrayList<>();
            errorList.add("读取导入文件失败: " + e.getMessage());
            result.put("errorList", errorList);
            result.put("repeatList", new ArrayList<String>());
        }
        return result;
    }

    private boolean hasDangerAreaImportHeaders(Sheet sheet) {
        String[] expectedHeaders = {
                "市(州)", "县(市、区)", "乡镇", "村(组)", "山洪沟名称", "危险区名称", "风险等级",
                "户数", "人数", "经度", "纬度", "1小时", "3小时", "6小时", "1小时", "3小时", "6小时"
        };
        Row headerRow = sheet.getRow(0);
        if (headerRow == null || headerRow.getLastCellNum() < expectedHeaders.length) {
            return false;
        }
        for (int i = 0; i < expectedHeaders.length; i++) {
            if (!expectedHeaders[i].equals(getStringCellValue(headerRow.getCell(i)))) {
                return false;
            }
        }
        return true;
    }

    private Map<String,Object> invalidImportResult(Map<String,Object> result, int rowCount) {
        result.put("error", rowCount);
        result.put("success", 0);
        result.put("repeat", 0);
        List<String> errorList = new ArrayList<>();
        errorList.add("导入文件格式错误");
        result.put("errorList", errorList);
        result.put("repeatList", new ArrayList<String>());
        return result;
    }


    /**
     * 构造数据
     *
     * @param sheet
     * @return
     */
    private List<Map<String, Object>> buildTechiModelDatas(Sheet sheet) {
        List<Map<String, Object>> list = new ArrayList<>();
        if (sheet.getPhysicalNumberOfRows() == 0 || sheet.getRow(0) == null) {
            return list;
        }
        short lastCellNum = sheet.getRow(0).getLastCellNum();

        // 解析Excel
        int rows = sheet.getLastRowNum() + 1;
        // 从第2行开始解析数据 index=1
        int index = 1;
        for (int i = 1; i < rows; i++) {
            Row row = sheet.getRow(i);
            if (isEmptyRow(row)) {
                continue;
            }
            int j = 0;
            Map<String, Object> map = new HashMap<>();
            map.put("index", index++);

            String city = org.apache.commons.lang3.StringUtils.trimToEmpty(getStringCellValue(row.getCell(j++)));
            map.put("city", city);

            String county = org.apache.commons.lang3.StringUtils.trimToEmpty(getStringCellValue(row.getCell(j++)));
            map.put("county", county);

            String township = org.apache.commons.lang3.StringUtils.trimToEmpty(getStringCellValue(row.getCell(j++)));
            map.put("township", township);

            String village = org.apache.commons.lang3.StringUtils.trimToEmpty(getStringCellValue(row.getCell(j++)));
            map.put("village", village);

            String ditchName = org.apache.commons.lang3.StringUtils.trimToEmpty(getStringCellValue(row.getCell(j++)));
            map.put("ditchName", ditchName);

            String dangerDistrictName = org.apache.commons.lang3.StringUtils.trimToEmpty(getStringCellValue(row.getCell(j++)));
            map.put("dangerDistrictName", dangerDistrictName);

            String riskLevel = org.apache.commons.lang3.StringUtils.trimToEmpty(getStringCellValue(row.getCell(j++)));
            map.put("riskLevel", riskLevel);

            String household = org.apache.commons.lang3.StringUtils.trimToEmpty(getStringCellValue(row.getCell(j++)));
            map.put("household", household);

            String people = org.apache.commons.lang3.StringUtils.trimToEmpty(getStringCellValue(row.getCell(j++)));
            map.put("people", people);

            String lgtd = org.apache.commons.lang3.StringUtils.trimToEmpty(getStringCellValue(row.getCell(j++)));
            map.put("lgtd", lgtd);

            String lttd = org.apache.commons.lang3.StringUtils.trimToEmpty(getStringCellValue(row.getCell(j++)));
            map.put("lttd", lttd);

            String preparation1 = org.apache.commons.lang3.StringUtils.trimToEmpty(getStringCellValue(row.getCell(j++)));
            map.put("preparation1", preparation1);

            String preparation3 = org.apache.commons.lang3.StringUtils.trimToEmpty(getStringCellValue(row.getCell(j++)));
            map.put("preparation3", preparation3);

            String preparation6 = org.apache.commons.lang3.StringUtils.trimToEmpty(getStringCellValue(row.getCell(j++)));
            map.put("preparation6", preparation6);

            String immediately1 = org.apache.commons.lang3.StringUtils.trimToEmpty(getStringCellValue(row.getCell(j++)));
            map.put("immediately1", immediately1);

            String immediately3 = org.apache.commons.lang3.StringUtils.trimToEmpty(getStringCellValue(row.getCell(j++)));
            map.put("immediately3", immediately3);

            String immediately6 = org.apache.commons.lang3.StringUtils.trimToEmpty(getStringCellValue(row.getCell(j++)));
            map.put("immediately6", immediately6);
            list.add(map);
        }
        return list;
    }


    public boolean isEmptyRow(Row row) {
        if (row == null || row.toString().isEmpty()) {
            return true;
        } else {
            Iterator<Cell> it = row.iterator();
            boolean isEmpty = true;
            while (it.hasNext()) {
                Cell cell = it.next();
                if (cell != null && !"".equals(cell.toString())) {
                    isEmpty = false;
                    break;
                }
            }
            return isEmpty;
        }
    }

    /**
     * 获取单元格数据内容为字符串类型的数据
     *
     * @param cell Excel单元格
     * @return String 单元格数据内容
     */
    private String getStringCellValue(Cell cell) {
        if (cell == null) {
            return " ";
        }
        Object result = "";
        if (cell.getCellTypeEnum() != null) {
            if (cell.getCellTypeEnum().equals(CellType.STRING)) {
                result = cell.getStringCellValue();
            } else if (cell.getCellTypeEnum().equals(CellType.NUMERIC)) {
                if (HSSFDateUtil.isCellDateFormatted(cell)) {
                    Date date = cell.getDateCellValue();
                    result = timestampToString(date, DATE_FORMAT_PATTERN);
                } else {
                    // Only need one of these
                    DataFormatter fmt = new DataFormatter();
                    // Once per cell
                    result = fmt.formatCellValue(cell);
                    // result = cell.getNumericCellValue();
                }

            } else if (cell.getCellTypeEnum().equals(CellType.BOOLEAN)) {
                result = cell.getBooleanCellValue();
            } else if (cell.getCellTypeEnum().equals(CellType.FORMULA)) {
                // 设置单元格类型
                cell.setCellType(CellType.STRING);
                result = cell.getStringCellValue();
            } else if (cell.getCellTypeEnum().equals(CellType.ERROR)) {
                result = cell.getErrorCellValue();
            } else if (cell.getCellTypeEnum().equals(CellType.BLANK)) {
                result = "";
            }
        }
        if (org.apache.commons.lang3.StringUtils.isBlank(result.toString())
                || org.apache.commons.lang3.StringUtils.equalsIgnoreCase(result.toString(), "/")) {
            result = " ";
        }
        return result.toString();
    }

    public static final String DATE_FORMAT_PATTERN        	  = "yyyy/MM/dd";

    public static String timestampToString(Date date, String _formatter) {
        String dateString = "";

        if (date != null) {
            SimpleDateFormat formatter = new SimpleDateFormat(_formatter);
            dateString = formatter.format(date);
        }

        return dateString;
    }


    /**
     * 功能描述: 将请求参数批量new成对象
     * @Author: 王辉
     * @Date: 2024/5/11 9:23
     **/
    public static List<SsDangerareaWarn> batchRequestParametersIntoObjects(SsDangerAreaInfoExportDto ssDangerAreaInfoExportDto, Integer ids) {

        List<SsDangerareaWarn> ssDangerareaWarnList = new ArrayList<>();

        if (StringUtils.isNotBlank(ssDangerAreaInfoExportDto.getPreparation1())){
            SsDangerareaWarn ssDangerareaWarn1 = new SsDangerareaWarn();
            ssDangerareaWarn1.setDangerareaId(ids);
            ssDangerareaWarn1.setIntv(1);
            ssDangerareaWarn1.setType("PREPARE");
            ssDangerareaWarn1.setWarn(Double.valueOf(ssDangerAreaInfoExportDto.getPreparation1()));
            ssDangerareaWarnList.add(ssDangerareaWarn1);
        }
        // 雨量预警指标-准备转移-3小时
        if (StringUtils.isNotBlank(ssDangerAreaInfoExportDto.getPreparation3())){
            SsDangerareaWarn ssDangerareaWarn3 = new SsDangerareaWarn();
            ssDangerareaWarn3.setDangerareaId(ids);
            ssDangerareaWarn3.setIntv(3);
            ssDangerareaWarn3.setType("PREPARE");
            ssDangerareaWarn3.setWarn(Double.valueOf(ssDangerAreaInfoExportDto.getPreparation3()));
            ssDangerareaWarnList.add(ssDangerareaWarn3);
        }
        // 雨量预警指标-准备转移-6小时
        if (StringUtils.isNotBlank(ssDangerAreaInfoExportDto.getPreparation6())){
            SsDangerareaWarn ssDangerareaWarn6 = new SsDangerareaWarn();
            ssDangerareaWarn6.setDangerareaId(ids);
            ssDangerareaWarn6.setIntv(6);
            ssDangerareaWarn6.setType("PREPARE");
            ssDangerareaWarn6.setWarn(Double.valueOf(ssDangerAreaInfoExportDto.getPreparation6()));
            ssDangerareaWarnList.add(ssDangerareaWarn6);
        }

        // 雨量预警指标-立即转移-1小时
        if (StringUtils.isNotBlank(ssDangerAreaInfoExportDto.getImmediately1())){
            SsDangerareaWarn prepare1 = new SsDangerareaWarn();
            prepare1.setDangerareaId(ids);
            prepare1.setIntv(1);
            prepare1.setType("IMMEDIATELY");
            prepare1.setWarn(Double.valueOf(ssDangerAreaInfoExportDto.getImmediately1()));
            ssDangerareaWarnList.add(prepare1);
        }
        // 雨量预警指标-立即转移-3小时
        if (StringUtils.isNotBlank(ssDangerAreaInfoExportDto.getImmediately3())){
            SsDangerareaWarn prepare3 = new SsDangerareaWarn();
            prepare3.setDangerareaId(ids);
            prepare3.setIntv(3);
            prepare3.setType("IMMEDIATELY");
            prepare3.setWarn(Double.valueOf(ssDangerAreaInfoExportDto.getImmediately3()));
            ssDangerareaWarnList.add(prepare3);
        }
        // 雨量预警指标-立即转移-6小时
        if (StringUtils.isNotBlank(ssDangerAreaInfoExportDto.getImmediately6())){
            SsDangerareaWarn prepare6 = new SsDangerareaWarn();
            prepare6.setDangerareaId(ids);
            prepare6.setIntv(6);
            prepare6.setType("IMMEDIATELY");
            prepare6.setWarn(Double.valueOf(ssDangerAreaInfoExportDto.getImmediately6()));
            ssDangerareaWarnList.add(prepare6);
        }

        return ssDangerareaWarnList;
    }
}

