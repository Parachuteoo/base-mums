# 管理后台（第二批）设计文档

> **日期：** 2026-07-06
> **项目：** Base Mums 博物馆 — 管理后台第二批（票务与核销）
> **状态：** 设计中

---

## 一、范围

在第一批基础上新增票务支付和核销相关功能，共 4 个模块：

| 模块 | 功能 |
|------|------|
| **订单管理** | 订单分页列表、创建订单、支付、退款（部分/全额）、现场售票、对账报表 |
| **门票查询** | 按订单号查票、我的票列表 |
| **退款处理** | 退款操作 + 退款记录（合并在订单管理里） |
| **核销记录** | 核销记录列表、在馆人数实时显示 |

## 二、新增路由与菜单

侧边栏菜单新增 4 项，在"票价管理"下方：

```
仪表盘
用户管理
角色管理
权限管理
展览管理
时段管理
票价管理
── 第二批 ──
订单管理      → /orders     (order:list)
门票查询      → /tickets     (ticket:list)
核销记录      → /verify      (verify:list)
```

## 三、页面设计

### 1. 订单管理 `/orders`

- **列表页：** Table 分页，搜索栏（订单号 + 状态下拉 + 日期范围）
- **列：** 订单号、用户ID、展览、票种/数量、金额、状态标签（UNPAID 灰/PAID 绿/PARTIAL_REFUND 橙/FULL_REFUND 红/CLOSED 红）、创建时间
- **操作：** 查看详情（弹窗显示订单明细 + 门票列表）、支付（仅 UNPAID）、退款（仅 PAID/PARTIAL_REFUND）
- **创建订单 Modal：** 选择展览 → 时段 → 票种+数量 → 提交
- **退款 Modal：** 显示可退票列表（勾选退哪些），退款原因
- **对账按钮：** 选择日期 → 弹窗显示当日统计（订单数/总额/退款数/退款额/净收入）

### 2. 门票查询 `/tickets`

- 默认展示"我的票"列表
- 支持按订单号搜索门票
- **列：** 票号、订单号、票种、核销状态（UNUSED 蓝/USED 绿/REFUNDED 红）、创建时间
- 纯查询，无增删改

### 3. 核销记录 `/verify`

- **核销记录列表：** Table 分页，显示核销时间、票号、操作人、设备ID、核销结果（成功/失败/重复）
- **在馆人数卡片：** 顶部按展览显示当前在馆人数（GET /api/verify/occupancy/{exhibitionId}）
- 纯查询，无增删改

## 四、接口清单

| 功能 | 接口 |
|------|------|
| 订单创建 | `POST /api/payment/order/create` |
| 订单支付 | `POST /api/payment/order/pay` |
| 订单分页 | `GET /api/payment/order/page` |
| 订单详情 | `GET /api/payment/order/{orderNo}` |
| 订单退款 | `POST /api/payment/order/refund` |
| 现场售票 | `POST /api/payment/order/onsite` |
| 对账报表 | `GET /api/payment/reconciliation` |
| 我的票 | `GET /api/ticket/my-tickets` |
| 按订单查票 | `GET /api/ticket/by-order/{orderNo}` |
| 核销 | `POST /api/verify/check` （本批不操作，仅查询） |
| 在馆人数 | `GET /api/verify/occupancy/{exhibitionId}` |

## 五、技术约定

- 沿用 Axios 客户端、Zustand store、Ant Design 5、React Router v6
- 请求体 snake_case，URL 参数 camelCase
- 金额统一展示 `¥0.00`
- TDD：每个组件先测试再实现
