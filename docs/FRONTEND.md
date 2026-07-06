# BASE/MUMS 博物馆预约与管理系统 — 项目记忆

> **最后更新：** 2026-07-06

---

## 一、项目定位

面向博物馆运营的一体化数字化平台，覆盖"线上预约 → 到馆核销 → 馆内服务"全链路。

**技术栈：** Java 17 + Spring Boot 3.2.5 + Spring Cloud 2023.0.3 + COLA + MySQL + Redis + React 18 + TypeScript + 微信小程序

---

## 二、已完成工作

### 后端（Phase 1-5）

9 个微服务 + Gateway，全部完成并编译通过：

| 服务 | 端口 | 数据库 |
|------|------|--------|
| Gateway | 8080 | — |
| Auth Service | 8081 | auth_db |
| Exhibition Service | 8082 | exhibition_db |
| Reservation Service | 8083 | reservation_db |
| Ticketing Service | 8084 | ticketing_db |
| Verification Service | 8085 | verification_db |
| Guide Service | 8086 | guide_db |
| Member Service | 8087 | member_db |
| Data Service | 8088 | data_db |
| Common Service | 8089 | common_db |

23 张数据库表，覆盖认证、展览、预约、支付、核销、讲解、会员、优惠券。

### 前端 — 管理后台（Phase 6 第一批 / 第二批 / 第三批）

**目录：** `admin-dashboard/`
**启动：** `npm run dev` → http://localhost:3000
**测试：** `npm test` → 22 文件 / 54 测试全部通过
**登录：** admin / admin123

| 模块 | 路由 | 功能 |
|------|------|------|
| 登录 | /login | 深红渐变背景，JWT Token 管理 |
| 仪表盘 | /dashboard | 欢迎页 + 统计卡片 |
| 用户管理 | /users | CRUD + 分配角色 + 重置密码 |
| 角色管理 | /roles | CRUD + 权限树分配 |
| 权限管理 | /permissions | 树形管理 + 父子节点 |
| 展览管理 | /exhibitions | CRUD + 发布/关闭状态流转 |
| 时段管理 | /timeslots | 按展览 + 单条/批量创建 |
| 票价管理 | /ticket-prices | 按展览配置多票种 |
| 订单管理 | /orders | 分页 + 创建/支付/退款/对账 |
| 门票查询 | /tickets | 按订单号搜索 |
| 核销记录 | /verify | 在馆人数 + 展览选择器 |
| 数据大屏 | /dashboard-v2 | ECharts 图表 + WebSocket |
| 讲解员管理 | /guides | 4 标签页（讲解员/排班/预约/评价） |
| 会员管理 | /members | 会员等级 + 积分 + 购卡 |
| 优惠券管理 | /coupons | 模板创建/兑换 |
| 文件管理 | /files | 上传 + 列表 |
| 通知中心 | /notifications | 通知列表 + 标记已读 |

**设计规范：**
- 深红顶栏 #8B0000 + 深色侧边栏 #001529
- Ant Design 5 + 中文 ConfigProvider
- 请求体 snake_case，URL 参数 camelCase
- 响应统一格式 `{ code, message, data, success }`

### 前端 — 微信小程序（Phase 6 观众端）

**目录：** `miniprogram/`
**AppID：** wx654ff263c176f0d6
**打开方式：** 微信开发者工具 → 打开 `miniprogram/` 目录 → 勾选"不校验合法域名"

| 页面 | 路径 | 功能 |
|------|------|------|
| 首页 | pages/index | 展览卡片列表 + 下拉刷新 |
| 详情 | pages/detail | 展览信息 + 时段选择 + 票价 + 预约 |
| 下单 | pages/order | 选票种/数量 + 创建订单 + 支付 |
| 我的订单 | pages/orders | 订单列表 + 支付/退款 |
| 我的票 | pages/tickets | 票列表 + 二维码（30s 倒计时刷新） |
| 会员中心 | pages/member | 等级/积分/流水 |
| 优惠券 | pages/coupons | 我的券 + 积分兑换 |

底部 TabBar：首页、订单、票夹、会员

---

## 三、项目文件位置

```
C:\Users\Sadsobig\Desktop\claude\base-mums\
├── admin-dashboard/        # 管理后台（React）
├── miniprogram/            # 微信小程序
├── base-gateway/           # API 网关
├── base-auth/              # 认证服务
├── base-common/            # 公共模块
├── exhibition-service/     # 展览服务
├── reservation-service/    # 预约服务
├── ticketing-service/      # 票务服务
├── verification-service/   # 核销服务
├── guide-service/          # 讲解服务
├── member-service/         # 会员服务
├── data-service/           # 数据服务
├── common-service/         # 公共服务
├── docker/                 # Docker Compose（MySQL + Redis）
└── docs/                   # 文档
    ├── PLAN.md             # 全阶段实施计划
    ├── API.md              # 接口文档
    ├── PROJECT-MEMORY.md   # 本文件
    └── superpowers/
        ├── specs/          # 设计文档
        └── plans/          # 实现计划
```

---

## 四、启动顺序

```bash
# 1. 启动基础设施
cd docker && docker compose up -d

# 2. IDEA 依次启动微服务（按依赖顺序）
#    AuthApplication(8081) → Exhibition(8082) → Reservation(8083) →
#    Ticketing(8084) → Verification(8085) → Guide(8086) →
#    Member(8087) → Data(8088) → Common(8089) → Gateway(8080)

# 3. 启动管理后台
cd admin-dashboard && npm run dev   # http://localhost:3000

# 4. 微信小程序
# 微信开发者工具 → 打开 miniprogram/ 目录
```

---

## 五、关键约定

- **命名：** 请求体 snake_case（JSON Body），URL 参数 camelCase（Query String），响应 snake_case
- **Token：** 双 Token（Access 2h + Refresh 7d），401 自动刷新
- **删除操作：** 必须弹出确认框
- **TDD：** 写代码前先写测试（管理后台强制）

---

## 六、测试统计

| 项目 | 测试文件 | 测试数 |
|------|---------|--------|
| 管理后台 | 22 | 54 |
| 后端微服务 | 各服务独立测试 | — |
| 微信小程序 | — | — |

---

## 七、待做事项

- [ ] 微信小程序在真机上联调测试
- [ ] 数据大屏 WebSocket 实时数据对接
- [ ] 核销记录后端 API 补充（当前仅做了在馆人数）
- [ ] 管理后台通知中心顶部 Badge 未读数
- [ ] 生产环境部署（HTTPS、域名配置、Nacos 集群）
