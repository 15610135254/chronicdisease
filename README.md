# 慢性病管理系统 (Chronic Disease Management System)

本项目是一个基于前后端分离架构的慢性病管理系统，旨在辅助医疗机构对慢性病患者进行指标监测、预警提醒、病历管理及随访跟进。

## 项目分析

系统分为两个主要端点：
- **用户端 (患者)**：提供健康指标（血糖、血压、心率等）的录入、趋势图表查看、消息提醒及预约功能。
- **医护端 (管理员/医生)**：提供患者资料管理、动态生理指标监测、异常预警指挥控制、病历文书书写以及排班事务管理。

## 项目架构

为了保证项目标能够正常启动，以下是项目中最基础的文件结构。

### 核心文件目录
```text
chronicdisease/
├── pom.xml                        # 后端项目依赖管理 (Maven)
├── src/
│   ├── main/
│   │   ├── java/                  # Java 业务逻辑源码 (Spring Boot)
│   │   └── resources/
│   │       └── application.properties # 数据库及后端环境配置文件
├── frontend/
│   ├── package.json               # 前端项目依赖管理 (NPM)
│   ├── vite.config.js             # Vite 编译配置
│   └── src/                       # Vue 3 前端源码 (Vue + JavaScript)
└── README.md                      # 项目说明文档
```

## 部署与启动方式

### 1. 环境准备
- **Java**: JDK 17+
- **Node.js**: v16+
- **MySQL**: 8.0+
- **Maven**: 3.8+

### 2. 数据库配置
1. 在 MySQL 中创建名为 `chronicdisease_data` 的数据库。
2. 编辑 `src/main/resources/application.properties`，修改数据库连接信息：
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/chronicdisease_data?characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai
   spring.datasource.username=你的用户名
   spring.datasource.password=你的密码
   ```

### 3. 后端启动
在项目根目录下运行：
```bash
mvn spring-boot:run
```

### 4. 前端启动
1. 进入 `frontend` 目录：
   ```bash
   cd frontend
   ```
2. 安装依赖：
   ```bash
   npm install
   ```
3. 运行开发服务器：
   ```bash
   npm run dev
   ```

启动后，访问浏览器显示的本地地址（通常为 `http://localhost:5173`）即可进入系统。
