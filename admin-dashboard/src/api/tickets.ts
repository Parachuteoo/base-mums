import { api } from './client'
import type { ApiResponse } from '@/types/api'
import type { Ticket } from '@/types/ticket'

export async function getMyTickets(): Promise<ApiResponse<Ticket[]>> {
  const res = await api.get<ApiResponse<Ticket[]>>('/api/ticket/my-tickets')
  return res.data
}

export async function getTicketsByOrder(orderNo: string): Promise<ApiResponse<Ticket[]>> {
  const res = await api.get<ApiResponse<Ticket[]>>(`/api/ticket/by-order/${orderNo}`)
  return res.data
}
