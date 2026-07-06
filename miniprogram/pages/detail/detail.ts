import { getExhibitionDetail, Exhibition } from '../../api/exhibition'
import { getAvailableTimeslots, getTicketPrices } from '../../api/reservation'

interface Timeslot {
  id: number
  exhibition_id: number
  date: string
  start_time: string
  end_time: string
  capacity: number
  booked: number
}

interface TicketPrice {
  id: number
  exhibition_id: number
  ticket_type: string
  price: number
  description: string | null
}

Page({
  data: {
    exhibition: null as Exhibition | null,
    dates: [] as string[],
    selectedDate: '',
    timeslots: [] as Timeslot[],
    prices: [] as TicketPrice[],
    selectedSlotId: null as number | null,
    loading: true,
    canReserve: false,
  },

  exhibitionId: 0,

  onLoad(options: any) {
    const id = parseInt(options.exhibitionId, 10)
    if (isNaN(id)) {
      wx.showToast({ title: '参数错误', icon: 'none' })
      return
    }
    this.exhibitionId = id
    this.loadAll()
  },

  async loadAll() {
    this.setData({ loading: true })
    try {
      const [detailRes, pricesRes] = await Promise.all([
        getExhibitionDetail(this.exhibitionId),
        getTicketPrices(this.exhibitionId),
      ])

      if (detailRes.code === 200) {
        this.setData({ exhibition: detailRes.data })
        wx.setNavigationBarTitle({ title: detailRes.data.exhibition_name })
      }

      if (pricesRes.code === 200) {
        this.setData({ prices: pricesRes.data })
      }

      // Generate date range from exhibition dates
      if (this.data.exhibition) {
        this.generateDateRange()
      }
    } catch {
      wx.showToast({ title: '网络异常', icon: 'none' })
    } finally {
      this.setData({ loading: false })
    }
  },

  generateDateRange() {
    const exhibition = this.data.exhibition!
    const dates: string[] = []
    const start = new Date(exhibition.start_date)
    const end = new Date(exhibition.end_date)
    const today = new Date()
    today.setHours(0, 0, 0, 0)

    const cursor = new Date(start)
    while (cursor <= end) {
      if (cursor >= today) {
        dates.push(this.formatDate(cursor))
      }
      cursor.setDate(cursor.getDate() + 1)
    }

    if (dates.length > 0) {
      this.setData({ dates, selectedDate: dates[0] })
      this.loadTimeslots(dates[0])
    }
  },

  formatDate(date: Date): string {
    const y = date.getFullYear()
    const m = String(date.getMonth() + 1).padStart(2, '0')
    const d = String(date.getDate()).padStart(2, '0')
    return `${y}-${m}-${d}`
  },

  async loadTimeslots(date: string) {
    try {
      const res = await getAvailableTimeslots(this.exhibitionId, date)
      if (res.code === 200) {
        this.setData({ timeslots: res.data, selectedSlotId: null, canReserve: false })
      }
    } catch {
      wx.showToast({ title: '加载时段失败', icon: 'none' })
    }
  },

  onDateSelect(e: any) {
    const date = e.currentTarget.dataset.date as string
    this.setData({ selectedDate: date })
    this.loadTimeslots(date)
  },

  onSlotSelect(e: any) {
    const slotId = e.currentTarget.dataset.id as number
    this.setData({ selectedSlotId: slotId, canReserve: true })
  },

  goToOrder() {
    if (!this.data.selectedSlotId) {
      wx.showToast({ title: '请选择参观时段', icon: 'none' })
      return
    }
    const selectedSlot = this.data.timeslots.find(s => s.id === this.data.selectedSlotId)
    if (!selectedSlot) return

    const pricesJson = encodeURIComponent(JSON.stringify(this.data.prices))
    wx.navigateTo({
      url: `/pages/order/order?exhibitionId=${this.exhibitionId}&slotId=${this.data.selectedSlotId}&prices=${pricesJson}`,
    })
  },
})
