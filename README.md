# 个人博客管理系统运行说明

## 项目结构
后端：`Spring Boot 4 + MyBatis-Plus + MySQL`
前端：`Vue 3 + Vite + Axios`

默认演示账号：

用户名：`admin`
密码：`admin123`

## 后端启动
要求：
- JDK 17
- MySQL 8.x
启动命令：
```bash
./mvnw spring-boot:run
```

## 前端启动
进入前端目录：
```bash
cd frontend
```
安装依赖：
```bash
npm install
```
启动开发环境：

```bash
npm run dev
```
生产构建：

```bash
npm run build
```
说明：

- 前端开发服务器默认地址：`http://localhost:5173`
- 已在 `frontend/vite.config.js` 中代理后端接口到 `http://localhost:8080`

## 关键目录

- 后端接口：`src/main/java/com/example/personalblogmanager/controller`
- 业务逻辑：`src/main/java/com/example/personalblogmanager/service`
- 数据初始化：`src/main/resources/schema.sql`
- 前端源码：`frontend/src`
