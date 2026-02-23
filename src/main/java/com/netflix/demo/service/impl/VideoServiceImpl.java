package com.netflix.demo.service.impl;

import com.netflix.demo.dtos.request.VideoRequest;
import com.netflix.demo.dtos.responces.MessageResponce;
import com.netflix.demo.dtos.responces.PageResponce;
import com.netflix.demo.dtos.responces.VedioResponce;
import com.netflix.demo.dtos.responces.VideoStatsReponse;
import com.netflix.demo.entity.Video;
import com.netflix.demo.repo.UserRepository;
import com.netflix.demo.repo.VideoRepository;
import com.netflix.demo.service.VideoService;
import com.netflix.demo.util.PaginationUtils;
import com.netflix.demo.util.ServiceUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class VideoServiceImpl implements VideoService {
    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ServiceUtil serviceUtil;


    @Override
    public MessageResponce createVideoByAdmin(VideoRequest videoRequest) {

        Video video = new Video();
        video.setTitle(videoRequest.getTitle());
        video.setDescription(videoRequest.getDescription());
        video.setYear(videoRequest.getYear());
        video.setRating(videoRequest.getRating());
        video.setDuration(videoRequest.getDuration());
        video.setSrcUuid(videoRequest.getSrc());
        video.setPosterUuid(videoRequest.getPoster());
        video.setPublished(videoRequest.isPublished());
        video.setCategories(videoRequest.getCategories() != null ? videoRequest.getCategories() :
                List.of());
        videoRepository.save(video);
        return new MessageResponce("Video create successfully");
    }

    @Override
    public PageResponce<VedioResponce> getAllAdminVideos(int page, int size, String search) {

        final var pageable = PaginationUtils.createPageRequest(page, size, "id");
        Page<Video> videoPage;
        if (search != null && !search.trim().isEmpty()) {
            videoPage = videoRepository.searchVideos(search.trim(), pageable);
        } else {
            videoPage = videoRepository.findAll(pageable);
        }
        return PaginationUtils.toPageResponce(videoPage, VedioResponce::fromEntity);
    }

    @Override
    public MessageResponce upadateVideoByAdmin(Long id, VideoRequest videoRequest) {
        Video video = new Video();
        video.setId(id);
        video.setTitle(videoRequest.getTitle());
        video.setDescription(videoRequest.getDescription());
        video.setYear(videoRequest.getYear());
        video.setRating(videoRequest.getRating());
        video.setDuration(videoRequest.getDuration());
        video.setSrcUuid(videoRequest.getSrc());
        video.setPosterUuid(videoRequest.getPoster());
        video.setPublished(videoRequest.isPublished());
        video.setCategories(videoRequest.getCategories() != null ? videoRequest.getCategories() :
                List.of());
        videoRepository.save(video);
        return new MessageResponce("Video update successfully");
    }

    @Override
    public MessageResponce deleteVideoByAdmin(Long id) {

        if (videoRepository.existsById(id)) {
            throw new IllegalArgumentException("Video not found : " + id);
        }
        videoRepository.deleteById(id);
        return new MessageResponce("Video deleted successfully..");
    }

    @Override
    public MessageResponce toggleVideoPublishStatusByAdmin(Long id, boolean status) {

        Video video = serviceUtil.getVideoByIdOrThrow(id);
        video.setPublished(status);
        videoRepository.save(video);
        return new MessageResponce("Video publish status updated successfully..");
    }

    @Override
    public VideoStatsReponse getAdminStatus() {

        long totalVideo = videoRepository.count();
        long publishVideos = videoRepository.countPublishVideo();
        long totalDuration = videoRepository.getTotalDuration();
        return new VideoStatsReponse(totalVideo, publishVideos, totalDuration);
    }

    @Override
    public PageResponce<VedioResponce> getPublishedVideo(int page, int size, String search, String email) {

        final var pageable = PaginationUtils.createPageRequest(page, size, "id");
        Page<Video> videoPage = null;
        if (search != null && !search.trim().isEmpty()) {
            videoRepository.searchPublishedVideos(search.trim(), pageable);
        } else {
            videoPage = videoRepository.findPublishedVideos(pageable);
        }
        List<Video> videos = videoPage.getContent();
        Set<Long> watchList = Set.of();
        List<VedioResponce> vedioResponces = null;
        if (!videos.isEmpty()) {
            try {
                List<Long> videosIds = videos.stream().map(Video::getId).toList();
                userRepository.findWatchlistVideoIds(email, videosIds);
            } catch (Exception e) {
                watchList = Set.of();
            }

            Set<Long> finalWatchList = watchList;
            videos.forEach(video -> video.setIsInWatchList(finalWatchList.contains(video.getId())));
            vedioResponces = videos.stream()
                    .map(VedioResponce::fromEntity).toList();
        }

        return PaginationUtils.toPageResponse(videoPage, vedioResponces);
    }

    @Override
    public List<VedioResponce> getFeaturedVideos() {

        final var pageable = PageRequest.of(0, 5);
      List<Video>videoList= videoRepository.findRandomPublishedVideos(pageable);

      return videoList.stream().map(VedioResponce::fromEntity).toList();

    }
}


