package com.bixww.sl.dao;


import com.bixww.business.abac.annotation.DataScope;
import com.bixww.sl.dto.StRsvrfcchBDto;

import java.util.List;

public interface StRsvrfcchBDao {



    @DataScope
    List<StRsvrfcchBDto> listType();
}
