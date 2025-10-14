# 性能测试平台前端应用

## 项目简介

这是一个基于Vue 3和TypeScript的性能测试平台前端应用，提供了完整的用户界面来管理性能测试的全生命周期。

## 功能特性

- 仪表板：展示关键指标和统计数据
- 压测需求管理：创建、编辑、审批压测需求
- 压测任务管理：创建、执行、监控压测任务
- 场景配置管理：配置和管理测试场景
- 项目管理：管理测试项目信息

## 技术栈

- Vue 3 (Composition API)
- TypeScript
- Element Plus UI 组件库
- Vue Router
- Pinia 状态管理
- Axios HTTP 客户端
- Vite 构建工具

## 项目结构

```
src/
├── assets/          # 静态资源文件
├── components/      # 可复用组件
├── views/           # 页面组件
├── router/          # 路由配置
├── store/           # 状态管理
├── api/             # API 接口封装
├── types/           # TypeScript 类型定义
└── utils/           # 工具函数
```

## 快速开始

### 安装依赖

```bash
npm install
```

### 启动开发服务器

```bash
npm run dev
```

默认访问地址：http://localhost:3000 (如果3000端口被占用，会自动使用其他端口)

### 构建生产版本

```bash
npm run build
```

## API 接口

前端通过代理将API请求转发到后端服务，默认后端地址为：http://localhost:8080

## 页面路由

- `/` - 仪表板
- `/requirements` - 压测需求列表
- `/tasks` - 压测任务列表
- `/scenarios` - 场景配置列表
- `/projects` - 项目列表

## 开发说明

1. 组件开发遵循单文件组件(SFC)规范
2. 使用TypeScript提供类型安全
3. 使用Element Plus组件库构建界面
4. 通过Pinia进行状态管理
5. 使用Vue Router管理页面路由