import { request } from './request'

export function getMyMember() {
  return request<any>('GET', '/api/member/me')
}

export function getPointRecords() {
  return request<any[]>('GET', '/api/member/records')
}
