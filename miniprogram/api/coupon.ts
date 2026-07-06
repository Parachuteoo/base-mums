import { request } from './request'

export function getMyCoupons() {
  return request<any[]>('GET', '/api/coupon/my')
}

export function getCouponTemplates() {
  return request<any[]>('GET', '/api/coupon/templates')
}

export function exchangeCoupon(templateId: number) {
  return request<any>('POST', '/api/coupon/exchange', { template_id: templateId })
}
