package com.bixww.ss.service.impl;
import com.alibaba.excel.EasyExcel;
import com.bixww.ss.dto.SsDutyUserDto;
import com.bixww.ss.mapper.SsDutyUserMapper;
import com.bixww.ss.model.SsDutyUser;
import com.bixww.ss.query.SsDutyQuery;
import com.bixww.ss.service.SsDutyUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@Service
public class SsDutyUserServiceImpl implements SsDutyUserService {

    @Autowired
    private SsDutyUserMapper mapper;


    @Override
    public List<SsDutyUser> list(SsDutyQuery query) {
        return mapper.list(query);
    }

    @Override
    public Integer insertDutyUser(SsDutyUser user) {
        return mapper.insert(user);
    }

    @Override
    public Integer updateDutyUser(SsDutyUser user) {
        return mapper.updateById(user);
    }

    @Override
    public int delete(SsDutyUser query) {
        return mapper.deleteById(query.getId());
    }

    @Override
    public Integer deleteById(List<String> list) {
        return mapper.deleteBatchIds(list);
    }

    @Override
    public void exportData(HttpServletResponse response, SsDutyQuery query) {
        //设置下载信息
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
        String fileName = "SsDutyUser";
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        //查询数据库
        List<SsDutyUser> list= mapper.list(query);
        //调用方法进行写操作
        try {
            EasyExcel.write(response.getOutputStream(), SsDutyUserDto.class).sheet("SsDutyUser")
                    .doWrite(list);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
