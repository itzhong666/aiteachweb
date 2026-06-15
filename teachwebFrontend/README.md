# TeachWeb 前端系统

一个基于 Vue 3 + Vite 的在线教学管理平台前端项目，支持学生、教师和管理员三个角色，提供考试、作业、教学资源等功能。

## 项目概述

TeachWeb 是一个功能完整的教学管理系统，提供以下功能：

- **学生端**：参加考试、查看作业、错题本、个人信息管理
- **教师端**：创建课程、发布考试和作业、批改答题、教学资源管理
- **管理员端**：用户管理、考试管理、课程管理、资源管理

## 技术栈

- **框架**：Vue 3
- **构建工具**：Vite
- **路由**：Vue Router 4
- **状态管理**：Pinia
- **UI 组件库**：Element Plus
- **图表库**：ECharts
- **编辑器**：Mavon Editor、V-md-editor
- **HTTP 客户端**：Axios
- **数学公式**：KaTeX
- **其他**：Markdown-it、Marked

## 项目结构

```
src/
├── api/                    # API 接口
│   ├── admin.js           # 管理员接口
│   ├── student.js         # 学生接口
│   ├── teacher.js         # 教师接口
│   └── user.js            # 用户接口
├── assets/                # 静态资源
│   └── main.scss          # 全局样式
├── components/            # 可复用组件
├── router/                # 路由配置
│   └── index.js
├── stores/                # Pinia 状态管理
│   ├── examStore.js       # 考试状态
│   ├── token.js           # 令牌状态
│   └── userInfo.js        # 用户信息状态
├── utils/                 # 工具函数
│   └── request.js         # HTTP 请求工具
├── views/                 # 页面视图
│   ├── admin/             # 管理员页面
│   ├── student/           # 学生页面
│   ├── teacher/           # 教师页面
│   ├── Layout*.vue        # 布局组件
│   └── Login*.vue         # 登录页面
├── App.vue                # 根组件
└── main.js                # 入口文件
```

## 环境要求

- Node.js >= 14.0
- npm >= 6.0 或 yarn >= 1.22

## 安装步骤

1. **克隆项目**

```bash
git clone <repository-url>
cd teachwebFrontend
```

2. **安装依赖**

```bash
npm install
```

3. **启动开发服务器**

```bash
npm run dev
```

访问 `http://localhost:5173` 查看应用。

## 构建和部署

### 开发模式

```bash
npm run dev
```

### 生产构建

```bash
npm run build
```

构建文件将输出到 `dist` 目录。

### 预览生产构建

```bash
npm run preview
```

## IDE 推荐

- [Visual Studio Code](https://code.visualstudio.com/)
- [Volar](https://marketplace.visualstudio.com/items?itemName=Vue.volar) (禁用 Vetur)
- [Element Plus IntelliSense](https://marketplace.visualstudio.com/items?itemName=anweber.vscode-tidyhtml)

## 主要功能模块

### 学生功能
- 参加在线考试
- 查看个人成绩和反馈
- 管理错题本
- 查看教学资源
- 个人信息管理

### 教师功能
- 创建和管理课程
- 发布考试和作业
- 批改学生答题
- 发布教学资源
- 查看课程统计数据

### 管理员功能
- 用户管理（添加、删除、修改）
- 考试和课程管理
- 教学资源审核
- 系统统计和分析

## 配置说明

- **Vite 配置**：[vite.config.js](./vite.config.js)
- **Vue 配置**：项目使用默认配置，按需调整
- **环境变量**：在项目根目录创建 `.env` 文件配置 API 地址等

## 浏览器兼容性

- Chrome (最新版本)
- Firefox (最新版本)
- Safari (最新版本)
- Edge (最新版本)