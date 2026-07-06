export interface Ticket {
  id: number
  ticket_no: string
  order_no: string
  ticket_type: string
  verify_status: string // UNUSED | USED | REFUNDED
  verify_time: string | null
  create_time: string
}
