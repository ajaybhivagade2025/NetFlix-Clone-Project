package com.netflix.demo.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.zaxxer.hikari.util.FastList;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "videos")
public class Video {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private String description;

    private String rating;

    private Integer year;

    @Column(name = "video_src")
    @JsonIgnore
    private String src;

    private Integer duration;

    @Column(name = "poster")
    @JsonIgnore
    private String poster;

    private boolean published=false;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "video_categories",joinColumns = @JoinColumn(name = "video_id"))
    @Column(name = "category")
    private List<String> categories =new ArrayList<>();

    @CreationTimestamp
    @Column(nullable = false,updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;

    @Column(name = "uuid_src")
    @JsonIgnore
    private String srcUuid;

    @Transient
    @JsonProperty("isInWatchList")
    private Boolean isInWatchList;


    private String posterUuid;

    @JsonProperty("src")
    public String getSrc(){
        if(srcUuid!=null && !srcUuid.isEmpty()){
            String baseUrl = ServletUriComponentsBuilder.fromCurrentContextPath().toUriString();
            return baseUrl + "/api/files/video/"+srcUuid;
        }
        return null;
    }

    @JsonProperty("poster")
    public String getPoster() {

        if(posterUuid !=null && !posterUuid.isEmpty()){

            String baseUrl = ServletUriComponentsBuilder.fromCurrentContextPath().toUriString();
            return baseUrl + "/api/files/video/"+posterUuid;
        }
        return null;
    }





}