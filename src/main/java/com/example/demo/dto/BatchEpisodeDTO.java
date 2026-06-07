package com.example.demo.dto;

import lombok.Data;

@Data
public class BatchEpisodeDTO {
    private Long animeId;
    private Integer startNum;
    private Integer endNum;
    private String pathTemplate;
}