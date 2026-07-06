# 管理后台（第三批）设计文档

> **日期：** 2026-07-06
> **项目：** Base Mums 博物馆 — 管理后台第三批（运营工具）
> **状态：** 设计中

---

## 一、范围

| 模块 | 功能 |
|------|------|
| **数据大屏** | 实时仪表盘（在馆人数、今日访客、收入）+ ECharts 图表（营收趋势、票种分布、核销率） |
| **讲解员管理** | 讲解员 CRUD、排班管理、预约记录、评价查看 |
| **会员管理** | 会员列表、积分流水、会员卡购买 |
| **优惠券管理** | 优惠券模板 CRUD、兑换记录 |
| **文件上传** | 文件上传 + 列表 |
| **通知中心** | 通知列表、未读数 badge、标记已读 |

## 二、路由与菜单

在"核销记录"下方新增 6 项：

```
仪表盘
...第一批...
核销记录
── 第三批 ──
数据大屏      → /dashboard-v2  (report:view)
讲解员管理    → /guides        (guide:add)
会员管理      → /members       (member:list)
优惠券管理    → /coupons       (coupon:manage)
文件管理      → /files         (file:upload)
通知中心      → /notifications (基本功能)
```

## 三、页面设计

### 1. 数据大屏 `/dashboard-v2`

全屏深色背景大屏风格（非白色内容区），靠 ECharts 渲染：

- **顶部 KPI 行：** 今日访客、今日收入、当前在馆人数、展览总数（Statistic 卡片）
- **营收趋势图：** 折线图（近 7 天 / 30 天）
- **票种分布：** 饼图（成人/儿童/学生/老人/免费占比）
- **核销率：** 柱状图（已核销 vs 未核销 vs 已退款）
- **在馆人数：** 仪表盘 / 数字跳动（WebSocket 实时推送）

> 注意：WebSocket 连接 `ws://localhost:8088/api/dashboard/ws`，部分图表数据可能需后端补充接口，先用日报/对账接口兜底。

### 2. 讲解员管理 `/guides`

Tabs 切分四个子页：

- **讲解员列表：** Table + 搜索 + 创建/编辑/启用禁用/删除
- **排班管理：** 选择讲解员 → 按日期创建排班（日期 + 起止时间 + 最大预约数）
- **预约记录：** 预约列表（讲解员、用户、展览、状态、时间）
- **评价查看：** 评价列表（评分 1-5、内容、时间）

### 3. 会员管理 `/members`

- **会员列表：** Table（用户名、等级 Tag、总积分、可用积分、会员卡号、到期日）
- **积分流水：** 选择会员 → 赚取/消费记录列表
- **购买会员卡：** 按钮 → 选择卡类型（SILVER/GOLD/PLATINUM）

### 4. 优惠券管理 `/coupons`

- **模板列表：** Table + 创建模板（名称、类型、折扣值、最低金额、总数量、所需积分）
- **用户优惠券：** 按用户查询优惠券列表

### 5. 文件管理 `/files`

- 上传按钮（multipart/form-data）+ 已上传文件列表

### 6. 通知中心 `/notifications`

- 通知列表（标题、时间、已读/未读状态）
- 标记已读按钮
- 顶栏用户头像旁显示未读数 badge

## 四、接口清单

数据大屏：WebSocket `ws://localhost:8088/api/dashboard/ws` + `GET /api/report/daily` + `GET /api/report/revenue` + `GET /api/payment/reconciliation`

讲解员：`/api/guide/**`, `/api/guide-schedule/**`, `/api/guide-appointment/**`, `/api/guide-review/**`

会员：`/api/member/**`

优惠券：`/api/coupon/**`

文件：`POST /api/file/upload`, `GET /api/file/{id}`

通知：`/api/notification/**`
