package com.bixww.sl.service;

import com.bixww.sl.dto.StDayevRDto;
import com.bixww.sl.model.StDayevR;
import com.bixww.sl.query.StQuery;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public interface StDayevRService {

    /**
     * 条件查询
     * @param queryParam
     * @return
     */
    List<StDayevR> list(StQuery queryParam);

    /**
     * 根据id删除
     * @param queryParam
     * @return
     */
    int deleteById(StQuery queryParam);

    /**
     * 批量删除
     * @param stcdList
     * @return
     */

    int deleteMultiple(ArrayList<String> stcdList);

    /**
     * 添加
     * @param stDayevRDto
     * @return
     */
    int insert(StDayevRDto stDayevRDto);

    /**
     * 修改
     * @param stDayevRDto
     * @return
     */
    int update(StDayevRDto stDayevRDto);

    /**
     * 导出excel
     * @param response
     * @param query
     */
    void exportData(HttpServletResponse response, StQuery query);

    /**
     * 导入excel
     */
    Map<String,Object> importData(MultipartFile file);
}
