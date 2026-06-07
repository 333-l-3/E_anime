package com.example.demo.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Component
public class RedisUtil {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // ========== 原有方法 ==========

    public void set(String key, Object value) {
        try {
            String json = objectMapper.writeValueAsString(value);
            stringRedisTemplate.opsForValue().set(key, json);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("序列化失败", e);
        }
    }

    public void set(String key, Object value, long timeout, TimeUnit unit) {
        try {
            String json = objectMapper.writeValueAsString(value);
            stringRedisTemplate.opsForValue().set(key, json, timeout, unit);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("序列化失败", e);
        }
    }

    public <T> T get(String key, Class<T> clazz) {
        String json = stringRedisTemplate.opsForValue().get(key);
        if (json == null) {
            return null;
        }
        try {
            return objectMapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("反序列化失败", e);
        }
    }

    public String getString(String key) {
        return stringRedisTemplate.opsForValue().get(key);
    }

    public void setString(String key, String value) {
        stringRedisTemplate.opsForValue().set(key, value);
    }

    public void setString(String key, String value, long timeout, TimeUnit unit) {
        stringRedisTemplate.opsForValue().set(key, value, timeout, unit);
    }

    public boolean delete(String key) {
        return Boolean.TRUE.equals(stringRedisTemplate.delete(key));
    }

    public boolean hasKey(String key) {
        return Boolean.TRUE.equals(stringRedisTemplate.hasKey(key));
    }

    public boolean expire(String key, long timeout, TimeUnit unit) {
        return Boolean.TRUE.equals(stringRedisTemplate.expire(key, timeout, unit));
    }

    public Set<String> getKeys(String pattern) {
        return stringRedisTemplate.keys(pattern);
    }

    // ========== 新增方法（使用 stringRedisTemplate 操作 List）==========

    /**
     * 列表：左侧插入（值会序列化为 JSON 字符串）
     */
    public Long leftPush(String key, Object value) {
        try {
            String json = objectMapper.writeValueAsString(value);
            return stringRedisTemplate.opsForList().leftPush(key, json);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("序列化失败", e);
        }
    }

    /**
     * 列表：右侧插入
     */
    public Long rightPush(String key, Object value) {
        try {
            String json = objectMapper.writeValueAsString(value);
            return stringRedisTemplate.opsForList().rightPush(key, json);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("序列化失败", e);
        }
    }

    /**
     * 列表：删除指定值（count=0 表示删除所有匹配的值）
     */
    public Long removeFromList(String key, Object value) {
        try {
            String json = objectMapper.writeValueAsString(value);
            return stringRedisTemplate.opsForList().remove(key, 0, json);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("序列化失败", e);
        }
    }

    /**
     * 列表：截取指定范围（保留 start 到 end 之间的元素）
     */
    public void trimList(String key, long start, long end) {
        stringRedisTemplate.opsForList().trim(key, start, end);
    }

    /**
     * 列表：获取指定范围的值（返回泛型对象列表）
     */
    public <T> List<T> getList(String key, long start, long end, Class<T> clazz) {
        List<String> jsonList = stringRedisTemplate.opsForList().range(key, start, end);
        if (jsonList == null || jsonList.isEmpty()) {
            return List.of();
        }
        return jsonList.stream()
                .map(json -> {
                    try {
                        return objectMapper.readValue(json, clazz);
                    } catch (JsonProcessingException e) {
                        throw new RuntimeException("反序列化失败", e);
                    }
                })
                .collect(Collectors.toList());
    }

    /**
     * 列表：获取指定范围的值（返回原始 JSON 字符串列表）
     */
    public List<String> getListAsString(String key, long start, long end) {
        return stringRedisTemplate.opsForList().range(key, start, end);
    }


}