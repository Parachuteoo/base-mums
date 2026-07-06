import { request } from './request'

export function getAvailableTimeslots(exhibitionId: number, date: string) {
  return request<any[]>('GET', '/api/timeslot/available', { exhibitionId, date })
}

export function getTicketPrices(exhibitionId: number) {
  return request<any[]>('GET', `/api/ticket-price/exhibition/${exhibitionId}`)
}
