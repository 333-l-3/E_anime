package com.example.demo.controller;

import com.example.demo.entity.Anime;
import com.example.demo.entity.Episode;
import com.example.demo.mapper.AnimeMapper;
import com.example.demo.mapper.EpisodeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.example.demo.dto.BatchEpisodeDTO;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/episode")
public class EpisodeController {

    @Autowired
    private EpisodeMapper episodeMapper;

    @Autowired
    private AnimeMapper animeMapper;

    // 根据动漫ID查询所有剧集
    @GetMapping("/list")
    public List<Episode> list(@RequestParam Long animeId) {
        return episodeMapper.findByAnimeId(animeId);
    }

    // 添加剧集
    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Episode episode) {
        Map<String, Object> result = new HashMap<>();
        try {
            episodeMapper.insert(episode);
            result.put("success", true);
            result.put("message", "添加成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    // 删除剧集（根据剧集ID）
    @DeleteMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            episodeMapper.deleteById(id);
            result.put("success", true);
            result.put("message", "删除成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/batch")
    public Map<String, Object> batchAdd(@RequestBody BatchEpisodeDTO dto) {
        Map<String, Object> result = new HashMap<>();
        List<String> errors = new ArrayList<>();
        int successCount = 0;
        int failCount = 0;

        try {
            for (int num = dto.getStartNum(); num <= dto.getEndNum(); num++) {
                String videoPath = dto.getPathTemplate().replace("{num}", String.valueOf(num));
                int exists = episodeMapper.countByAnimeIdAndVideoPath(dto.getAnimeId(), videoPath);
                if (exists > 0) {
                    failCount++;
                    errors.add("第" + num + "集已存在");
                    continue;
                }

                Episode episode = new Episode();
                episode.setAnimeId(dto.getAnimeId());
                episode.setVideoPath(videoPath);
                episodeMapper.insert(episode);
                successCount++;
            }

            result.put("success", true);
            result.put("message", "批量导入完成");
            result.put("successCount", successCount);
            result.put("failCount", failCount);
            result.put("errors", errors);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/upload")
    public Map<String, Object> uploadVideo(
            @RequestParam("file") MultipartFile file,
            @RequestParam("animeId") Long animeId,
            @RequestParam("episodeNum") Integer episodeNum) {

        Map<String, Object> result = new HashMap<>();

        System.out.println("=== 上传开始 ===");
        System.out.println("animeId: " + animeId);
        System.out.println("episodeNum: " + episodeNum);
        System.out.println("file original name: " + file.getOriginalFilename());
        System.out.println("file size: " + file.getSize());

        try {
            Anime anime = animeMapper.findById(animeId);
            System.out.println("查询到的动漫: " + anime);

            if (anime == null) {
                result.put("success", false);
                result.put("message", "动漫不存在，ID: " + animeId);
                return result;
            }

            String folderName = getFolderName(anime.getTitle());
            System.out.println("folderName: " + folderName);

            String projectPath = System.getProperty("user.dir");
            String savePath = projectPath + "/anime/videos/" + folderName + "/";
            System.out.println("savePath: " + savePath);

            File dir = new File(savePath);
            if (!dir.exists()) {
                boolean created = dir.mkdirs();
                System.out.println("创建目录: " + created);
                if (!created) {
                    result.put("success", false);
                    result.put("message", "创建目录失败: " + savePath);
                    return result;
                }
            }

            String fileName = episodeNum + ".mp4";
            File targetFile = new File(savePath + fileName);
            file.transferTo(targetFile);
            System.out.println("文件保存到: " + targetFile.getAbsolutePath());

            String videoPath = "videos/" + folderName + "/" + fileName;
            Episode episode = new Episode();
            episode.setAnimeId(animeId);
            episode.setVideoPath(videoPath);
            episodeMapper.insert(episode);

            result.put("success", true);
            result.put("message", "上传成功");
            result.put("videoPath", videoPath);

            System.out.println("=== 上传成功 ===");
        } catch (Exception e) {
            System.out.println("=== 上传失败 ===");
            e.printStackTrace();
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    // 动漫名称转文件夹名
    private String getFolderName(String title) {
        Map<String, String> map = new HashMap<>();
        map.put("火影忍者", "naruto");
        map.put("海贼王", "onepiece");
        map.put("鬼灭之刃", "demon_slayer");
        map.put("迷宫干", "migonggan");

        if (map.containsKey(title)) {
            return map.get(title);
        }
        return title.replaceAll("[\\u4e00-\\u9fa5]", "").toLowerCase();
    }
}