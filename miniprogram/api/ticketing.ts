import { request } from './request'

export interface CreateOrderData {
  user_id: number
  exhibition_id: number
  slot_id: number
  items: { ticket_type: string; quantity: number; unit_price?: number }[]
}

export function createOrder(data: CreateOrderData) {
  return request<any>('POST', '/api/payment/order/create', data)
}

export function payOrder(data: { order_no: string; payment_method: string }) {
  return request<any>('POST', '/api/payment/order/pay', data)
}

export function getOrders(params?: any) {
  return request<any>('GET', '/api/payment/order/page', params)
}

export function refundOrder(data: { order_no: string; refund_reason: string; operator_id: number }) {
  return request<any>('POST', '/api/payment/order/refund', data)
}
