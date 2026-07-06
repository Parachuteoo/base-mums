import { getMyMember, getPointRecords } from '../../api/member'

Page({
  data: {
    memberInfo: null as any,
    records: [] as any[],
    showRecords: false,
    levelColors: {
      BRONZE: '#cd7f32',
      SILVER: '#c0c0c0',
      GOLD: '#ffd700',
      PLATINUM: '#e5e4e2',
    },
  },

  onLoad() {
    this.loadMember()
  },

  onShow() {
    this.loadMember()
  },

  onPullDownRefresh() {
    this.loadMember().then(() => {
      if (this.data.showRecords) {
        return this.loadRecords()
      }
    }).then(() => {
      wx.stopPullDownRefresh()
    }).catch(() => {
      wx.stopPullDownRefresh()
    })
  },

  async loadMember() {
    try {
      const res = await getMyMember()
      this.setData({ memberInfo: res.data })
    } catch (e: any) {
      wx.showToast({ title: '加载失败', icon: 'none' })
    }
  },

  async loadRecords() {
    try {
      const res = await getPointRecords()
      this.setData({ records: res.data || [] })
    } catch (e: any) {
      wx.showToast({ title: '加载流水失败', icon: 'none' })
    }
  },

  async onShowRecords() {
    const nextShow = !this.data.showRecords
    this.setData({ showRecords: nextShow })
    if (nextShow && this.data.records.length === 0) {
      await this.loadRecords()
    }
  },
})
