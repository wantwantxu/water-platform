package com.bixww.sl.dao;


import com.bixww.secure.abac.annotation.DataScope;
import com.bixww.sl.dto.StRsvrfcchBDto;

import java.util.List;

public interface StRsvrfcchBDao {



    @DataScope
    List<StRsvrfcchBDto> listType();
}
