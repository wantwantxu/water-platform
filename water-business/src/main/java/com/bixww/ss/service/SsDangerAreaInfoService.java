package com.bixww.ss.service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.bixww.ss.dto.SsDangerAreaInfoExportDto;
import com.bixww.ss.model.SsDangerAreaInfo;
import com.bixww.ss.query.StQuery;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public interface SsDangerAreaInfoService {

    /**
     * 查询
     * @param stQuery
     * @return
     */
    IPage<SsDangerAreaInfo> getPage(StQuery stQuery);

    List<SsDangerAreaInfoExportDto> list(StQuery stQuery);


    int insert(SsDangerAreaInfoExportDto ssDangerAreaInfoExportDto);


    int delete(StQuery query);


    int update(SsDangerAreaInfoExportDto ssDangerAreaInfoExportDto);


    int deleteMultiple(ArrayList<String> shIdList);


    void exportData(HttpServletResponse response, StQuery query);


    Map<String,Object> importData(MultipartFile file);

}
