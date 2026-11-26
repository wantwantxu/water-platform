package com.bixww.video.ys.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bixww.video.ys.dao.VideoDeviceDao;
import com.bixww.video.ys.dto.VideoDeviceDto;
import com.bixww.video.ys.dto.VideoDeviceStcdDto;
import com.bixww.video.ys.mapper.VideoDeviceMapper;
import com.bixww.video.ys.mapper.VideoDeviceStcdMapper;
import com.bixww.video.ys.model.VideoDevice;
import com.bixww.video.ys.model.VideoDeviceStcd;
import com.bixww.video.ys.query.VideoQuery;
import com.bixww.video.ys.service.VideoDeviceService;
import com.bixww.xcommon.util.CollectionUtils;
import com.bixww.xcommon.util.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VideoDeviceServiceImpl implements VideoDeviceService {

    @Autowired
    private VideoDeviceMapper mapper;

    @Autowired
    private VideoDeviceDao dao;
    @Autowired
    private VideoDeviceStcdMapper videoDeviceStcdMapper;

    @Override
    public List<VideoDeviceDto> listByStcd(String stcd) {
        return dao.listByStcd(stcd);
    }

    @Override
    public List<VideoDeviceStcdDto> list(VideoQuery query) {
        List<VideoDevice> list = mapper.list(query);
        List<VideoDeviceStcdDto> videoDeviceStcdDtoList = new ArrayList<>();
        if(CollectionUtils.isNotEmpty(list)){
            videoDeviceStcdDtoList = list.stream().map(x -> {
                VideoDeviceStcdDto videoDeviceStcdDto = new VideoDeviceStcdDto();
                BeanUtils.copyProperties(x, videoDeviceStcdDto);
                List<VideoDeviceStcd> videoDeviceStcds = videoDeviceStcdMapper.selectList(new QueryWrapper<VideoDeviceStcd>().eq("video_device_id", x.getId()));
                if (CollectionUtils.isNotEmpty(videoDeviceStcds)) {
                    videoDeviceStcdDto.setStcd(videoDeviceStcds.get(0).getStcd());
                }
                return videoDeviceStcdDto;
            }).collect(Collectors.toList());
        }
        return videoDeviceStcdDtoList;
    }

    @Override
    public List<VideoDeviceDto> listByRvnm(VideoQuery query) {
        String stcd = dao.listByRvnm(query);
        if (StringUtils.isNotBlank(stcd)){
            return dao.listByStcd(stcd);
        }
        return null;
    }
}
