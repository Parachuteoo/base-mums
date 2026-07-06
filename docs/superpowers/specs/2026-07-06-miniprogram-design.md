# 微信小程序（观众端）设计文档

> **日期：** 2026-07-06
> **项目：** Base Mums 博物馆 — 微信小程序
> **状态：** 设计中

---

## 一、技术方案

| 项 | 选择 |
|---|------|
| 框架 | 微信原生 + TypeScript |
| UI | 原生 wxml + wxss（仿 Ant Design 风格），WeUI 扩展 |
| 状态 | 全局 app.globalData + 页面级 data |
| 请求 | wx.request 封装（自动 Token + 401 刷新） |

## 二、页面结构

```
miniprogram/
├── app.json          # 页面注册 + 窗口配置 + tabBar
├── app.ts            # 入口：检查登录态
├── app.wxss          # 全局样式（深红主色调）
├── pages/
│   ├── index/        # 首页 — 已发布展览列表
│   ├── detail/       # 展览详情 — 信息 + 时段 + 票价
│   ├── order/        # 下单 — 选票种数量 → 创建订单 → 支付
│   ├── orders/       # 我的订单 — 订单列表 + 支付/退款
│   ├── tickets/      # 我的票 — 票列表 + 二维码（30s刷新）
│   ├── member/       # 会员中心 — 等级/积分/流水
│   └── coupons/      # 优惠券 — 我的券 + 积分兑换
├── api/
│   ├── request.ts    # wx.request 封装（Token/401/错误处理）
│   ├── exhibition.ts
│   ├── reservation.ts
│   ├── ticketing.ts
│   ├── verification.ts
│   ├── member.ts
│   └── coupon.ts
└── utils/
    ├── auth.ts       # Token 管理 + wx.login
    └── constants.ts  # API_BASE_URL 等
```

## 三、核心流程

### 登录
```
小程序启动 → app.ts onLaunch
  → wx.login() 获取 code
  → POST /api/auth/login { username: code, password: "wechat" }（或调用小程序专用登录接口）
  → 拿到 access_token → 存 wx.storage
  → 所有页面请求自动带 Authorization header
```

### 预约购票
```
首页选展览 → 详情页看时段和票价 → 选时段 + 票种数量
  → POST /api/payment/order/create（创建订单）
  → POST /api/payment/order/pay（支付）
  → 成功后 → 我的票页面生成二维码
```

### 二维码核销
```
我的票 → 点击某张票 → 调 GET /api/qrcode/generate
  → 展示二维码 + 30s 倒计时 → 自动刷新
  → 闸机扫码核销（后端处理）
```

## 四、底部 TabBar

| tab | 页面 | 图标 |
|-----|------|------|
| 首页 | index | 首页图标 |
| 订单 | orders | 订单图标 |
| 票夹 | tickets | 票图标 |
| 会员 | member | 用户图标 |

## 五、设计风格

- 主色：深红 #8B0000（和后台统一）
- 卡片式布局，圆角阴影
- 按钮主色深红，次色灰色
- 展览列表用卡片网格，每张卡片有海报图 + 标题 + 日期 + 状态标签
