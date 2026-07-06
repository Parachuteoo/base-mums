# 微信小程序实现计划

> **Goal:** 构建博物馆观众端微信小程序（展览浏览、预约购票、我的票/二维码、会员中心）

**Tech Stack:** 微信原生框架 + TypeScript + wx.request

## 关键约定

- API Base URL: `http://localhost:8080`（开发时需在小程序后台配置合法域名或开启"不校验域名"）
- Token 存 `wx.storage`，key: `access_token`, `refresh_token`
- 请求体 snake_case，URL 参数 camelCase
- 主色 #8B0000
- 小程序 AppID: `wx654ff263c176f0d6`

---

## 文件结构

```
miniprogram/
├── app.json, app.ts, app.wxss
├── pages/
│   ├── index/     (首页)
│   ├── detail/    (详情)
│   ├── order/     (下单)
│   ├── orders/    (我的订单)
│   ├── tickets/   (我的票+二维码)
│   ├── member/    (会员)
│   └── coupons/   (优惠券)
├── api/
│   ├── request.ts
│   ├── exhibition.ts, reservation.ts, ticketing.ts, verification.ts, member.ts, coupon.ts
└── utils/auth.ts
```

---

### Task MP-1: 项目骨架

Create miniprogram root with all config files.

**app.json:**
```json
{
  "pages": [
    "pages/index/index",
    "pages/detail/detail",
    "pages/order/order",
    "pages/orders/orders",
    "pages/tickets/tickets",
    "pages/member/member",
    "pages/coupons/coupons"
  ],
  "window": {
    "navigationBarBackgroundColor": "#8B0000",
    "navigationBarTitleText": "Base Mums 博物馆",
    "navigationBarTextStyle": "white",
    "backgroundColor": "#f5f5f5"
  },
  "tabBar": {
    "color": "#999",
    "selectedColor": "#8B0000",
    "list": [
      { "pagePath": "pages/index/index", "text": "首页", "iconPath": "images/home.png", "selectedIconPath": "images/home-active.png" },
      { "pagePath": "pages/orders/orders", "text": "订单", "iconPath": "images/order.png", "selectedIconPath": "images/order-active.png" },
      { "pagePath": "pages/tickets/tickets", "text": "票夹", "iconPath": "images/ticket.png", "selectedIconPath": "images/ticket-active.png" },
      { "pagePath": "pages/member/member", "text": "会员", "iconPath": "images/user.png", "selectedIconPath": "images/user-active.png" }
    ]
  }
}
```

**app.ts:**
```typescript
App({
  globalData: {
    token: '',
    userInfo: null as any,
  },
  onLaunch() {
    const token = wx.getStorageSync('access_token')
    if (token) this.globalData.token = token
  },
})
```

**app.wxss:** 全局样式，主色变量。

- [ ] Create all files, commit

---

### Task MP-2: API 请求封装 + Token 管理

**api/request.ts:**
```typescript
const BASE = 'http://localhost:8080'

export function request<T>(options: WechatMiniprogram.RequestOption): Promise<{ code: number; data: T; message: string }> {
  return new Promise((resolve, reject) => {
    const token = wx.getStorageSync('access_token')
    const header: any = { 'Content-Type': 'application/json' }
    if (token) header.Authorization = `Bearer ${token}`

    wx.request({
      ...options,
      url: BASE + options.url,
      header: { ...header, ...options.header },
      success(res: any) {
        if (res.data.code === 401) {
          // 尝试刷新 Token
          tryRefreshToken().then(() => {
            request<T>(options).then(resolve).catch(reject)
          }).catch(() => {
            wx.reLaunch({ url: '/pages/index/index' })
            reject(res)
          })
        } else {
          resolve(res.data)
        }
      },
      fail: reject,
    })
  })
}

async function tryRefreshToken() {
  const refreshToken = wx.getStorageSync('refresh_token')
  if (!refreshToken) throw new Error('no refresh token')
  return new Promise<void>((resolve, reject) => {
    wx.request({
      url: BASE + '/api/auth/refresh',
      method: 'POST',
      data: { refresh_token: refreshToken },
      success(res: any) {
        if (res.data.code === 200) {
          wx.setStorageSync('access_token', res.data.data.access_token)
          wx.setStorageSync('refresh_token', res.data.data.refresh_token)
          resolve()
        } else reject()
      },
      fail: reject,
    })
  })
}
```

**utils/auth.ts:**
```typescript
export function login(): Promise<string> {
  return new Promise((resolve, reject) => {
    wx.login({
      success(res) {
        if (res.code) {
          // 用 code 换 token（后端需有对应小程序登录接口，或用 username/code）
          wx.request({
            url: 'http://localhost:8080/api/auth/login',
            method: 'POST',
            data: { username: 'wechat_' + res.code, password: res.code },
            success(r: any) {
              if (r.data.code === 200) {
                wx.setStorageSync('access_token', r.data.data.access_token)
                wx.setStorageSync('refresh_token', r.data.data.refresh_token)
                resolve(r.data.data.access_token)
              } else reject(r.data.message)
            },
            fail: reject,
          })
        } else reject('login failed')
      },
      fail: reject,
    })
  })
}
```

- [ ] Create files, commit

---

### Task MP-3: 展览 API + 首页

**api/exhibition.ts:** getPublishedExhibitions()

**pages/index/index.wxml:** 展览卡片列表（grid 布局），每张卡片显示海报图/标题/日期/状态。下拉刷新。

**pages/index/index.ts:** onLoad 调 API，setData 渲染。点击跳转 detail 页。

- [ ] Create files, commit

---

### Task MP-4: 详情页 + 时段/票价

**pages/detail/detail.wxml:** 展览大图 + 描述 + 时段选择器（日期+时段按钮） + 票价列表 + "立即预约"按钮

**pages/detail/detail.ts:** 接收 exhibitionId 参数，调 API 获取展览详情、可用时段、票价。点击预约 → 跳转 order 页，传 slotId + ticketType。

- [ ] Create files, commit

---

### Task MP-5: 下单 + 支付页

**pages/order/order.ts:** 接收 slotId，展示票种选择（数量加减），计算总价，创建订单 → 支付。

**api/ticketing.ts:** createOrder(), payOrder()

**pages/order/order.wxml:** 票种卡片（每个票种 +数量选择），总价显示，"确认支付"按钮。

- [ ] Create files, commit

---

### Task MP-6: 我的订单页

**pages/orders/orders.ts:** 订单列表（分页），每个订单显示订单号/金额/状态。UNPAID 显示"支付"按钮，PAID 显示"退款"按钮。调 getOrders(), payOrder(), refundOrder()。

- [ ] Create files, commit

---

### Task MP-7: 我的票 + 二维码页

**pages/tickets/tickets.ts:** 票列表。点击某张票 → 生成二维码（GET /api/qrcode/generate）→ 展示二维码图片 + 30s 倒计时 → 倒计时结束自动刷新。

用 canvas 或 qrcode 库在页面渲染二维码。

- [ ] Create files, commit

---

### Task MP-8: 会员中心 + 优惠券页

**pages/member/member.ts:** 会员信息卡片（等级/积分/卡号）+ 积分流水列表

**pages/coupons/coupons.ts:** 我的优惠券列表 + "积分兑换"按钮（调 exchangeCoupon）

- [ ] Create files, commit

---

### Task MP-9: 集成自测

- 确保所有页面在微信开发者工具中可打开
- 验证登录 → 首页 → 详情 → 下单 → 支付 → 我的票二维码全流程
- Commit
