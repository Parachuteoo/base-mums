import { api } from './client'
import type { ApiResponse } from '@/types/api'
import type { TicketPriceConfig, CreateTicketPriceRequest } from '@/types/ticketPrice'

export async function getTicketPrices(
  exhibitionId: number,
): Promise<ApiResponse<TicketPriceConfig[]>> {
  const res = await api.get<ApiResponse<TicketPriceConfig[]>>(
    `/api/ticket-price/exhibition/${exhibitionId}`,
  )
  return res.data
}

export async function createTicketPrice(
  data: CreateTicketPriceRequest,
): Promise<ApiResponse<TicketPriceConfig>> {
  const res = await api.post<ApiResponse<TicketPriceConfig>>('/api/ticket-price', data)
  return res.data
}
