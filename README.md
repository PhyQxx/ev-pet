<div align="center">
  <img src="ev-pet-pc-web/public/favicon.svg" alt="EV Pet Logo" width="88" height="88" />
  <h1>EV Pet</h1>
  <p><strong>A cozy, AI-assisted virtual pet companion for everyday care, conversation and growth.</strong></p>
  <p><strong>English</strong> · <a href="README.zh-CN.md">简体中文</a></p>
  <p>
    <img src="https://img.shields.io/badge/Java-17-367D62?logo=openjdk&logoColor=white" alt="Java 17" />
    <img src="https://img.shields.io/badge/Spring%20Boot-2.7.18-6DB33F?logo=springboot&logoColor=white" alt="Spring Boot 2.7.18" />
    <img src="https://img.shields.io/badge/Vue-3-367D62?logo=vuedotjs&logoColor=white" alt="Vue 3" />
    <img src="https://img.shields.io/badge/Vite-5-646CFF?logo=vite&logoColor=white" alt="Vite 5" />
    <img src="https://img.shields.io/badge/UniApp-H5%20%7C%20WeChat-367D62" alt="UniApp H5 and WeChat mini program targets" />
  </p>
  <p><a href="docs/FEATURES.md">Feature guide (中文)</a> · <a href="docs/SETUP.md">Setup and deployment (中文)</a> · <a href="docs/UI_GUIDELINES.md">UI guidelines (中文)</a></p>
</div>

![EV Pet desktop workspace, using local demo data](docs/screenshots/workspace.png)

*Actual desktop UI rendered against a local mock API; values are illustrative.*

---

## Overview

EV Pet combines a PC web app, an operations console, a UniApp mobile client, and a shared Spring Boot backend. The Cozy Garden visual system uses an original fox mascot and consistent functional icons. Users can care for a virtual companion, chat with it, explore the shop, and follow growth and social activities. The operations console provides separate management screens.

## Highlights

- **Daily companionship** — view health, fullness and mood; feed, clean and play; track level and experience.
- **AI conversation** — pet-context chat and history; configurable AI provider with fallback replies.
- **Growth and customization** — progression, outfit studio, inventory, achievements, and work screens. Some progression and outfit displays remain illustrative.
- **Shop and social** — category browsing, item purchase/equip/use APIs, friends, posts, rankings and activities.
- **Operations** — user management, item administration, moderation, announcements, activities, reports, account/role and configuration screens. Some management features are prototypes or placeholders.
- **Cozy Garden UI** — a unified visual language for desktop, small-screen browser and mobile H5/WeChat target; 23 shared original line icons.

## Screenshots & documentation

| Area | Entry |
| --- | --- |
| Desktop workspace, chat, growth, shop, customization | [Feature guide](docs/FEATURES.md#pc-web-用户端) |
| Operations console | [Console screenshot](docs/screenshots/admin-dashboard.png) |
| Mobile H5 | [Mobile home](docs/screenshots/mobile-home.png) |
| Installation, configuration, API and deployment | [Setup](docs/SETUP.md) |
| Brand, layout and icon standards | [UI guidelines](docs/UI_GUIDELINES.md) |

![Operations console with simulated data](docs/screenshots/admin-dashboard.png)

## Repository structure

| Directory | Technology / responsibility |
| --- | --- |
| `ev-pet-backend/` | Java 17, Spring Boot 2.7.18, MyBatis Plus 3.5.4, MySQL, Redis, JWT |
| `ev-pet-pc-web/` | Vue 3, Element Plus, Pinia, Axios, Vite 5 |
| `ev-pet-admin/` | Vue 3, Element Plus, Pinia, Axios, Vite 5 |
| `ev-pet-uniapp/` | UniApp Vue 3 entry, H5 / WeChat mini program targets |
| `docs/` | User guide, setup, UI design standards and real local-browser screenshots |

## Run from source

Requires JDK 17, Maven, MySQL 8.x, Redis, Node.js 18 or 20+, and an npm lockfile-based install for web clients. Prepare a verified existing database schema and private runtime configuration first; the repository does not include a complete fresh database initialization script.

```bash
# Backend (configure an isolated development database first)
cd ev-pet-backend
mvn spring-boot:run
```

In separate terminals from repository root:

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

Both web clients proxy `/api` to the backend on port **19081**. For mobile, open `ev-pet-uniapp` in HBuilderX; the local HBuilderX 5.39 Vue 3 compiler built H5 and WeChat mini program output. The mixed legacy npm CLI dependencies still need reconciliation. See [setup](docs/SETUP.md) for configuration and security prerequisites.

> **Deployment status:** local Vite builds, H5 and WeChat mini program compilation, and local mock-browser page checks passed. No production backend, real AI billing, native mini program device or payments were tested. Admin authorization and credential handling require review before public exposure.

## License

The previous README referred to MIT, but this checkout has no tracked standalone license file. The license grant is not verified; confirm with the repository owner before redistribution.
