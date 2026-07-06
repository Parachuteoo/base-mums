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
