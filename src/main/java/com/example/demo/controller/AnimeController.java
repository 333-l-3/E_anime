package com.example.demo.controller;

import com.example.demo.entity.Anime;
import com.example.demo.mapper.AnimeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.List;
import java.util.HashMap;

@RestController
@RequestMapping("/api/anime")
public class AnimeController {

    @Autowired
    private AnimeMapper animeMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/list")
    public List<Anime> list() {
        return animeMapper.findAll();
    }

    // 添加动漫
    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Anime anime) {
        Map<String, Object> result = new HashMap<>();
        try {
            animeMapper.insert(anime);
            result.put("success", true);
            result.put("message", "添加成功");
            result.put("data", anime);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    // 删除动漫并重置自增ID
    @DeleteMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            jdbcTemplate.update("DELETE FROM episode WHERE anime_id = ?", id);
            animeMapper.deleteById(id);
            resetAutoIncrement();
            result.put("success", true);
            result.put("message", "删除成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    // 重置 anime 表的自增ID
    private void resetAutoIncrement() {
        Integer maxId = jdbcTemplate.queryForObject(
                "SELECT COALESCE(MAX(id), 0) FROM anime",
                Integer.class
        );
        int nextId = (maxId != null ? maxId : 0) + 1;
        jdbcTemplate.execute("ALTER TABLE anime AUTO_INCREMENT = " + nextId);
    }
}