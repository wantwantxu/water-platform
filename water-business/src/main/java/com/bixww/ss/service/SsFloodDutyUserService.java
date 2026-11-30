package com.bixww.ss.service;
import com.bixww.ss.dto.SsFloodDutyUserDto;
import com.bixww.ss.model.SsFloodDutyUser;
import com.bixww.ss.query.SsFloodDutyUserQuery;
import java.util.List;

public interface SsFloodDutyUserService {

    List<SsFloodDutyUserDto> list(SsFloodDutyUserQuery query);

    Integer insert(SsFloodDutyUser ssFloodDutyUser);

    Integer update(SsFloodDutyUser ssFloodDutyUser);

    /**
     * 删除
     * @param query
     * @return
     */
    int delete(SsFloodDutyUser query);

    Integer deleteById(List<Integer> idList);

    Integer bindGroup(SsFloodDutyUserQuery query);

}
