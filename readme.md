# 🎬 动漫播放平台

基于 Spring Boot + MyBatis + Redis + JWT 的轻量级动漫播放与管理系统。

## 📖 项目简介

本项目是一个功能完整的动漫点播平台，支持用户注册登录、动漫和剧集管理、视频文件上传、播放进度记录、观看历史等功能。适合个人或小规模内网部署使用。

## 🛠️ 技术栈

| 类别       | 技术                                      |
|-----------|-------------------------------------------|
| 后端框架   | Spring Boot 4.0.6                        |
| 数据库     | MySQL 5.7+                               |
| 持久层     | MyBatis 4.0.1                            |
| 缓存       | Redis                                     |
| 认证       | JWT (Token 存储在 Redis)                  |
| 前端       | HTML / CSS / 原生 JavaScript              |
| 构建工具   | Maven 3.6+                               |
| JDK        | Java 17                                   |

## 📁 项目结构
src/main/java/com/example/demo/
├── common/ # 常量、统一响应结果
├── config/ # 配置类（拦截器、静态资源映射、全局异常）
├── controller/ # 接口控制器
├── dto/ # 数据传输对象
├── entity/ # 数据库实体
├── mapper/ # MyBatis Mapper 接口
├── service/ # 业务逻辑层
├── utils/ # Redis 工具类等
└── DemoApplication.java

src/main/resources/
├── application.properties # 应用配置
└── static/ # 静态资源（HTML, CSS, JS 及上传的视频/封面）

text

## ⚙️ 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 5.7 或更高版本（需创建数据库 `test`）
- Redis（建议 6.x 或更高）
- 操作系统：Windows / Linux / macOS

## 🔧 配置文件

编辑 `src/main/resources/application.properties`：

```properties
# 应用名称
spring.application.name=demo

# 数据源配置
spring.datasource.url=jdbc:mysql://localhost:3306/test?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=你的数据库密码
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# MyBatis 驼峰映射（重要）
mybatis.configuration.map-underscore-to-camel-case=true

# Redis 配置
spring.data.redis.host=localhost
spring.data.redis.port=6379
# spring.data.redis.password=  若无密码则留空

# 文件上传大小限制
spring.servlet.multipart.max-file-size=500MB
spring.servlet.multipart.max-request-size=500MB

# 日志级别（可选）
logging.level.com.example.demo=INFO
🗄️ 数据库初始化
执行以下 SQL 创建所需表：

sql
-- 用户表
CREATE TABLE `login` (
  `id` bigint PRIMARY KEY AUTO_INCREMENT,
  `user` varchar(100) NOT NULL,
  `pwd` varchar(100) NOT NULL
);

-- 动漫表
CREATE TABLE `anime` (
  `id` bigint PRIMARY KEY AUTO_INCREMENT,
  `title` varchar(200) NOT NULL,
  `cover_url` varchar(500)
);

-- 剧集表
CREATE TABLE `episode` (
  `id` bigint PRIMARY KEY AUTO_INCREMENT,
  `anime_id` bigint NOT NULL,
  `video_path` varchar(500) NOT NULL
);

-- （可选）观看历史表（虽然本系统主要使用 Redis 存储，但也可以保留）
CREATE TABLE `watch_history` (
  `id` bigint PRIMARY KEY AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `anime_id` bigint NOT NULL,
  `episode_id` bigint NOT NULL,
  `watch_second` int DEFAULT 0,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
🚀 运行方法
1. 克隆项目
bash
git clone <你的仓库地址>
cd demo
2. 安装依赖并编译
bash
mvn clean install
3. 启动 Redis
确保 Redis 服务已启动（默认端口 6379）：

bash
redis-server   # Linux/macOS
# 或 Windows 下运行 redis-server.exe
4. 启动 MySQL
确保 MySQL 服务运行，并已创建数据库 test 及上述表结构。

5. 运行 Spring Boot 应用
在项目根目录执行：

bash
mvn spring-boot:run
或在 IDEA 中直接运行 DemoApplication.java。

6. 访问应用
前台播放页面：http://localhost:8080/index.html 或 http://localhost:8080/test.html

管理后台：http://localhost:8080/major.html（需要先登录）

登录注册：http://localhost:8080/login.html

📂 视频文件存放位置
项目使用相对路径存储视频和封面，默认目录结构如下（项目根目录下）：

text
项目根目录/
├── anime/
│   ├── videos/
│   │   ├── naruto/      # 对应动漫“火影忍者”
│   │   │   ├── 1.mp4
│   │   │   └── 2.mp4
│   │   ├── onepiece/    # 对应“海贼王”
│   │   └── ...
│   └── covers/          # 封面图片
│       ├── naruto.jpg
│       └── ...
注意：anime/ 文件夹需要手动创建，也可以通过后台上传功能自动生成。

🌐 主要接口
功能	方法	URL	说明
登录	POST	/login	表单参数 user, pwd
注册	POST	/register	表单参数 user, pwd
登出	GET	/logout	清除 Cookie 和 Redis Token
登录状态检查	GET	/api/auth/status	返回 {"isLoggedIn":true/false}
获取动漫列表	GET	/api/anime/list	返回所有动漫
添加动漫	POST	/api/anime/add	Body JSON {"title":"xxx","coverUrl":"xxx"}
删除动漫	DELETE	/api/anime/delete/{id}	同时删除其所有剧集
获取剧集列表	GET	/api/episode/list?animeId=1	按动漫 ID 查询
添加剧集	POST	/api/episode/add	Body JSON {"animeId":1,"videoPath":"videos/xx.mp4"}
删除剧集	DELETE	/api/episode/delete/{id}	删除单集
批量导入剧集	POST	/api/episode/batch	Body JSON {"animeId":1,"startNum":1,"endNum":12,"pathTemplate":"videos/naruto/{num}.mp4"}
上传视频文件	POST	/api/episode/upload	multipart/form-data，字段：file, animeId, episodeNum
上报观看进度	POST	/api/history/report	Body JSON 包含 animeId, episodeId, watchSecond 等
获取最近观看	GET	/api/history/recent	返回当前用户的观看历史
获取播放进度	GET	/api/history/progress?episodeId=1	返回 watchSecond 等
所有 /api/* 接口默认需要登录（除 /api/anime/list、/api/episode/list、/api/auth/status 外），未登录返回 401。

🖥️ 前端页面说明
index.html：简约首页，展示推荐动漫，集成登录状态按钮。

test.html：核心播放页面，包含动漫列表、剧集列表、视频播放器、观看历史侧边栏、续播提示。

major.html：管理后台，用于动漫/剧集增删和文件上传（需管理员登录）。

login.html / register.html：用户登录和注册页面。

❓ 常见问题
1. 视频无法播放（404）？
检查视频文件是否放置在正确的 anime/videos/ 子目录下。

检查数据库 video_path 字段是否以 videos/xxx/1.mp4 格式存储。

确认 VideoConfig.java 中的静态资源映射路径正确。

2. 登录后仍提示“请先登录”？
清除浏览器 Cookie 和缓存。

检查 Redis 中是否存在对应的 Token（keys user:token:*）。

确保前端 fetch 请求添加了 credentials: 'include'（代码中已通过代理实现）。

3. 批量导入剧集失败？
检查路径模板中的 {num} 占位符是否正确。

确认目标动漫 ID 存在。

查看后端日志是否有数据库错误（如重复集数）。

4. 上传视频文件大小超限？
在 application.properties 中增大 spring.servlet.multipart.max-file-size。

5. 如何重置管理员密码？
直接修改数据库 login 表中的 pwd 字段（未加密存储，直接写明文即可）。

📝 后续扩展建议
添加弹幕系统

实现搜索功能

增加收藏/追番列表

使用 OSS 存储视频文件

引入 HLS（m3u8）流媒体支持