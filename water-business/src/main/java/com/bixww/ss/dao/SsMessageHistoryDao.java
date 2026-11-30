package com.bixww.ss.dao;

import com.bixww.ss.dto.SsMessageHistoryDto;
import com.bixww.ss.dto.SsWarnConfigDto;
import com.bixww.ss.query.SsMessageQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 功能描述:
 *
 * @Author: 王辉
 * @Date: 2024-06-21 16:22
 */
public interface SsMessageHistoryDao {

    List<SsMessageHistoryDto> list(@Param("queryParam") SsMessageQuery query);

    List<SsMessageHistoryDto> listTn(@Param("queryParam") SsMessageQuery query);
}
