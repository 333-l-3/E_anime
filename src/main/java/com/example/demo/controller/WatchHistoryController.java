package com.example.demo.controller;

import com.example.demo.common.RedisKeyPrefix;
import com.example.demo.entity.WatchHistory;
import com.example.demo.service.LoginService;
import com.example.demo.utils.RedisUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/history")
public class WatchHistoryController {

    @Autowired
    private LoginService loginService;

    @Autowired
    private RedisUtil redisUtil;          

    @Autowired
    private StringRedisTemplate stringRedisTemplate;  

    // 获取当前用户名
    private String getCurrentUserName(HttpServletRequest request) {
        String token = getTokenFromCookie(request);
        if (token == null) return null;
        return loginService.getUserNameByToken(token);
    }

    private String getTokenFromCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("token".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }

    // 观看进度
    @PostMapping("/report")
    public Map<String, Object> report(@RequestBody WatchHistory history, HttpServletRequest request) {
        String userName = getCurrentUserName(request);
        if (userName == null) {
            return Map.of("success", false, "message", "请先登录");
        }
        history.setUserName(userName);
        history.setLastUpdate(new Date());

        // 1. 存储播放进度
        String progressKey = RedisKeyPrefix.WATCH_PROGRESS + userName + ":episode:" + history.getEpisodeId();
        redisUtil.set(progressKey, history, 7, TimeUnit.DAYS);

        // 2. 存储观看历史列表
        String historyKey = RedisKeyPrefix.WATCH_HISTORY + userName;
        String historyValue = history.getAnimeId() + ":" + history.getEpisodeId() + ":" +
                history.getEpisodeNum() + ":" + (history.getAnimeTitle() != null ? history.getAnimeTitle() : "");

        // 使用 StringRedisTemplate 直接操作
        // 删除已存在的相同记录（避免重复）
        stringRedisTemplate.opsForList().remove(historyKey, 0, historyValue);
        // 插入到列表头部
        stringRedisTemplate.opsForList().leftPush(historyKey, historyValue);
        // 只保留最近 20 条
        stringRedisTemplate.opsForList().trim(historyKey, 0, 19);
        // 设置过期时间（30天）
        stringRedisTemplate.expire(historyKey, 30, TimeUnit.DAYS);

        return Map.of("success", true, "message", "记录成功");
    }

    // 获取最近观看历史
    @GetMapping("/recent")
    public Map<String, Object> recent(HttpServletRequest request) {
        String userName = getCurrentUserName(request);
        if (userName == null) {
            return Map.of("success", false, "message", "请先登录");
        }

        String historyKey = RedisKeyPrefix.WATCH_HISTORY + userName;
        List<String> list = stringRedisTemplate.opsForList().range(historyKey, 0, -1);

        List<Map<String, Object>> result = new ArrayList<>();
        if (list != null) {
            for (String item : list) {
                String cleanItem = item.startsWith("\"") && item.endsWith("\"") ? item.substring(1, item.length() - 1) : item;
                String[] parts = cleanItem.split(":");
                if (parts.length >= 3) {
                    try {
                        Map<String, Object> history = new HashMap<>();
                        history.put("animeId", Long.parseLong(parts[0]));
                        history.put("episodeId", Long.parseLong(parts[1]));
                        history.put("episodeNum", Integer.parseInt(parts[2]));
                        history.put("animeTitle", parts.length > 3 ? parts[3] : "");
                        result.add(history);
                    } catch (NumberFormatException e) {
                        System.err.println("解析历史记录失败: " + item);
                    }
                }
            }
        }

        return Map.of("success", true, "data", result);
    }

    // 获取播放进度
    @GetMapping("/progress")
    public Map<String, Object> getProgress(@RequestParam Long episodeId, HttpServletRequest request) {
        String userName = getCurrentUserName(request);
        if (userName == null) {
            return Map.of("success", false, "message", "请先登录");
        }

        String progressKey = RedisKeyPrefix.WATCH_PROGRESS + userName + ":episode:" + episodeId;
        WatchHistory history = redisUtil.get(progressKey, WatchHistory.class);

        if (history != null) {
            return Map.of("success", true,
                    "watchSecond", history.getWatchSecond(),
                    "duration", history.getDuration(),
                    "episodeNum", history.getEpisodeNum());
        }
        return Map.of("success", true, "watchSecond", 0);
    }

    // 清空观看历史
    @DeleteMapping("/clear")
    public Map<String, Object> clear(HttpServletRequest request) {
        String userName = getCurrentUserName(request);
        if (userName == null) {
            return Map.of("success", false, "message", "请先登录");
        }

        String historyKey = RedisKeyPrefix.WATCH_HISTORY + userName;
        stringRedisTemplate.delete(historyKey);
        return Map.of("success", true, "message", "清空成功");
    }
}