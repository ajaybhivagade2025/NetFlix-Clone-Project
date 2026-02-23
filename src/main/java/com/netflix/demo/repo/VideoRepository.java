package com.netflix.demo.repo;

import com.netflix.demo.entity.Video;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VideoRepository extends JpaRepository<Video, Long> {


    @Query(
            "SELECT v FROM Video v WHERE "
            + "LOWER(v.title) LIKE LOWER (CONCAT('%',:search,'%'))OR "
            +"LOWER(v.description)LIKE LOWER(CONCAT('%',:search,'%'))"
    )
    Page<Video> searchVideos(@Param("search") String search, Pageable pageable);



    @Query("SELECT COUNT(v) FROM Video v WHERE v.published = true")
    long countPublishVideo();

    @Query("SELECT COALESECE(SUM(v.duration),0)FROM Video v")
    long getTotalDuration();

    @Query(
            "SELECT v FROM Video v WHERE v.published =true AND ("
            + "LOWER(v.title)LIKE LOWER(CONCAT('%',:search,'%'))OR "
                    +"LOWER(v.description)LIKE LOWER(CONCAT('%',:search,'%'))) "
            + "ORDER By v.createdAt DESC")
    Page<Video> searchPublishedVideos(@Param("search") String search, Pageable pageable);


    @Query("SELECT v FROM Video v WHERE v.published =true ORDER By v.createdAt DESC")
    Page<Video> findPublishedVideos(Pageable pageable);


    @Query(
            value = "SELECT v FROM videos v WHERE v.published = true ORDER BY FUNCTION('RAND')",
        nativeQuery = true
    )
    List<Video> findRandomPublishedVideos(PageRequest pageable);


}