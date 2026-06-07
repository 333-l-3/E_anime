package com.example.demo.entity;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Episode {
    private Long id;
    private Long animeId;
    private String videoPath;
}