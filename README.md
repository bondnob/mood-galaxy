<div align="center">

# 🌌 情绪星系 Mood Galaxy

**将每一天的心情化作星辰，在宇宙中留下属于你的轨迹**

[![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)](https://www.java.com/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-green?logo=springboot)](https://spring.io/)
[![Vue.js](https://img.shields.io/badge/Vue.js-3.4-brightgreen?logo=vuedotjs)](https://vuejs.org/)
[![Three.js](https://img.shields.io/badge/Three.js-r160-black?logo=three.js)](https://threejs.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue?logo=mysql)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-MIT-purple)](LICENSE)

---

[在线体验](http://bondbond.top) · [报告 Bug](https://github.com/bondnob/mood-galaxy/issues) · [功能建议](https://github.com/bondnob/mood-galaxy/issues)

</div>

---

## ✨ 项目简介

**Mood Galaxy** 是一个将情绪日记与 3D 宇宙可视化相结合的创新平台。用户每天记录自己的心情，每一种情绪都会化作一颗独特的星星，日积月累在你的个人星系中绽放光彩。

> 你的情绪不是数据，而是星光。

### 🎯 核心特性

- 🌟 **3D 星系可视化** — 基于 Three.js 构建沉浸式星空场景，星星粒子系统 + 星云背景 + 飞行相机控制
- 🎨 **8 种情绪星星** — 每种情绪对应独特的颜色、大小和星体类型
- 📊 **数据统计分析** — ECharts 图表展示情绪分布、强度对比、30 天趋势
- 🕐 **情绪时间线** — 时间轴回溯你的每一段心情旅程
- 🏆 **成就系统** — 10 个成就勋章，激励持续记录
- 🔭 **社交探索** — 浏览公开星系，探索他人的情绪宇宙
- 🔒 **隐私保护** — 星系支持公开/私密切换，你的宇宙你做主

## 🎨 情绪映射

| 情绪 | 颜色 | 星星类型 | 色值 |
|:---:|:---:|:---:|:---:|
| 😮 喜悦 | 🟡 金色 | 明亮恒星 | `#FFD700` |
| 💖 爱 | 🩷 玫红 | 双子星 | `#FF69B4` |
| 🌊 平静 | 🩵 青蓝 | 温和脉冲星 | `#00CED1` |
| 🌍 悲伤 | 🔵 深蓝 | 暗淡矮星 | `#4169E1` |
| 🔥 愤怒 | 🔴 红色 | 爆发超新星 | `#FF4500` |
| 🌈 焦虑 | 🟣 紫色 | 闪烁星 | `#9370DB` |
| ✨ 惊喜 | 🟢 绿色 | 流星 | `#00FF7F` |
| ⭐ 希望 | ⚪ 白色 | 北极星 | `#FFFFF0` |

### 星星 3D 位置算法

```
角度(θ) = 由情绪类型决定（8 种情绪均分 360°）
距离(r) = 由记录时间决定（越近越靠近星系中心）
高度(y) = 由情绪强度决定（高强度更突出）
+ 随机偏移避免重叠
```

## 📸 功能展示

| 登录页面 | 3D 星系 |
|:---:|:---:|
| 宇宙主题动态星空背景 | Three.js 渲染的个人情绪星系 |
| 情绪记录 | 数据统计 |
| 8 种情绪 + 强度滑块 + 日记 | 饼图 / 柱状图 / 趋势线图 |

## 🛠️ 技术栈

### 后端

| 技术 | 版本 | 说明 |
|---|---|---|
| Java | 17 | 开发语言 |
| Spring Boot | 3.2 | 应用框架 |
| Spring Security | - | 安全认证 (JWT) |
| MyBatis-Plus | 3.5.5 | ORM 框架 |
| MySQL | 8.0 | 数据库 |
| Lombok | - | 简化代码 |

### 前端

| 技术 | 版本 | 说明 |
|---|---|---|
| Vue | 3.4 | 渐进式框架 |
| Vite | 5.0 | 构建工具 |
| Three.js | r160 | 3D 渲染引擎 |
| ECharts | 5.4 | 数据可视化 |
| Element Plus | 2.4 | UI 组件库 |
| Pinia | 2.1 | 状态管理 |
| Vue Router | 4.2 | 路由管理 |

## 📁 项目结构

```
mood-galaxy/
├── init.sql                            # 数据库初始化脚本
├── mood-galaxy-backend/                # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/java/com/moodgalaxy/
│       ├── MoodGalaxyApplication.java  # 启动类
│       ├── config/                     # 配置 (Security, JWT, CORS)
│       ├── controller/                 # 控制器 (6 个)
│       ├── entity/                     # 实体类 (5 个)
│       ├── mapper/                     # MyBatis Mapper
│       ├── service/                    # 业务逻辑 (5 个)
│       ├── dto/                        # 数据传输对象
│       ├── util/                       # JWT 工具
│       └── exception/                  # 全局异常处理
├── mood-galaxy-frontend/               # Vue 3 前端
│   ├── package.json
│   └── src/
│       ├── views/                      # 页面 (7 个)
│       ├── components/                 # 组件 (GalaxyScene, Navbar)
│       ├── stores/                     # Pinia Store
│       ├── api/                        # Axios 封装
│       └── assets/styles/              # 全局样式
└── nginx.conf                          # Nginx 配置示例
```

## 🚀 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- Node.js 16+
- MySQL 8.0+

### 1. 初始化数据库

```bash
mysql -u root -p < init.sql
```

### 2. 启动后端

```bash
cd mood-galaxy-backend

# 修改数据库连接信息 (src/main/resources/application.yml)
# spring.datasource.username / password

mvn spring-boot:run
```

后端默认运行在 `http://localhost:8080`

### 3. 启动前端

```bash
cd mood-galaxy-frontend
npm install
npm run dev
```

前端默认运行在 `http://localhost:5173`

### 4. 打开浏览器

访问 `http://localhost:5173`，注册账号即可开始记录情绪 🎉

## 🌐 生产部署

### 打包

```bash
# 后端
cd mood-galaxy-backend
mvn clean package -DskipTests

# 前端
cd mood-galaxy-frontend
npm run build
```

### Nginx 配置

```nginx
server {
    listen 80;
    server_name your-domain.com;
    root /path/to/mood-galaxy-frontend/dist;

    # API 反向代理
    location /api {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }

    # Vue Router History 模式
    location / {
        try_files $uri $uri/ /index.html;
    }
}
```

### 启动后端

```bash
nohup java -jar mood-galaxy-backend-1.0.0.jar > app.log 2>&1 &
```

## 📖 API 接口

| 方法 | 路径 | 说明 | 认证 |
|:---:|---|---|:---:|
| POST | `/api/auth/register` | 用户注册 | ❌ |
| POST | `/api/auth/login` | 用户登录 | ❌ |
| GET | `/api/auth/me` | 获取当前用户 | ✅ |
| POST | `/api/mood` | 创建情绪记录 | ✅ |
| GET | `/api/mood/list` | 分页查询记录 | ✅ |
| DELETE | `/api/mood/{id}` | 删除记录 | ✅ |
| GET | `/api/galaxy` | 获取我的星系数据 | ✅ |
| GET | `/api/galaxy/{userId}` | 获取他人星系（仅公开）| ✅ |
| PUT | `/api/galaxy/visibility` | 切换公开/私密 | ✅ |
| GET | `/api/statistics` | 获取统计数据 | ✅ |
| GET | `/api/achievement` | 获取成就列表 | ✅ |
| GET | `/api/explore/public` | 探索公开星系 | ✅ |

## 🗄️ 数据库设计

```
┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│     user     │     │     mood     │     │  mood_tag    │
├──────────────┤     ├──────────────┤     ├──────────────┤
│ id           │◄────│ user_id      │◄────│ mood_id      │
│ username     │     │ mood_type    │     │ tag          │
│ password     │     │ intensity    │     └──────────────┘
│ nickname     │     │ note         │
│ galaxy_name  │     │ position_xyz │     ┌──────────────┐
│ is_public    │     │ color        │     │  achievement │
└──────────────┘     │ size         │     ├──────────────┤
                     └──────────────┘     │ name         │
                                          │ description  │
                     ┌──────────────┐     │ icon         │
                     │user_achieve- │     │ condition    │
                     │    ment      │     └──────────────┘
                     ├──────────────┤
                     │ user_id      │
                     │ achievement  │
                     └──────────────┘
```

## 🤝 参与贡献

欢迎提交 Issue 和 Pull Request！

1. Fork 本仓库
2. 创建你的特性分支 (`git checkout -b feature/amazing-feature`)
3. 提交你的更改 (`git commit -m 'Add some amazing feature'`)
4. 推送到分支 (`git push origin feature/amazing-feature`)
5. 打开一个 Pull Request

## 📝 开源协议

本项目基于 [MIT](LICENSE) 协议开源。

---

<div align="center">

**如果这个项目对你有帮助，请给一个 ⭐ Star 支持一下！**

Made with ❤️ by [bondnob](https://github.com/bondnob)

</div>
