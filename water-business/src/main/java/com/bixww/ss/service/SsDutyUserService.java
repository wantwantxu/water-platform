package com.bixww.ss.service;
import com.bixww.ss.model.SsDutyUser;
import com.bixww.ss.query.SsDutyQuery;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

public interface SsDutyUserService {
    List<SsDutyUser> list(SsDutyQuery query);

    Integer insertDutyUser(SsDutyUser query);

    Integer updateDutyUser(SsDutyUser user);

    /**
     * 删除
     * @param query
     * @return
     */
    int delete(SsDutyUser query);

    Integer deleteById(List<Integer> idList);


    void exportData(HttpServletResponse response, SsDutyQuery query);
}
