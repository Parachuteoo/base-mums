import { getMyTickets, generateQrCode } from '../../api/verification'

Page({
  data: {
    tickets: [] as any[],
    showQrModal: false,
    currentTicket: null as any,
    qrPayload: '',
    countdown: 0,
  },

  private: {
    timer: null as number | null,
    ticketNo: '',
  },

  onLoad() {
    this.loadTickets()
  },

  onShow() {
    this.loadTickets()
  },

  onUnload() {
    this.clearTimer()
  },

  onPullDownRefresh() {
    this.loadTickets().then(() => {
      wx.stopPullDownRefresh()
    })
  },

  async loadTickets() {
    try {
      const res = await getMyTickets()
      this.setData({ tickets: res.data || [] })
    } catch (e: any) {
      wx.showToast({ title: '加载失败', icon: 'none' })
    }
  },

  onTicketTap(e: any) {
    const ticket = e.currentTarget.dataset.ticket
    if (ticket.verify_status !== 'UNUSED') {
      wx.showToast({ title: '该票券不可使用', icon: 'none' })
      return
    }
    this.showQrCode(ticket)
  },

  async showQrCode(ticket: any) {
    this.setData({
      currentTicket: ticket,
      showQrModal: true,
      qrPayload: '加载中...',
      countdown: 30,
    })
    this.private.ticketNo = ticket.ticket_no
    this.loadQrCode(ticket.ticket_no)
    this.startCountdown()
  },

  async loadQrCode(ticketNo: string) {
    try {
      const res = await generateQrCode(ticketNo)
      this.setData({ qrPayload: res.data.payload })
      // Reset countdown
      this.setData({ countdown: 30 })
      this.clearTimer()
      this.startCountdown()
    } catch (e: any) {
      wx.showToast({ title: '获取二维码失败', icon: 'none' })
    }
  },

  refreshQrCode() {
    if (this.private.ticketNo) {
      wx.showLoading({ title: '刷新中...' })
      this.loadQrCode(this.private.ticketNo).then(() => {
        wx.hideLoading()
      })
    }
  },

  startCountdown() {
    this.clearTimer()
    this.private.timer = setInterval(() => {
      const next = this.data.countdown - 1
      if (next <= 0) {
        this.setData({ countdown: 0 })
        this.clearTimer()
      } else {
        this.setData({ countdown: next })
      }
    }, 1000)
  },

  clearTimer() {
    if (this.private.timer !== null) {
      clearInterval(this.private.timer)
      this.private.timer = null
    }
  },

  closeQrModal() {
    this.clearTimer()
    this.setData({
      showQrModal: false,
      currentTicket: null,
      qrPayload: '',
      countdown: 0,
    })
  },

  preventMove() {
    // Prevent scroll behind modal
  },
})
