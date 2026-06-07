# 动漫播放平台

基于Spring Boot的动漫播放平台项目。

## 项目结构

```
src/main/java/com/example/demo/
├── common          # 通用常量类
│   ├── RedisKeyPrefix.java
│   └── Result.java
├── config          # 配置类
│   ├── GlobalExceptionHandler.java
│   ├── LoginInterceptor.java
│   ├── VideoConfig.java
│   └── WebConfig.java
├── controller      # 接口控制器
│   ├── AnimeController.java
│   ├── AuthController.java
│   ├── EpisodeController.java
│   ├── LoginController.java
│   └── WatchHistoryController.java
├── dto             # 数据传输对象
│   └── BatchEpisodeDTO.java
├── entity          # 数据库实体
│   ├── Anime.java
│   ├── Episode.java
│   ├── Login.java
│   └── WatchHistory.java
├── mapper          # 数据库映射
│   ├── AnimeMapper.java
│   ├── EpisodeMapper.java
│   ├── LoginMapper.java
│   └── WatchHistoryMapper.java
├── service         # 业务层
│   └── LoginService.java
├── utils           # 工具类
│   └── RedisUtil.java
└── DemoApplication.java  # 启动入口

src/main/resources/
├── application.properties  # 应用配置
├── static/               # 静态资源
│   ├── favicon.ico
│   ├── index.html
│   ├── login.html
│   ├── major.html
│   ├── register.html
│   └── test.html
└── templates/            # 模板文件（暂无）
```

## 主要功能

- 用户登录/注册/登出（JWT Token认证）
- 动漫信息管理（增删查改）
- 剧集关联管理（按动漫ID查询/添加）
- 批量剧集添加功能
- 视频上传功能
- 观看历史记录与播放进度管理
- Redis会话缓存与Token生命周期管理
- 静态资源（视频/封面图）访问配置

## 技术栈

- Spring Boot 4.0.6
- MyBatis 4.0.1
- MySQL 5.7+
- Redis
- JWT Token认证
- Java 17
- Maven 3.6+

## 依赖配置

- spring-boot-starter-web: 核心Web功能
- spring-boot-starter-data-redis: Redis缓存支持
- mybatis-spring-boot-starter: MyBatis集成
- mysql-connector-j: MySQL驱动
- jackson-databind: JSON处理
- lombok: 简化代码

## 类功能详解

### common 包

#### [RedisKeyPrefix.java](common/RedisKeyPrefix.java)
定义Redis键名的常量类：
- `USER_TOKEN`: 存储用户登录Token的Redis键前缀
- `USER_INFO`: 存储用户信息缓存的Redis键前缀  
- `LOGIN_FAIL`: 存储登录失败次数的Redis键前缀
- `WATCH_HISTORY`: 存储用户观看历史的Redis键前缀
- `WATCH_PROGRESS`: 存储用户观看进度的Redis键前缀

#### [Result.java](common/Result.java)
统一响应结果包装类：
- `success()`: 创建成功响应
- `error()`: 创建错误响应
- 包含[code](common/Result.java#L9-L9)、[message](common/Result.java#L10-L10)、[data](common/Result.java#L11-L11)字段，用于统一API响应格式

### config 包

#### [VideoConfig.java](config/VideoConfig.java)
Web MVC配置类，用于配置静态资源路径：
- `addResourceHandlers()`: 配置视频和封面图片的资源映射路径

#### [WebConfig.java](config/WebConfig.java)
Web MVC配置类，用于注册拦截器：
- `addInterceptors()`: 注册[LoginInterceptor](config/LoginInterceptor.java)，对需要认证的接口进行权限控制

#### [LoginInterceptor.java](config/LoginInterceptor.java)
登录拦截器，用于验证用户登录状态：
- `preHandle()`: 在请求处理前验证token有效性
- `postHandle()`: 请求处理后的后置处理
- `afterCompletion()`: 请求完成后的清理工作

#### [GlobalExceptionHandler.java](config/GlobalExceptionHandler.java)
全局异常处理器，统一处理系统异常：
- `handleException()`: 捕获并处理所有未被捕获的异常
- 返回统一格式的错误响应

### controller 包

#### [AnimeController.java](controller/AnimeController.java)
动漫管理控制器，处理动漫列表、添加和删除操作：
- `list()`: GET请求/api/anime/list接口，返回所有动漫列表
- `add()`: POST请求/api/anime/add接口，添加新的动漫
- `delete()`: DELETE请求/api/anime/delete/{id}接口，根据ID删除动漫
- `resetAutoIncrement()`: 私有方法，重置表的自增ID为当前最大ID+1

#### [AuthController.java](controller/AuthController.java)
身份验证控制器，检查用户登录状态：
- `checkLoginStatus()`: GET请求/api/auth/status接口，检查用户登录状态并返回结果

#### [EpisodeController.java](controller/EpisodeController.java)
剧集管理控制器，提供剧集查询功能：
- `list()`: GET请求/api/episode/list接口，根据动漫ID查询对应的所有剧集
- `add()`: POST请求/api/episode/add接口，添加新的剧集
- `delete()`: DELETE请求/api/episode/delete/{id}接口，根据ID删除剧集
- `batchAdd()`: POST请求/api/episode/batch接口，批量添加剧集
- `uploadVideo()`: POST请求/api/episode/upload接口，上传视频文件
- `getFolderName()`: 私有方法，将动漫名称转换为文件夹名称

#### [LoginController.java](controller/LoginController.java)
用户登录控制器，处理登录、注册、登出等操作：
- `toLogin()`: GET请求跳转到登录页面
- `doLogin()`: POST请求处理用户登录逻辑，验证用户名密码并设置token
- `toRegister()`: GET请求跳转到注册页面
- `doRegister()`: POST请求处理用户注册逻辑
- `logout()`: GET请求处理用户登出逻辑，清除token和cookie
- `getTokenFromCookie()`: 从HTTP请求中获取token的私有辅助方法

#### [WatchHistoryController.java](controller/WatchHistoryController.java)
观看历史控制器，处理观看记录和播放进度：
- `report()`: POST请求/api/history/report接口，上报播放进度
- `recent()`: GET请求/api/history/recent接口，获取最近观看历史
- `getProgress()`: GET请求/api/history/progress接口，获取特定剧集的播放进度
- `clear()`: DELETE请求/api/history/clear接口，清空观看历史

### dto 包

#### [BatchEpisodeDTO.java](dto/BatchEpisodeDTO.java)
批量剧集数据传输对象：
- 包含[animeId](dto/BatchEpisodeDTO.java#L7-L7): 动漫ID
- 包含[startNum](dto/BatchEpisodeDTO.java#L8-L8): 起始剧集号
- 包含[endNum](dto/BatchEpisodeDTO.java#L9-L9): 结束剧集号
- 包含[pathTemplate](dto/BatchEpisodeDTO.java#L10-L10): 路径模板，用于批量添加剧集功能

### entity 包

#### [Login.java](entity/Login.java)
用户登录实体类：
- 包含[user](entity/Login.java#L7-L7)和[pwd](entity/Login.java#L8-L8)两个字段，用于存储用户名和密码

#### [Anime.java](entity/Anime.java)
动漫实体类：
- 包含[id](entity/Anime.java#L7-L7)、[title](entity/Anime.java#L8-L8)、[coverUrl](entity/Anime.java#L9-L9)三个字段，用于存储动漫的基本信息

#### [Episode.java](entity/Episode.java)
剧集实体类：
- 包含[id](entity/Episode.java#L7-L7)、[animeId](entity/Episode.java#L8-L8)、[videoPath](entity/Episode.java#L9-L9)三个字段，用于存储剧集信息

#### [WatchHistory.java](entity/WatchHistory.java)
观看历史实体类：
- 包含用户观看记录的详细信息，如动画ID、剧集ID、播放进度等

### mapper 包

#### [LoginMapper.java](mapper/LoginMapper.java)
用户数据访问接口：
- `findAll()`: 查询所有用户记录
- `findByUser()`: 根据用户名查询用户信息
- `insert()`: 插入新用户记录

#### [AnimeMapper.java](mapper/AnimeMapper.java)
动漫数据访问接口：
- `findAll()`: 查询所有动漫记录
- `findById()`: 根据ID查询特定动漫
- `insert()`: 插入新的动漫记录
- `deleteById()`: 根据ID删除动漫记录
- `deleteByAnimeId()`: 根据动漫ID删除所有相关剧集
- `update()`: 更新动漫信息

#### [EpisodeMapper.java](mapper/EpisodeMapper.java)
剧集数据访问接口：
- `findByAnimeId()`: 根据动漫ID查询对应的剧集列表
- `insert()`: 插入新的剧集记录
- `deleteById()`: 根据ID删除剧集记录
- `deleteByAnimeId()`: 根据动漫ID删除所有相关剧集
- `countByAnimeIdAndVideoPath()`: 根据动漫ID和视频路径统计记录数

#### [WatchHistoryMapper.java](mapper/WatchHistoryMapper.java)
观看历史数据访问接口：
- 提供观看历史记录的增删改查操作

### service 包

#### [LoginService.java](service/LoginService.java)
用户登录业务逻辑服务：
- `login()`: 处理用户登录逻辑，包括验证、生成token、防暴力破解等
- `validateToken()`: 验证用户token的有效性
- `getUserByToken()`: 根据token获取用户信息
- `logout()`: 处理用户登出，清除用户相关token
- `register()`: 处理用户注册逻辑
- `removeAllTokensForUser()`: 删除用户的所有现有token（私有方法）

### utils 包

#### [RedisUtil.java](utils/RedisUtil.java)
Redis工具类，提供对Redis的操作封装：
- `set()`: 存储对象到Redis（可设置过期时间）
- `get()`: 从Redis获取对象并反序列化
- `getString()`: 从Redis获取字符串
- `setString()`: 存储字符串到Redis（可设置过期时间）
- `delete()`: 删除Redis中的键值对
- `hasKey()`: 判断Redis中是否存在指定键
- `expire()`: 设置Redis键的过期时间
- `getKeys()`: 根据模式获取键集合