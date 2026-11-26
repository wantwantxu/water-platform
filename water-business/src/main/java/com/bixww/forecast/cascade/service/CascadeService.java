package com.bixww.forecast.cascade.service;


import com.bixww.forecast.cascade.dto.CascadeResultDTO;
import com.bixww.forecast.cascade.query.CascadeQuery;

import java.util.List;

public interface CascadeService {
    List<CascadeResultDTO> getResult(CascadeQuery query);
}
