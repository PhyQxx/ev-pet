# EV Pet 部署、配置及验收

[返回中文首页](../README.zh-CN.md) · [English README](../README.md) · [图文功能手册](FEATURES.md) · [UI 规范](UI_GUIDELINES.md)

本文依据 2026-12-30 仓库的实际源码、构建配置和隔离测试产物编写。不会读取或公开已有数据库凭据、JWT、管理员密码、SSO 密钥、AI Key；以下配置均为占位说明。使用独立开发数据库、开发账号，不在日常或正式数据中写入合成记录。

## 1. 技术栈及运行环境

| 模块 | 源码依据 | 环境与入口 |
| --- | --- | --- |
| 后端 | `ev-pet-backend/pom.xml` | Java 17 / Maven 3.6+；Spring Boot 2.7.18，MyBatis Plus 3.5.4，jjwt 0.12.3，OkHttp 4.12.0 |
| 数据库 | `application.yml` / model / mapper | MySQL 8.x、Redis（环境隔离），数据库 `ev_pet`；完整空库建表脚本缺失 |
| PC | `ev-pet-pc-web/package.json`、`vite.config.js` | Vue 3、Element Plus、Pinia、Axios、Vite 5；Node 18 或 20+ |
| 运营 | `ev-pet-admin/package.json`、`vite.config.js` | 同为 Vue 3 + Vite 5；Node 18 或 20+ |
| 移动 | `ev-pet-uniapp/manifest.json`、`pages.json`、`App.vue`、`main.js` | UniApp Vue 3；本机 HBuilderX 5.39 编译 H5 和微信小程序 |

本机 Web 已安装 Vue 3.5.32、Vite 5.4.21、Element Plus 2.13.7、Pinia 2.3.1、Axios 1.15.0；以各自 `package-lock.json` 为实际可复现依赖依据，不要求安装最新版本。

| 服务 | 默认开发端口 / 路径 | 说明 |
| --- | --- | --- |
| 后端 | `http://localhost:19081` | 实际 application.yml 的端口 |
| PC Web | `http://localhost:9081` | 实际 PC Vite server.port（旧 README 8010 已不适用） |
| 管理后台 | `http://localhost:5177` | 实际管理 Vite server.port |
| 移动 H5 | 由 HBuilderX 运行时提供 | 前端源码 `utils/api.js` 当前为 `http://localhost:19081/api` |
| MySQL | 通常 3306 | 必须指定受控开发库 |
| Redis | 通常 6379 | 根据实际实例设置，勿暴露公网 |

## 2. 数据库初始化和运行配置

### 空库准备

MyBatis Plus 负责数据访问，不会自动生成所需全部表。当前仓库仅找到两个增量 SQL：

- `ev-pet-backend/src/main/resources/db/migration/V1__add_indexes.sql`：既有表索引增量。
- `ev-pet-backend/sql/20261008_sso_user_sso_id.sql`：既有用户表 SSO 字段变更。

二者都不能当作空库初始化脚本，且 POM 未发现 Flyway 自动迁移依赖。请先从授权开发环境导出**仅结构**的经过核验的 schema，确认所有列、索引、约束及增量版本，然后导入独立数据库。不要在生产库直接重复执行这些文件，也不要使用未经核对的示例建表方案。

模型上确认 15 个表：`users`、`pets`、`items`、`user_items`、`chat_messages`、`work_records`、`friends`、`posts`、`comments`、`achievements`、`user_achievements`、`activities`、`announcements`、`content_reviews`、`system_config`。管理员账号/角色持久化尚有 TODO，不据此假定完整表结构。索引 SQL 必须结合已有数据库实际字段检查。

### 后端环境变量

建议在 OpenIDEA 的 Spring Boot 运行/调试配置 → 环境变量中设置，或者在受控部署服务环境中注入，不写入 Git，也不要把真实值粘贴到文档。源配置具体字段为 `ev-pet-backend/src/main/resources/application.yml`。

| 变量 | 配置/用途 |
| --- | --- |
| `SPRING_DATASOURCE_URL` | Spring Boot 标准属性覆盖 `spring.datasource.url`，独立开发库 JDBC URL |
| `SPRING_DATASOURCE_USERNAME` | 最小权限的数据库用户 |
| `DB_PASSWORD` | 源配置明确引用的密码变量；也可用标准 `SPRING_DATASOURCE_PASSWORD` 属性覆盖 |
| `SPRING_REDIS_HOST` / `SPRING_REDIS_PORT` / `SPRING_REDIS_DATABASE` / `SPRING_REDIS_PASSWORD` | Boot 2.7 Redis 标准属性覆盖；源码存在 `spring.data.redis` 配置写法，须核实实际绑定，不假定其生效 |
| `SERVER_PORT` | Spring Boot 标准端口覆盖；默认 19081，变更后同步两个 Vite 代理和移动 API 地址 |
| `JWT_SECRET` | 源配置明确引用；使用随机强密钥，HMAC 至少 32 字节，不与其他服务共享 |
| `EVPET_ADMIN_USERNAME` | 管理员凭据，源码明确引用；未配置时管理员登录关闭 |
| `EVPET_ADMIN_PASSWORD` | 管理员强密码，不提交到仓库 |
| `SSO_ISSUER` | OIDC 提供方标识 |
| `SSO_CLIENT_ID` | 注册的 OIDC 客户端 ID |
| `SSO_CLIENT_SECRET` | OIDC 客户端保密凭据 |
| `SSO_FRONTEND_URI` | PC 前端合法回跳地址；和 SSO 服务端注册配置一致 |

示意（值需替换为隔离环境合法配置，不是在公网上使用的通用账号）：

```text
SPRING_DATASOURCE_URL=jdbc:mysql://127.0.0.1:3306/ev_pet_dev
SPRING_DATASOURCE_USERNAME=<development-user>
DB_PASSWORD=<development-db-password>
SPRING_REDIS_HOST=127.0.0.1
SPRING_REDIS_PORT=6379
SERVER_PORT=19081
JWT_SECRET=<private-random-32-byte-or-longer-secret>
EVPET_ADMIN_USERNAME=<restricted-admin>
EVPET_ADMIN_PASSWORD=<private-strong-password>
SSO_ISSUER=<authorized-issuer>
SSO_CLIENT_ID=<registered-client-id>
SSO_CLIENT_SECRET=<private-client-secret>
SSO_FRONTEND_URI=<registered-frontend-uri>
```

如暂不使用 SSO，按实际配置边界关闭或不启用相关入口，不尝试连接未经授权的身份服务。注意 Boot 2.7 与 Redis 属性的适配问题需在独立环境实际确认；当前 UI 验收未启动后端。

### AI 对话配置

实际 `ChatService` 与 `ConfigController` 读取 `system_config`，不是旧 README 的静态 MiniMax 配置。后台入口为 **账号权限 → AI 模型配置**：

| 键 | 含义 |
| --- | --- |
| `ai_api_type` | MiniMax 或 OpenAI 兼容类型 |
| `ai_api_url` | 经确认的供应商 HTTPS 请求地址 |
| `ai_model` | 已授权的实际模型 |
| `ai_api_key` | 私有密钥，不写入 README、源码、截图和日志 |

后端针对不同类型使用不同认证头并解析回复；具体供应商兼容性由实际 API 联验决定。未配置或失败时对话服务存在降级回复。当前管理员鉴权和配置读取有安全问题（下文），**先整改并限制访问，再保存真实密钥和测试连接**。连通性测试可能消耗供应商额度，不在本次验收中调用。

## 3. 本地运行

在项目根目录分别打开终端，或用 OpenIDEA 中实际项目启动配置。进入后端前先核对隔离库、Redis、端口和管理员变量，不默认连接生产实例。

```bash
cd ev-pet-backend
mvn spring-boot:run
```

```bash
cd ev-pet-pc-web
npm ci
npm run dev
# 默认 9081
```

```bash
cd ev-pet-admin
npm ci
npm run dev
# 默认 5177
```

两个 Vite 配置明确将 `/api` 代理到 `http://localhost:19081`；生产静态构建不使用开发代理。如后端运行端口不同，统一更新配置，不暴露开发服务。

移动端：用 HBuilderX 打开 `ev-pet-uniapp`，选择运行到浏览器或发行到 H5/微信小程序。当前 `manifest.json` 为 Vue 3 入口，已实测 HBuilderX 5.39。仓库旧 `package.json` 中 UniApp 3.x alpha 与部分 2.x 依赖混搭，旧 `npm run build:h5` 不能宣称已在纯 npm 环境验证。真机的 localhost 指向自身，需要使用授权、可访问的 HTTPS API 地址及微信小程序合法域名和 AppID；生产构建前确认环境切换，不直接使用开发地址。此次截图使用仅本机回环的 API fixture，没有修改正式 API 地址。

## 4. 构建与部署

后端构建（此文档阶段未重新运行 Maven，也没有连接数据库）：

```bash
cd ev-pet-backend
mvn clean package
java -jar target/ev-pet-backend-1.0.0.jar
```

PC/后台分别构建：

```bash
cd ev-pet-pc-web
npm ci
npm run build
# dist/
```

```bash
cd ev-pet-admin
npm ci
npm run build
# dist/
```

两个 dist 目录分别部署为独立站点。下面是 Nginx 的开发者参考写法，所有域名、路径、上游端口都需实际替换并校验；后台站点须在受控网络中，不能以反向代理当作授权。启用 TLS，明确 CORS 信任来源。

```nginx
server {
    listen 80;
    server_name pet.example.invalid;
    root /path/to/ev-pet-pc-web/dist;

    location / {
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://127.0.0.1:19081;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

带 `/api` 前缀的真实后端路径必须保留，避免错误的 proxy_pass 路径重写。运营端同理分开部署；PC 菜单的运营后台 URL 当前为开发地址，正式地址需另行配置。生产配置文件和密钥从运行环境注入。

旧 README 曾列 Docker build/run，仓库未发现 Dockerfile 或 Compose，不提供未经验证的镜像启动命令。已跟踪的 `.github/workflows/jpom-main-build.yml` 在 main 分支推送时通过三个独立的 Jpom 触发器发起后端、管理端和用户端构建请求；首次配置提交除外。GitHub Actions 中触发成功仅表示 Jpom 已接受请求，实际构建及部署结果以 Jpom 历史记录为准。本机未跟踪的其他 CI 配置不属于本次交付。

## 5. 安全与上线门槛

**当前仅建议隔离开发/内网受控演示，不建议直接开放后台或配置正式 AI 密钥。** 源码静态检查发现如下缺口，未进行真实接口攻击或生产验证：

1. 管理员身份与服务端角色授权尚未达到公开上线验收门槛。需以普通用户无法访问管理端资源为验收标准，完成管理员角色授权、拒绝访问测试和跨账号隔离。
2. AI 配置读取、保存及测试连接需要专门的凭据保护和权限验收。密钥不得明文返回客户端，采用遮蔽/独立更新机制并限制读写与连通性测试权限。勿在整改前填生产密钥。
3. `AdminAccountService` 管理员增删改和角色更新存在 TODO，不能以 UI 的角色编辑表单作为完整 RBAC 证据。
4. JWT 强密钥、管理员凭据、SSO 回调、真实微信认证、手机号验证码、TLS/CORS、内容审核、真实业务数据隔离、并发及库存/余额一致性均需独立验收。
5. Spring Boot 2.7.18 及现有依赖需要正式升级和安全审计；此次 UI 与文档整理没有执行后端升级。
6. 空库完整初始化、数据迁移、数据库备份恢复、日志脱敏和最小权限接入均需上线前测试。不得将生产数据当成演示 fixture。

## 6. API 索引

REST 统一以 `/api` 开头，通常通过 `Authorization: Bearer <token>` 携带认证；后端统一 `ApiResponse` 包装、前端解包。接口存在不表示已验权限与真实业务。

| 功能 | 源码实际路径（节选） |
| --- | --- |
| 认证 | POST `/api/auth/login`、GET `/api/auth/verify`、DELETE `/api/auth/account`、GET `/api/auth/sso/login` 与 `/callback` |
| 用户 | GET/PUT `/api/user/profile` |
| 宠物 | GET `/api/pet/info`、POST `/api/pet/feed`、`/bath`、`/play`、PUT `/api/pet/name` |
| AI | POST `/api/chat/send`、GET `/api/chat/history` |
| 商店 | GET `/api/shop/items`、`/free`、`/backpack`、POST `/api/shop/buy`、`/equip`、`/use` |
| 打工 | GET `/api/work/info`、POST `/api/work/start`、`/claim` |
| 社交 | GET `/api/social/friends`、`/posts`、`/rankings`、`/post/comments`；POST `/friend/add`、`/friend/accept`、`/friend/reject`、`/post/publish`、`/post/like`、`/post/comment`（均在 `/api/social` 下） |
| 成就与活动 | GET `/api/achievement/list`、POST `/api/achievement/claim`、GET `/api/activities` |
| 运营登录/统计 | POST `/api/admin/login`、GET `/api/admin/stats/overview`、`/dau`、`/revenue` |
| 用户/物品 | `/api/admin/users`（详情、更新、禁用/启用）、`/api/admin/items`（CRUD、toggle） |
| 内容/公告/活动 | `/api/admin/reviews`（approve/reject）、`/api/admin/announcements`（CRUD、publish/withdraw）、`/api/admin/activities`（CRUD、end） |
| 管理员/角色 | `/api/admin/admins`、`/api/admin/roles`（目前后端持久化 TODO） |
| 系统与 AI | GET/POST `/api/admin/config`、POST `/api/admin/config/test-ai`（敏感，先整改权限） |

当前后端并无旧 README 的 `/api/auth/register`、`/api/auth/userinfo` 或 `/api/pet/clean`；实际清洁为 `/api/pet/bath`。UniApp 仍有 `/api/user/info` 与后端 `/api/user/profile` 不一致等原有契约问题，模拟成功不能证明真实后端兼容；后续开展业务联调。

## 7. 已执行的本地验收

| 目标 | 结果 | 限制 |
| --- | --- | --- |
| PC Vite 生产构建 | 通过 | 使用本地依赖，在临时目录构建 |
| 管理 Vite 生产构建 | 通过 | 同上；仅容量提示 |
| PC Page/浏览器 | 12 页面 + 4 交互验证通过，0 页面运行时异常 | 登录/宠物照料/会话入口使用模拟 API，不是真实业务写入 |
| 管理浏览器 | 12 页面、12 项交互/检查通过，0 模拟 API 写入、0 运行时异常 | 仅表单/导航打开与展示 |
| HBuilderX H5 与微信小程序 | 两个目标实际编译通过，微信产物 10 个 WXML | 未在微信开发者工具或真机签名运行 |
| H5 浏览器 | 10 页面 390×844、游客登录和喂食模拟交互，0 运行时异常 | 只读/本地模拟 API，非正式网络 |
| 图标验收 | 23 共享 SVG 几何一致，PC/运营扩展 36/40；10 个 TabBar 81×81 PNG，五对普通/选中不同 | 视觉和静态产物验收，非真机 |
| 文档 | 双语 README、详细功能手册、部署说明及 47 张实际截图 | 某些模块为示例/占位，如各节明确说明 |

项目当前不存在完整后端自动测试套件和正式业务验收记录；没有运行真实生产连接、真实密码登录、AI 计费、管理写入、真实交易、用户注销、正式部署或微信真机。本次文档整理不修改业务代码、不提交、不推送。
