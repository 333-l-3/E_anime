package com.example.demo.entity;

import lombok.Data;
import java.util.Date;

@Data
public class WatchHistory {
    private Long userId;
    private Long animeId;
    private String animeTitle;
    private Long episodeId;
    private Integer episodeNum;
    private String videoPath;
    private String userName;
    private Integer watchSecond;
    private Integer duration;
    private Date lastUpdate;
}