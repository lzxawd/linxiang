# 邻享 - 社区闲置资源共享平台

邻享是一个面向社区或校园闲置物品共享场景的课程项目，包含用户端小程序、后台管理端、后端接口和数据库脚本。

## 项目结构

```text
backend/   Spring Boot 后端接口服务
admin/     Vue 3 + Vite 后台管理端
miniapp/   uni-app 用户端小程序
```

## 技术栈

- 后端：Spring Boot、Spring Security、JWT、MyBatis-Plus、MySQL
- 后台管理端：Vue 3、Vite、Element Plus、Axios、Pinia
- 小程序端：uni-app、Vue 3
- 工具：Postman、Git、MySQL

## 主要功能

- 用户注册登录、JWT 鉴权
- 闲置物品发布、图片上传、分类浏览
- 收藏、借用申请、订单流转
- 消息/聊天、评价、信用积分
- 后台审核、用户管理、订单管理和数据统计

## 运行说明

1. 导入 `backend/linxiang.sql` 初始化 MySQL 数据库。
2. 在本地配置数据库账号密码，或通过环境变量设置：

```bash
DB_USERNAME=root
DB_PASSWORD=your_password
JWT_SECRET=your_jwt_secret
```

3. 启动后端：

```bash
cd backend
mvn spring-boot:run
```

4. 启动后台管理端：

```bash
cd admin
npm install
npm run dev
```

5. 小程序端可使用 HBuilderX 或 uni-app 相关工具打开 `miniapp/` 目录运行。

## 说明

本仓库为课程项目与 AI 辅助开发实践整理版，已移除构建产物、上传文件和本地敏感配置。
