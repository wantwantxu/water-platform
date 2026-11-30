package com.bixww.ss.service;

import com.bixww.ss.dto.SsHexinzhouislandInfoDto;
import com.bixww.ss.model.SsHexinzhouislandInfo;
import com.bixww.ss.query.SsQuery;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public interface SsHexinzhouislandInfoService {

    /**
     * 条件查询
     * @param queryParam
     * @return
     */
    List<SsHexinzhouislandInfo> list(SsQuery queryParam);

    /**
     * 根据id删除
     * @param queryParam
     * @return
     */
    int deleteById(SsQuery queryParam);

    /**
     * 批量删除
     * @param ssidList
     * @return
     */

    int deleteMultiple(ArrayList<String> ssidList);

    /**
     * 添加
     * @param ssHexinzhouislandInfoDto
     * @return
     */
    int insert(SsHexinzhouislandInfoDto ssHexinzhouislandInfoDto);

    /**
     * 修改
     * @param ssHexinzhouislandInfoDto
     * @return
     */
    int update(SsHexinzhouislandInfoDto ssHexinzhouislandInfoDto);

    /**
     * 导出excel
     * @param response
     * @param query
     */
    void exportData(HttpServletResponse response, SsQuery query);

    /**
     * 导入excel
     */
    Map<String,Object> importData(MultipartFile file);
}
