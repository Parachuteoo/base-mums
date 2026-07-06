export interface PaymentOrder {
  id: number
  order_no: string
  user_id: number
  exhibition_id: number
  slot_id: number
  total_amount: number
  paid_amount: number
  refund_amount: number
  order_status: string // UNPAID | PAID | PARTIAL_REFUND | FULL_REFUND | CLOSED
  payment_method: string | null
  transaction_id: string | null
  paid_time: string | null
  remark: string | null
  create_time: string
  items?: OrderItem[]
  tickets?: TicketInfo[]
}

export interface OrderItem {
  id: number
  order_no: string
  ticket_type: string
  quantity: number
  unit_price: number
  subtotal: number
}

export interface TicketInfo {
  id: number
  ticket_no: string
  ticket_type: string
  verify_status: string // UNUSED | USED | REFUNDED
}

export interface OrderQuery {
  pageNum?: number
  pageSize?: number
  orderStatus?: string
  startDate?: string
  endDate?: string
  keyword?: string
}

export interface CreateOrderRequest {
  user_id: number
  exhibition_id: number
  slot_id: number
  items: { ticket_type: string; quantity: number; unit_price?: number }[]
  remark?: string
}

export interface PayOrderRequest {
  order_no: string
  payment_method: string // WECHAT | ALIPAY | COUNTER_CASH
}

export interface RefundRequest {
  order_no: string
  refund_reason: string
  ticket_ids?: number[]
  operator_id: number
}

export interface ReconciliationReport {
  date: string
  total_orders: number
  total_amount: number
  total_refunds: number
  total_refund_amount: number
  net_amount: number
}
