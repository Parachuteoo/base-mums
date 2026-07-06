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
