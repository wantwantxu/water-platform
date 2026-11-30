package com.bixww.ss.service;

import com.bixww.ss.dto.SsMessageAudioDto;
import com.bixww.ss.query.SsQuery;

import java.util.ArrayList;
import java.util.List;

public interface SsMessageAudioService {

    List<SsMessageAudioDto> list(SsQuery query);

    int deleteMultiple(ArrayList<String> idList);

    int deleteByID(SsQuery query);

    int update(SsMessageAudioDto ssMessageAudioDto);

    int insert(SsMessageAudioDto ssMessageAudioDto);

    void connect(String simid);

    void configuration(String simid);
}
