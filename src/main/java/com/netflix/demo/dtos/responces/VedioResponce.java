package com.netflix.demo.dtos.responces;

import com.netflix.demo.entity.Video;
import lombok.*;

import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@Setter
@Getter
@AllArgsConstructor
public class VedioResponce{

    private Long id;
    private String title;
    private String description;
    private Integer year;
    private String rating;
    private String src;
    private Integer duration;
    private String poster;
    private boolean published;
    private List<String> categoried;
    private Instant createdAt;
    private Instant updatedAt;
    private Boolean isInWatchList;

    public VedioResponce(Long id,
                         String title,
                         String description,
                         Integer year,
                         String rating,
                         String src,
                         Integer duration,
                         String poster,
                         boolean published,
                         List<String> categoried,
                         Instant createdAt,
                         Instant updatedAt
    ) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.year = year;
        this.rating = rating;
        this.src = src;
        this.duration = duration;
        this.poster = poster;
        this.published = published;
        this.categoried = categoried;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }


    public static VedioResponce fromEntity(Video video) {

        VedioResponce response = new VedioResponce();

        response.setId(video.getId());
        response.setDescription(video.getDescription());
        response.setTitle(video.getTitle());
        response.setYear(video.getYear());
        response.setRating(video.getRating());
        response.setSrc(video.getSrc());
        response.setDuration(video.getDuration());
        response.setPoster(video.getPoster());
        response.setPublished(video.isPublished());

/*
        // categories list convert
        if (video.getCategories() != null) {
            response.setCategoried(
                    video.getCategories()
                            .stream()
                            .map(category -> category.getName())
                            .toList()
            );
        }

        response.setCreatedAt(video.getCreatedAt());
        response.setUpdatedAt(video.getUpdatedAt());

        // Watchlist (default false, later you can set from service)
        response.setIsInWatchList(false);
*/

        if(video.getIsInWatchList()!=null){
            response.setIsInWatchList(video.getIsInWatchList());
        }
        return response;
    }




}
