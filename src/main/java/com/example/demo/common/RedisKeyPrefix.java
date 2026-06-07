package com.example.demo.common;

public class RedisKeyPrefix {
    /** 登录 Token -> 用户信息 */
    public static final String USER_TOKEN = "user:token:";
    /** 用户名 -> 用户信息缓存 */
    public static final String USER_INFO = "user:info:";
    /** 登录失败次数 */
    public static final String LOGIN_FAIL = "login:fail:";
    /** 观看历史列表 */
    public static final String WATCH_HISTORY = "history:user:";
    /** 观看进度列表 */
    public static final String WATCH_PROGRESS = "progress:user:";
}