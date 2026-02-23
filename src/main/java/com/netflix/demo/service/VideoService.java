package com.netflix.demo.service;

import com.netflix.demo.dtos.request.VideoRequest;
import com.netflix.demo.dtos.responces.MessageResponce;
import com.netflix.demo.dtos.responces.PageResponce;
import com.netflix.demo.dtos.responces.VedioResponce;
import com.netflix.demo.dtos.responces.VideoStatsReponse;
import jakarta.validation.Valid;

import java.util.List;

public interface VideoService {
    MessageResponce createVideoByAdmin(VideoRequest videoRequest);

    PageResponce<VedioResponce> getAllAdminVideos(int page, int size, String search);

    MessageResponce upadateVideoByAdmin(Long id, @Valid VideoRequest videoRequest);

    MessageResponce deleteVideoByAdmin(Long id);

    MessageResponce toggleVideoPublishStatusByAdmin(Long id,boolean value);

    VideoStatsReponse getAdminStatus();

    PageResponce<VedioResponce> getPublishedVideo(int page, int size, String search, String email);

    List<VedioResponce> getFeaturedVideos();
}
