package com.example.demo.service;

import com.example.demo.common.RedisKeyPrefix;
import com.example.demo.entity.Login;
import com.example.demo.mapper.LoginMapper;
import com.example.demo.utils.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class LoginService {

    @Autowired
    private LoginMapper loginMapper;

    @Autowired
    private RedisUtil redisUtil;

    private static final long TOKEN_EXPIRE_DAYS = 7;
    private static final int MAX_FAIL_COUNT = 5;
    private static final long LOCK_MINUTES = 30;

    public String login(String user, String pwd) {
       
        String failKey = RedisKeyPrefix.LOGIN_FAIL + user;
        String failCountStr = redisUtil.getString(failKey);
        int failCount = failCountStr != null ? Integer.parseInt(failCountStr) : 0;

        if (failCount >= MAX_FAIL_COUNT) {
            log.warn("用户 {} 已被锁定", user);
            return null;
        }

        // 查缓存
        String infoKey = RedisKeyPrefix.USER_INFO + user;
        Login login = redisUtil.get(infoKey, Login.class);

        // 查数据库
        if (login == null) {
            login = loginMapper.findByUser(user);
            if (login != null) {
                redisUtil.set(infoKey, login, 30, TimeUnit.MINUTES);
            }
        }

        // 验证密码
        if (login != null && pwd != null && pwd.equals(login.getPwd())) {
            redisUtil.delete(failKey);

            removeAllTokensForUser(user);

            // 生成新 Token
            String token = UUID.randomUUID().toString().replace("-", "");

            // Token 存 Redis
            Login tokenUser = new Login();
            tokenUser.setId(login.getId());
            tokenUser.setUser(login.getUser());
            tokenUser.setPwd(null);
            String tokenKey = RedisKeyPrefix.USER_TOKEN + token;
            redisUtil.set(tokenKey, tokenUser, TOKEN_EXPIRE_DAYS, TimeUnit.DAYS);


            return token;
        }

        // 失败
        failCount++;
        redisUtil.setString(failKey, String.valueOf(failCount), LOCK_MINUTES, TimeUnit.MINUTES);
        log.warn("用户 {} 登录失败，第 {} 次", user, failCount);
        return null;
    }
    
    /**
     * 删除用户的所有现有token
     */
    private void removeAllTokensForUser(String user) {
        // 查找用户相关的token
        Set<String> tokenKeys = redisUtil.getKeys(RedisKeyPrefix.USER_TOKEN + "*");
        if (tokenKeys != null && !tokenKeys.isEmpty()) {
            for (String key : tokenKeys) {
                Login tokenUser = redisUtil.get(key, Login.class);
                if (tokenUser != null && user.equals(tokenUser.getUser())) {
                    redisUtil.delete(key); 
                }
            }
        }
    }

    /** 验证 Token 有效性 */
    public boolean validateToken(String token) {
        if (token == null || token.isEmpty()) {
            return false;
        }
        String tokenKey = RedisKeyPrefix.USER_TOKEN + token;
        // 检查 Redis 中是否存在该 key，存在则说明 token 有效且未过期
        return redisUtil.hasKey(tokenKey);
    }

    /** 根据 Token 获取用户 */
    public Login getUserByToken(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        return redisUtil.get(RedisKeyPrefix.USER_TOKEN + token, Login.class);
    }

    /** 登出 */
    public void logout(String token) {
        if (token != null && !token.isEmpty()) {
            String tokenKey = RedisKeyPrefix.USER_TOKEN + token;
            Login tokenUser = redisUtil.get(tokenKey, Login.class);
            if (tokenUser != null) {
                removeAllTokensForUser(tokenUser.getUser());
            } else {               
                redisUtil.delete(tokenKey);
            }
        }
    }

    public boolean register(String user, String pwd) {
        Login existingUser = loginMapper.findByUser(user);
        if (existingUser != null) {
            return false;
        }
        Login newLogin = new Login();
        newLogin.setUser(user);
        newLogin.setPwd(pwd);
        loginMapper.insert(newLogin);
        return true;
    }

    public String getUserNameByToken(String token) {
        if (token == null || token.isEmpty()) return null;
        Login login = redisUtil.get(RedisKeyPrefix.USER_TOKEN + token, Login.class);
        return login != null ? login.getUser() : null;
    }



}