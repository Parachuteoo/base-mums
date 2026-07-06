import { getOrders, payOrder, refundOrder } from '../../api/ticketing'

Page({
  data: {
    orders: [] as any[],
  },

  onLoad() {
    this.loadOrders()
  },

  onShow() {
    this.loadOrders()
  },

  onPullDownRefresh() {
    this.loadOrders().then(() => {
      wx.stopPullDownRefresh()
    })
  },

  async loadOrders() {
    try {
      const res = await getOrders()
      this.setData({ orders: res.data || [] })
    } catch (e: any) {
      wx.showToast({ title: '加载失败', icon: 'none' })
    }
  },

  onPay(e: any) {
    const orderNo = e.currentTarget.dataset.orderNo
    wx.showLoading({ title: '支付中...' })
    payOrder({ order_no: orderNo, payment_method: 'WECHAT' })
      .then(() => {
        wx.hideLoading()
        wx.showToast({ title: '支付成功', icon: 'success' })
        this.loadOrders()
      })
      .catch(() => {
        wx.hideLoading()
        wx.showToast({ title: '支付失败', icon: 'none' })
      })
  },

  onRefund(e: any) {
    const orderNo = e.currentTarget.dataset.orderNo
    wx.showModal({
      title: '申请退款',
      content: '请输入退款原因',
      editable: true,
      placeholderText: '请填写退款原因',
      success: (res) => {
        if (res.confirm && res.content) {
          wx.showLoading({ title: '退款中...' })
          refundOrder({ order_no: orderNo, refund_reason: res.content, operator_id: 0 })
            .then(() => {
              wx.hideLoading()
              wx.showToast({ title: '退款申请成功', icon: 'success' })
              this.loadOrders()
            })
            .catch(() => {
              wx.hideLoading()
              wx.showToast({ title: '退款失败', icon: 'none' })
            })
        } else if (res.confirm && !res.content) {
          wx.showToast({ title: '请填写退款原因', icon: 'none' })
        }
      },
    })
  },
})
