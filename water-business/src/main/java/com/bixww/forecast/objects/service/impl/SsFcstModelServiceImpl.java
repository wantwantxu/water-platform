package com.bixww.forecast.objects.service.impl;


import com.bixww.forecast.objects.mapper.SsFcstModelMapper;
import com.bixww.forecast.objects.model.SsFcstModel;
import com.bixww.forecast.objects.service.SsFcstModelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class SsFcstModelServiceImpl implements SsFcstModelService {
    @Autowired
    private SsFcstModelMapper mapper;

    @Override
    public List<SsFcstModel> list() {
        return mapper.list();
    }
}
