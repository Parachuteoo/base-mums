import { getMyCoupons, getCouponTemplates, exchangeCoupon } from '../../api/coupon'

Page({
  data: {
    coupons: [] as any[],
    templates: [] as any[],
    showTemplates: false,
  },

  onLoad() {
    this.loadCoupons()
  },

  onShow() {
    this.loadCoupons()
  },

  onPullDownRefresh() {
    this.loadCoupons().then(() => {
      if (this.data.showTemplates) {
        return this.loadTemplates()
      }
    }).then(() => {
      wx.stopPullDownRefresh()
    }).catch(() => {
      wx.stopPullDownRefresh()
    })
  },

  async loadCoupons() {
    try {
      const res = await getMyCoupons()
      this.setData({ coupons: res.data || [] })
    } catch (e: any) {
      wx.showToast({ title: '加载失败', icon: 'none' })
    }
  },

  async loadTemplates() {
    try {
      const res = await getCouponTemplates()
      const templates = (res.data || []).map((t: any) => ({ ...t, exchanging: false }))
      this.setData({ templates })
    } catch (e: any) {
      wx.showToast({ title: '加载兑换列表失败', icon: 'none' })
    }
  },

  async onToggleTemplates() {
    const nextShow = !this.data.showTemplates
    this.setData({ showTemplates: nextShow })
    if (nextShow && this.data.templates.length === 0) {
      await this.loadTemplates()
    }
  },

  async onExchange(e: any) {
    const templateId = e.currentTarget.dataset.templateId
    // Mark this template as exchanging
    const templates = this.data.templates.map((t: any) => {
      if (t.id === templateId) t.exchanging = true
      return t
    })
    this.setData({ templates })

    try {
      await exchangeCoupon(templateId)
      wx.showToast({ title: '兑换成功', icon: 'success' })
      // Refresh coupons list
      this.loadCoupons()
      // Reset template exchanging state
      const resetTemplates = this.data.templates.map((t: any) => {
        if (t.id === templateId) t.exchanging = false
        return t
      })
      this.setData({ templates: resetTemplates })
    } catch (e: any) {
      wx.showToast({ title: '兑换失败', icon: 'none' })
      const resetTemplates = this.data.templates.map((t: any) => {
        if (t.id === templateId) t.exchanging = false
        return t
      })
      this.setData({ templates: resetTemplates })
    }
  },
})
