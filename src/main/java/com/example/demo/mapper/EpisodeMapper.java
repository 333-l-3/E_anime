package com.example.demo.mapper;

import com.example.demo.entity.Episode;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface EpisodeMapper {

    @Select("SELECT * FROM episode WHERE anime_id = #{animeId}")
    List<Episode> findByAnimeId(Long animeId);

    @Insert("INSERT INTO episode (anime_id, video_path) VALUES (#{animeId}, #{videoPath})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Episode episode);

    @Delete("DELETE FROM episode WHERE id = #{id}")
    int deleteById(Long id);

    @Delete("DELETE FROM episode WHERE anime_id = #{animeId}")
    int deleteByAnimeId(Long animeId);

    @Select("SELECT COUNT(*) FROM episode WHERE anime_id = #{animeId} AND video_path = #{videoPath}")
    int countByAnimeIdAndVideoPath(@Param("animeId") Long animeId, @Param("videoPath") String videoPath);
}