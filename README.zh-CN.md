<div align="center">
  <img src="ev-pet-pc-web/public/favicon.svg" alt="EV Pet Logo" width="88" height="88" />
  <h1>EV Pet · AI 电子宠物</h1>
  <p><strong>治愈小岛：把日常照料、对话与成长变成温柔的陪伴。</strong></p>
  <p><a href="README.md">English</a> · <strong>简体中文</strong></p>
  <p>
    <img src="https://img.shields.io/badge/Java-17-367D62?logo=openjdk&logoColor=white" alt="Java 17" />
    <img src="https://img.shields.io/badge/Spring%20Boot-2.7.18-6DB33F?logo=springboot&logoColor=white" alt="Spring Boot 2.7.18" />
    <img src="https://img.shields.io/badge/Vue-3-367D62?logo=vuedotjs&logoColor=white" alt="Vue 3" />
    <img src="https://img.shields.io/badge/Vite-5-646CFF?logo=vite&logoColor=white" alt="Vite 5" />
    <img src="https://img.shields.io/badge/UniApp-H5%20%7C%20WeChat-367D62" alt="UniApp H5 and WeChat mini program targets" />
  </p>
  <p><a href="docs/FEATURES.md">图文功能手册</a> · <a href="docs/SETUP.md">部署与验收指南</a> · <a href="docs/UI_GUIDELINES.md">UI/UE 规范</a></p>
</div>

![EV Pet 治愈小岛 PC 首页（本地演示数据）](docs/screenshots/workspace.png)

*实际运行界面，使用隔离模拟 API；数据仅用于演示。*

---

## 项目概览

EV Pet 由 PC Web 用户端、运营管理后台、UniApp 移动端和统一 Spring Boot 后端组成。治愈小岛视觉体系采用原创小狐狸与一致的功能图标。用户可以照料虚拟宠物、与其对话、探索商店、参与成长与社交活动；运营人员通过独立管理端维护业务。

## 功能亮点

- **日常陪伴**：查看体力、饱食、心情；喂食、清洁、陪玩；查看等级和经验。
- **AI 对话**：携带宠物状态的对话与历史，可配置 AI 供应商，并提供降级回复。
- **成长与装扮**：进化、装扮工作室、背包、成就及打工页面；部分成长和装扮展示尚属示例。
- **商店与社交**：分类浏览、物品购买/装备/使用接口、好友、动态、排行榜与活动。
- **运营管理**：用户、物品、内容审核、公告、活动、报表、账号角色和配置；部分管理功能仍是原型或占位实现。
- **治愈小岛 UI**：PC、窄屏浏览器、移动 H5 与微信小程序目标统一品牌、23 枚原创共享线性图标。

## 截图与文档

| 内容 | 入口 |
| --- | --- |
| PC 工作台、聊天、成长、商店和装扮 | [图文功能手册](docs/FEATURES.md#pc-web-用户端) |
| 运营后台 | [运营工作台截图](docs/screenshots/admin-dashboard.png) |
| 移动 H5 | [移动端首页截图](docs/screenshots/mobile-home.png) |
| 安装、配置、API 和部署 | [部署与验收](docs/SETUP.md) |
| 品牌、布局及图标标准 | [UI/UE 规范](docs/UI_GUIDELINES.md) |

![运营管理后台（模拟数据）](docs/screenshots/admin-dashboard.png)

## 项目结构

| 目录 | 技术 / 职责 |
| --- | --- |
| `ev-pet-backend/` | Java 17、Spring Boot 2.7.18、MyBatis Plus 3.5.4、MySQL、Redis、JWT |
| `ev-pet-pc-web/` | Vue 3、Element Plus、Pinia、Axios、Vite 5 |
| `ev-pet-admin/` | Vue 3、Element Plus、Pinia、Axios、Vite 5 |
| `ev-pet-uniapp/` | UniApp Vue 3 入口、H5 / 微信小程序目标 |
| `docs/` | 图文手册、部署、UI 规范和本地实际浏览器截图 |

## 从源码运行

需要 JDK 17、Maven、MySQL 8.x、Redis、Node.js 18 或 20+；Web 客户端使用 npm 锁文件安装依赖。先准备经过核验的现有数据库结构和私有运行配置；仓库没有完整空库初始化脚本。

```bash
# 后端（首先配置隔离开发数据库）
cd ev-pet-backend
mvn spring-boot:run
```

分别在仓库根目录打开终端：

```bash
cd ev-pet-pc-web
npm ci
npm run dev
# http://localhost:9081
```

```bash
cd ev-pet-admin
npm ci
npm run dev
# http://localhost:5177
```

两个 Web 端均将 `/api` 代理到 **19081** 后端端口。移动端用 HBuilderX 打开 `ev-pet-uniapp`；本机 HBuilderX 5.39 Vue 3 编译器已成功生成 H5 和微信小程序产物。原 npm CLI 依赖混搭仍需治理。详见 [部署与验收](docs/SETUP.md)。

> **验收状态：** 本地 Vite 生产构建、H5 与微信小程序编译、模拟接口浏览器页面检查通过。未验证生产后端、真实 AI 计费、小程序真机或支付。对外部署前需完成后台授权与凭据安全整改。

## 许可证

旧 README 曾标注 MIT，但当前仓库没有独立受版本控制的许可证文件，授权条款尚未核验。再分发前请由仓库所有者确认。
