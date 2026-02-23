package com.netflix.demo.dtos.responces;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class VideoStatsReponse {

    private long totalVideos;
    private long publishedVideos;
    private long totalDuration;

}
