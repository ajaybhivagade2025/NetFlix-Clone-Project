package com.netflix.demo.service.impl;

import com.netflix.demo.dtos.responces.MessageResponce;
import com.netflix.demo.dtos.responces.PageResponce;
import com.netflix.demo.dtos.responces.VedioResponce;
import com.netflix.demo.entity.Video;
import com.netflix.demo.repo.UserRepository;
import com.netflix.demo.repo.VideoRepository;
import com.netflix.demo.service.WatchlistService;
import com.netflix.demo.util.PaginationUtils;
import com.netflix.demo.util.ServiceUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

@Service
public class WatchlistServiceImpl implements WatchlistService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private ServiceUtil serviceUtil;



    @Override
    public MessageResponce addToWatchlist(Long videoId, String email) {

        final var user = serviceUtil.getUserByEmail(email);
        final var video = serviceUtil.getVideoByIdOrThrow(videoId);

        user.addToWatchList(video);
        userRepository.save(user);
        return new MessageResponce("User addes to watchlist successfully..");
    }

    @Override
    public MessageResponce removeFromWatchlist(String email, Long videoId) {

        final var user = serviceUtil.getUserByEmail(email);

        final var video = serviceUtil.getVideoByIdOrThrow(videoId);

        user.removeFromWatchList(video);
        userRepository.save(user);
        return new MessageResponce("Video remove from watchlist successfully..");

    }

    @Override
    public PageResponce<VedioResponce> getWatchlistPagination(String email, int page, int size, String search) {
        final var user = serviceUtil.getUserByEmail(email);
        final var pageable = PaginationUtils.createPageRequest(page, size);

        Page<Video>videosPage;

        if (search !=null && !search.trim().isEmpty()){
          videosPage=  userRepository.searchWatchlistUserId(user.getId(),search.trim(),pageable);
        }else {
          videosPage=userRepository.findWatchListByUserId(user.getId(),pageable);
        }
        return PaginationUtils.toPageResponce(videosPage,VedioResponce::fromEntity);
    }

}
