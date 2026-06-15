# TeachApp 后端系统

一个基于 Spring Boot 和 MyBatis-Plus 的教学管理平台后端项目。

## 📋 项目概述

TeachApp 是一个完整的教学管理解决方案后端系统，提供课程管理、学生管理、作业评估、在线答题等功能，集成了 AI 能力用于智能辅助教学。

## 🛠️ 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 17 | 编程语言 |
| Spring Boot | 3.4.0 | 核心框架 |
| Maven | 3.6+ | 构建工具 |
| MySQL | 8.0+ | 关系数据库 |
| Redis | 5.0+ | 缓存存储 |
| RabbitMQ | 3.8+ | 消息中间件 |
| MyBatis-Plus | 最新 | ORM 框架 |
| Swagger | 2.9.2 | API 文档 |
| JWT | 0.11.2 | 身份认证 |
| Apache POI | 5.4.0 | Excel 处理 |
| Spring AI | 最新 | AI 集成（阿里云通义千问） |

## 📁 项目结构

```
teachApp/
├── common/              # 🔧 公共模块
│   └── src/
│       ├── main/java/   # 工具类、公共接口
│       └── resources/   # 公共资源配置
│
├── model/               # 📦 数据模型模块
│   └── src/
│       ├── main/java/   # 实体类、DTO
│       └── resources/
│
├── server/              # 🚀 主服务模块
│   ├── src/main/
│   │   ├── java/com/itzhong/     # 业务逻辑、控制器
│   │   └── resources/
│   │       ├── application.yml   # 配置文件
│   │       └── mapper/           # MyBatis Mapper XML
│   ├── src/test/        # 测试代码
│   └── pom.xml
│
├── pom.xml              # 父 POM 配置
├── .gitignore           # Git 忽略规则
├── .env.example         # 环境变量示例
└── README.md            # 项目文档
```

## ⚙️ 系统要求

- **Java 17+** - 确保安装了 JDK 17 或更高版本
- **Maven 3.6+** - 依赖管理工具
- **MySQL 8.0+** - 关系数据库
- **Redis 5.0+** - 缓存服务
- **RabbitMQ 3.8+** - 消息中间件

## 🚀 快速开始

### 1️⃣ 克隆项目

```bash
git clone https://github.com/itzhong666/aiteachweb/teachApp.git
cd teachApp
```

### 2️⃣ 环境配置

#### 创建配置文件

```bash
# 复制配置示例文件
cp server/src/main/resources/application.yml.example server/src/main/resources/application-dev.yml
cp .env.example .env
```

#### 编辑配置文件 (application-dev.yml)

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/teachapp?serverTimezone=Asia/Shanghai&useUnicode=true&characterEncoding=utf-8
    username: teachapp
    password: your_password
  
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest
  
  data:
    redis:
      host: localhost
      port: 6379
      password: your_redis_password
```

#### 设置环境变量

```bash
# Linux/Mac
export OPENAI_API_KEY=your_aliyun_api_key
export SPRING_PROFILES_ACTIVE=dev

# Windows PowerShell
$env:OPENAI_API_KEY = "your_aliyun_api_key"
$env:SPRING_PROFILES_ACTIVE = "dev"
```

### 3️⃣ 初始化数据库

```bash
# 创建数据库
mysql -u root -p
> CREATE DATABASE teachapp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 导入初始化脚本（如果有）
# mysql -u root -p teachapp < init.sql
```

### 4️⃣ 构建项目

```bash
# 下载依赖并编译
mvn clean install
```

### 5️⃣ 启动应用

```bash
# 方式一：Maven 命令
cd server
mvn spring-boot:run

# 方式二：使用 IDE (IntelliJ IDEA)
# 右键项目 → Run → Edit Configurations → 添加主启动类

# 方式三：构建后运行 JAR
java -jar server/target/teachapp-server-1.0-SNAPSHOT.jar --spring.profiles.active=dev
```

### ✅ 验证启动

```bash
# 访问 Swagger 文档
http://localhost:8080/swagger-ui.html

# 或查看健康检查
curl http://localhost:8080/actuator/health
```

## 📚 模块说明

### common 模块
- **工具类** - 常用方法封装
- **常量和枚举** - 全局常量定义
- **异常处理** - 统一异常类
- **响应封装** - 统一响应格式

### model 模块
- **Entity** - 数据库实体类
- **DTO** - 数据传输对象
- **VO** - 视图对象
- **业务模型** - 领域模型

### server 模块
- **Controller** - RESTful API 接口
- **Service** - 业务逻辑层
- **ServiceImpl** - 业务逻辑实现
- **Mapper** - 数据访问层
- **Entity** - 数据库实体映射

## 🎯 主要功能

- ✅ 用户管理和身份认证
- ✅ 课程和班级管理
- ✅ 学生信息管理
- ✅ 作业发布和批改评估
- ✅ 在线答题系统
- ✅ 智能阅卷评分
- ✅ 成绩统计分析
- ✅ 错题本收集
- ✅ 用户操作审计日志
- ✅ 短信通知提醒
- ✅ AI 辅助教学


**最后更新**：2026年6月15日

⭐ 如果这个项目对你有帮助，请给个 Star！
