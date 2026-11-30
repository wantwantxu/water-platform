package com.bixww.ss.service;

import com.bixww.ss.dto.SsSparePartsInfoDto;
import com.bixww.ss.model.SsSparePartsInfo;
import com.bixww.ss.query.SsBpbjQuery;
import com.bixww.ss.query.SsQuery;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public interface SsSparePartsInfoServive {

    /**
     * 条件查询
     * @param query
     * @return
     */
    List<SsSparePartsInfo> list(SsBpbjQuery query);

    /**
     * 添加
     * @param ssSparePartsInfoDto
     * @return
     */
    int save(SsSparePartsInfoDto ssSparePartsInfoDto);

    /**
     * 删除
     * @param query
     * @return
     */
    int delete(SsBpbjQuery query);

    /**
     * 修改
     * @param ssSparePartsInfoDto
     * @return
     */
    int update(SsSparePartsInfoDto ssSparePartsInfoDto);

    /**
     *删除多项
     */
    int deleteMultiple(ArrayList<String> ruleList);

    /**
     * excel导出
     * @param response
     * @param query
     */
    void exportData(HttpServletResponse response, SsBpbjQuery query);

    /**
     * 导入excel
     */
    Map<String,Object> importData(MultipartFile file);

}
