import { request } from './request'

export function generateQrCode(ticketNo: string) {
  return request<{ payload: string; expires_in: number; ticket_no: string }>('GET', '/api/qrcode/generate?ticketNo=' + ticketNo)
}

export function getMyTickets() {
  return request<any[]>('GET', '/api/ticket/my-tickets')
}
