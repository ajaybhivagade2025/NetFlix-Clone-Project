package com.netflix.demo.service;

import com.netflix.demo.dtos.responces.MessageResponce;
import com.netflix.demo.dtos.responces.PageResponce;
import com.netflix.demo.dtos.responces.VedioResponce;

public interface WatchlistService {
    MessageResponce addToWatchlist(Long videoId, String email);
    MessageResponce removeFromWatchlist(String email, Long videoId);
    PageResponce<VedioResponce> getWatchlistPagination(String email, int page, int size, String search);

}
