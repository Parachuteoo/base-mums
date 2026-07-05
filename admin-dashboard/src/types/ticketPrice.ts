export type TicketType = 'FREE' | 'ADULT' | 'CHILD' | 'STUDENT' | 'SENIOR'

export interface TicketPriceConfig {
  id: number
  exhibition_id: number
  ticket_type: TicketType
  price: number
  description: string | null
}

export interface CreateTicketPriceRequest {
  exhibition_id: number
  ticket_type: TicketType
  price: number
  description?: string
}
