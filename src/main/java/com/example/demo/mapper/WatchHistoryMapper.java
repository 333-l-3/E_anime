package com.example.demo.mapper;

import com.example.demo.entity.WatchHistory;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface WatchHistoryMapper {

    @Insert("INSERT INTO watch_history (user_id, anime_id, episode_id, episode_num, video_path, watch_second, duration) " +
            "VALUES (#{userId}, #{animeId}, #{episodeId}, #{episodeNum}, #{videoPath}, #{watchSecond}, #{duration}) " +
            "ON DUPLICATE KEY UPDATE watch_second = #{watchSecond}, duration = #{duration}, last_update = NOW()")
    int upsert(WatchHistory history);

    @Select("SELECT * FROM watch_history WHERE user_id = #{userId} ORDER BY last_update DESC")
    List<WatchHistory> findByUserId(Long userId);

    @Select("SELECT w.* FROM watch_history w " +
            "INNER JOIN (SELECT MAX(id) as id FROM watch_history WHERE user_id = #{userId} GROUP BY anime_id) t " +
            "ON w.id = t.id ORDER BY w.last_update DESC")
    List<WatchHistory> findRecentByUserId(Long userId);

    // 查询用户对某动漫的观看记录
    @Select("SELECT * FROM watch_history WHERE user_id = #{userId} AND anime_id = #{animeId} ORDER BY episode_num")
    List<WatchHistory> findByUserIdAndAnimeId(@Param("userId") Long userId, @Param("animeId") Long animeId);

    @Delete("DELETE FROM watch_history WHERE id = #{id}")
    int deleteById(Long id);

    @Delete("DELETE FROM watch_history WHERE user_id = #{userId}")
    int deleteByUserId(Long userId);
}