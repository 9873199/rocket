# 🚀 火箭着陆游戏 (Rocket Landing Game)

一个基于Java Spring Boot + Vue 3的浏览器端火箭着陆模拟游戏。玩家控制火箭推力，在月球表面实现软着陆。

![游戏预览](https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Space%20rocket%20landing%20on%20moon%20surface%20with%20thruster%20flame%20game%20interface&image_size=landscape_16_9)

## ✨ 功能特性

- **真实物理模拟**: 月球重力(1.62m/s²)、推力、燃料消耗
- **实时通信**: WebSocket实现30fps状态同步
- **反作弊机制**: 服务端权威物理计算，防止客户端作弊
- **多用户支持**: 支持多个玩家同时在线游戏
- **排行榜系统**: H2数据库持久化存储前三名记录
- **实时仪表**: 高度、速度、燃料、推力实时显示
- **数据图表**: 高度-时间、速度-时间曲线可视化
- **多样控制**: 滑动条、快捷按钮、键盘快捷键

## 🎮 游戏玩法

### 目标
从500米高度开始，使用有限燃料(200kg)控制火箭，以**≤ 3 m/s**的速度安全着陆。

### 控制方式
| 操作 | 说明 |
|------|------|
| 滑动条 | 精确调整推力0-100% |
| 快捷按钮 | 0%/25%/50%/75%/100%一键切换 |
| **空格键** | 按住满推力，松开归零 |
| **W / w** | 推力+10% |
| **S / s** | 推力-10% |
| **0** | 推力归零 |

### 分数计算
```
得分 = 剩余燃料 × 10 + (最大高度 - 着陆高度)
```

## 🏗️ 技术架构

### 后端技术栈
- **框架**: Spring Boot 2.7.18
- **通信**: WebSocket (实时双向通信)
- **ORM**: Spring Data JPA
- **数据库**: H2 Database (文件持久化)
- **JDK**: 1.8+

### 前端技术栈
- **框架**: Vue 3
- **构建工具**: Vite
- **渲染**: Canvas API
- **样式**: 原生CSS

### 项目结构
```
rocket/
├── rocket-backend/          # Spring Boot 后端
│   ├── src/main/java/com/rocket/game/
│   │   ├── RocketLandingGameApplication.java  # 启动类
│   │   ├── model/
│   │   │   ├── GameState.java          # 游戏状态+物理引擎
│   │   │   └── LeaderboardEntry.java   # 排行榜实体
│   │   ├── repository/
│   │   │   └── LeaderboardRepository.java
│   │   ├── service/
│   │   │   └── LeaderboardService.java
│   │   ├── controller/
│   │   │   └── GameController.java     # REST接口
│   │   └── config/
│   │       ├── WebSocketConfig.java    # WebSocket配置
│   │       └── GameWebSocketHandler.java  # 消息处理器(核心)
│   └── src/main/resources/
│       └── application.properties
│
├── rocket-frontend/         # Vue 3 前端
│   ├── src/
│   │   ├── main.js          # 入口文件
│   │   └── App.vue          # 主组件(完整游戏界面)
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
│
├── docs/                    # 项目文档
│   ├── 设计文档.md          # 系统架构、物理积分、反作弊设计
│   ├── 用户手册.md          # 操作指南、游戏技巧
│   └── 测试报告.md          # 65个测试用例，100%通过
│
└── README.md
```

## 📋 快速开始

### 环境要求
- JDK 1.8+
- Maven 3.6+
- Node.js 16+
- npm 或 yarn

### 步骤1: 启动后端服务

```bash
cd rocket-backend

# 使用Maven启动
mvn spring-boot:run

# 或者先打包再运行
mvn clean package
java -jar target/rocket-landing-game-1.0.0.jar
```

后端服务将在 **http://localhost:8080** 启动

**验证后端**:
```bash
# 健康检查
curl http://localhost:8080/api/health
# 返回: OK

# H2数据库控制台 (可选)
# 浏览器访问: http://localhost:8080/h2-console
# JDBC URL: jdbc:h2:file:./data/rocketdb
# 用户名: sa
# 密码: (空)
```

### 步骤2: 启动前端服务

```bash
cd rocket-frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端服务将在 **http://localhost:3000** 启动

### 步骤3: 开始游戏

浏览器访问 **http://localhost:3000**

你将看到：
- 🚀 左侧: 火箭动画画布
- 🎮 下方: 推力控制面板
- 📊 右侧: 飞行仪表、实时图表、排行榜

## 🔧 配置说明

### 后端配置 (application.properties)
```properties
# 服务端口
server.port=8080

# H2数据库配置
spring.datasource.url=jdbc:h2:file:./data/rocketdb
spring.datasource.username=sa
spring.datasource.password=

# H2控制台
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

### 游戏物理参数 (可在GameState.java中调整)
```java
GRAVITY = 1.62;           // 月球重力 m/s²
MAX_THRUST = 5.0;         // 最大推力加速度 m/s²
INITIAL_ALTITUDE = 500.0; // 初始高度 m
INITIAL_FUEL = 200.0;     // 初始燃料 kg
SAFE_LANDING_VELOCITY = 3.0; // 安全着陆速度 m/s
FPS = 30.0;                // 更新帧率
```

### 前端配置 (vite.config.js)
```javascript
server: {
  port: 3000,
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true
    }
  }
}
```

## 🛡️ 反作弊机制

所有游戏逻辑在**服务端执行**，前端仅负责渲染和输入：

1. **服务端物理权威**: 所有物理计算在服务端执行，前端不计算
2. **时间间隔验证**: 防止客户端过快发送请求加速游戏
3. **参数范围验证**: 推力必须在0-100%范围内
4. **服务端自动更新**: 30fps主动广播，不依赖客户端请求
5. **会话隔离**: 每个连接独立状态，互不干扰

详细设计请参考 `docs/设计文档.md`

## 📊 排行榜系统

- **存储**: H2文件数据库，持久化存储
- **条件**: 只有成功着陆(速度≤3m/s)才会记录
- **排名**: 按分数降序，只显示前三名
- **自动更新**: 每次成功着陆后自动刷新

## 📖 相关文档

| 文档 | 内容 |
|------|------|
| [设计文档.md](docs/设计文档.md) | 系统架构、物理积分算法、反作弊机制详细设计 |
| [用户手册.md](docs/用户手册.md) | 完整操作指南、界面说明、游戏技巧、分数系统 |
| [测试报告.md](docs/测试报告.md) | 65个测试用例，覆盖功能、物理、通信、反作弊、并发、UI，通过率100% |

## 🔍 常见问题

**Q: 连接失败怎么办?**
```
确保后端服务已启动:
1. 检查8080端口是否被占用
2. 查看后端控制台是否有错误日志
3. 尝试重启后端服务
```

**Q: 前端无法连接WebSocket?**
```
检查:
1. 后端服务是否在localhost:8080
2. 浏览器控制台是否有CORS错误
3. 网络是否允许WebSocket连接
```

**Q: 数据存储在哪里?**
```
H2数据库文件位于:
rocket-backend/data/rocketdb.mv.db

删除此文件夹可重置排行榜数据。
```

**Q: 如何修改游戏参数?**
```
后端参数: rocket-backend/src/main/java/com/rocket/game/model/GameState.java
前端样式: rocket-frontend/src/App.vue 中的<style>部分
```

## 🧪 运行测试

### 手动功能测试
1. 启动前后端服务
2. 打开浏览器访问 http://localhost:3000
3. 验证连接状态显示"已连接"
4. 测试各种控制方式
5. 尝试成功着陆和坠毁场景
6. 验证排行榜是否更新

详细测试用例请参考 `docs/测试报告.md`

## 📝 开发说明

### 后端开发
```bash
cd rocket-backend

# 编译
mvn clean compile

# 测试
mvn test

# 打包
mvn clean package
```

### 前端开发
```bash
cd rocket-frontend

# 开发模式 (热重载)
npm run dev

# 构建生产版本
npm run build

# 预览生产版本
npm run preview
```

## 🔮 未来扩展

可能的功能增强：
- [ ] 添加音效和背景音乐
- [ ] 难度选择（地球重力/火星重力）
- [ ] 更多火箭皮肤和主题
- [ ] 成就系统
- [ ] 全球排行榜
- [ ] 多人对战模式
- [ ] 移动端响应式优化

## 📄 许可证

MIT License

## 🤝 贡献

欢迎提交 Issue 和 Pull Request！

---

**项目版本**: 1.0  
**最后更新**: 2026-05-05

---

**快速启动命令汇总**:
```bash
# 终端1 - 启动后端
cd rocket-backend
mvn spring-boot:run

# 终端2 - 启动前端
cd rocket-frontend
npm install
npm run dev

# 浏览器访问: http://localhost:3000
```
