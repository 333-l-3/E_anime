package com.example.demo.mapper;

import com.example.demo.entity.Anime;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface AnimeMapper {

    @Select("SELECT id, title, cover_url as coverUrl FROM anime")
    List<Anime> findAll();

    @Select("SELECT id, title, cover_url as coverUrl FROM anime WHERE id = #{id}")
    Anime findById(Long id);

    @Insert("INSERT INTO anime (title, cover_url) VALUES (#{title}, #{coverUrl})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Anime anime);

    @Delete("DELETE FROM anime WHERE id = #{id}")
    int deleteById(Long id);

    @Delete("DELETE FROM episode WHERE anime_id = #{animeId}")
    int deleteByAnimeId(Long animeId);

    @Update("UPDATE anime SET title = #{title}, cover_url = #{coverUrl} WHERE id = #{id}")
    int update(Anime anime);

}