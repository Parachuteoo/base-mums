import { api } from './client'
import type { ApiResponse, PageResult } from '@/types/api'
import type {
  PaymentOrder, OrderQuery, CreateOrderRequest,
  PayOrderRequest, RefundRequest, ReconciliationReport,
} from '@/types/order'

export async function getOrders(query: OrderQuery): Promise<ApiResponse<PageResult<PaymentOrder>>> {
  const res = await api.get<ApiResponse<PageResult<PaymentOrder>>>('/api/payment/order/page', { params: query })
  return res.data
}

export async function getOrder(orderNo: string): Promise<ApiResponse<PaymentOrder>> {
  const res = await api.get<ApiResponse<PaymentOrder>>(`/api/payment/order/${orderNo}`)
  return res.data
}

export async function createOrder(data: CreateOrderRequest): Promise<ApiResponse<PaymentOrder>> {
  const res = await api.post<ApiResponse<PaymentOrder>>('/api/payment/order/create', data)
  return res.data
}

export async function payOrder(data: PayOrderRequest): Promise<ApiResponse<PaymentOrder>> {
  const res = await api.post<ApiResponse<PaymentOrder>>('/api/payment/order/pay', data)
  return res.data
}

export async function refundOrder(data: RefundRequest): Promise<ApiResponse<PaymentOrder>> {
  const res = await api.post<ApiResponse<PaymentOrder>>('/api/payment/order/refund', data)
  return res.data
}

export async function onsiteOrder(data: CreateOrderRequest): Promise<ApiResponse<PaymentOrder>> {
  const res = await api.post<ApiResponse<PaymentOrder>>('/api/payment/order/onsite', data)
  return res.data
}

export async function getReconciliation(date: string): Promise<ApiResponse<ReconciliationReport>> {
  const res = await api.get<ApiResponse<ReconciliationReport>>('/api/payment/reconciliation', { params: { date } })
  return res.data
}
