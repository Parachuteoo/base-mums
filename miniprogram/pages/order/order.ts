import { createOrder, payOrder } from '../../api/ticketing'

interface TicketPrice {
  id: number
  exhibition_id: number
  ticket_type: string
  price: number
  description: string | null
}

interface TicketItem {
  ticket_type: string
  price: number
  description: string | null
  quantity: number
}

Page({
  data: {
    exhibitionId: 0,
    slotId: 0,
    ticketItems: [] as TicketItem[],
    totalPrice: 0,
    submitting: false,
  },

  onLoad(options: any) {
    const exhibitionId = parseInt(options.exhibitionId, 10)
    const slotId = parseInt(options.slotId, 10)
    let prices: TicketPrice[] = []

    try {
      prices = JSON.parse(decodeURIComponent(options.prices || '[]'))
    } catch {
      prices = []
    }

    // Build ticket items from prices with default quantity 0
    const DEFAULT_TYPES = ['ADULT', 'CHILD', 'STUDENT', 'SENIOR']
    const ticketItems: TicketItem[] = DEFAULT_TYPES.map(type => {
      const found = prices.find(p => p.ticket_type === type)
      return {
        ticket_type: type,
        price: found ? found.price : 0,
        description: found ? found.description : null,
        quantity: 0,
      }
    })

    this.setData({ exhibitionId, slotId, ticketItems })
    this.calcTotal()
  },

  onQuantityChange(e: any) {
    const index = e.currentTarget.dataset.index as number
    const delta = e.currentTarget.dataset.delta as number
    const key = `ticketItems[${index}].quantity`
    const current = this.data.ticketItems[index].quantity
    const newQty = Math.max(0, current + delta)

    this.setData({ [key]: newQty })
    this.calcTotal()
  },

  calcTotal() {
    const total = this.data.ticketItems.reduce((sum, item) => {
      return sum + item.price * item.quantity
    }, 0)
    this.setData({ totalPrice: total })
  },

  async onSubmit() {
    const items = this.data.ticketItems.filter(i => i.quantity > 0)
    if (items.length === 0) {
      wx.showToast({ title: '请至少选择一种票', icon: 'none' })
      return
    }

    this.setData({ submitting: true })

    try {
      // Get user info from app global data
      const app = getApp()
      const userId = (app as any).globalData?.userInfo?.id || 1

      const orderData = {
        user_id: userId,
        exhibition_id: this.data.exhibitionId,
        slot_id: this.data.slotId,
        items: items.map(i => ({
          ticket_type: i.ticket_type,
          quantity: i.quantity,
          unit_price: i.price,
        })),
      }

      wx.showLoading({ title: '创建订单中...' })
      const orderRes = await createOrder(orderData)
      wx.hideLoading()

      if (orderRes.code !== 200) {
        wx.showToast({ title: orderRes.message || '创建订单失败', icon: 'none' })
        return
      }

      const orderNo = orderRes.data?.order_no || orderRes.data?.orderNo
      if (!orderNo) {
        wx.showToast({ title: '订单号缺失', icon: 'none' })
        return
      }

      // Pay with WeChat
      wx.showLoading({ title: '支付中...' })
      const payRes = await payOrder({ order_no: orderNo, payment_method: 'WECHAT' })
      wx.hideLoading()

      if (payRes.code === 200) {
        wx.showToast({ title: '支付成功', icon: 'success' })
        // Navigate to tickets page after payment
        setTimeout(() => {
          wx.switchTab({ url: '/pages/tickets/tickets' })
        }, 1500)
      } else {
        wx.showModal({
          title: '支付提示',
          content: payRes.message || '支付处理中，请前往订单页查看状态',
          success() {
            wx.navigateTo({ url: '/pages/orders/orders' })
          },
        })
      }
    } catch {
      wx.hideLoading()
      wx.showToast({ title: '网络异常，请重试', icon: 'none' })
    } finally {
      this.setData({ submitting: false })
    }
  },
})
