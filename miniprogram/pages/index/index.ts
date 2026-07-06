import { getPublishedExhibitions, Exhibition } from '../../api/exhibition'

Page({
  data: {
    exhibitions: [] as Exhibition[],
    loading: true,
  },

  onLoad() {
    this.fetchExhibitions()
  },

  onPullDownRefresh() {
    this.fetchExhibitions().then(() => {
      wx.stopPullDownRefresh()
    })
  },

  async fetchExhibitions() {
    this.setData({ loading: true })
    try {
      const res = await getPublishedExhibitions()
      if (res.code === 200) {
        this.setData({ exhibitions: res.data })
      } else {
        wx.showToast({ title: res.message || '加载失败', icon: 'none' })
      }
    } catch {
      wx.showToast({ title: '网络异常，请稍后重试', icon: 'none' })
    } finally {
      this.setData({ loading: false })
    }
  },

  goToDetail(e: any) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: `/pages/detail/detail?exhibitionId=${id}` })
  },
})
