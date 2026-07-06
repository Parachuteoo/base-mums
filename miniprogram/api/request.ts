const BASE = 'http://localhost:8080'

type RequestResult<T> = Promise<{ code: number; data: T; message: string }>

function requestInternal<T>(opt: WechatMiniprogram.RequestOption): RequestResult<T> {
  return new Promise((resolve, reject) => {
    const token = wx.getStorageSync('access_token')
    const header: any = { 'Content-Type': 'application/json' }
    if (token) header.Authorization = `Bearer ${token}`

    wx.request({
      ...opt,
      url: BASE + opt.url,
      header: { ...header, ...opt.header },
      success(res: any) {
        if (res.data.code === 401) {
          tryRefreshToken().then(() => {
            requestInternal<T>(opt).then(resolve).catch(reject)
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

export function request<T>(method: string, url: string, data?: any): RequestResult<T>
export function request<T>(options: WechatMiniprogram.RequestOption): RequestResult<T>
export function request<T>(arg1: any, arg2?: string, arg3?: any): RequestResult<T> {
  if (typeof arg1 === 'string') {
    return requestInternal<T>({ method: arg1 as any, url: arg2!, data: arg3 })
  }
  return requestInternal<T>(arg1)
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
