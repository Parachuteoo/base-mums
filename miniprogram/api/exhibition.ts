import { request } from './request'

export interface Exhibition {
  id: number
  exhibition_code: string
  exhibition_name: string
  description: string | null
  start_date: string
  end_date: string
  status: number
  poster_url: string | null
  venue: string | null
}

export function getPublishedExhibitions() {
  return request<Exhibition[]>('GET', '/api/exhibition/published')
}

export function getExhibitionDetail(id: number) {
  return request<Exhibition>('GET', `/api/exhibition/${id}`)
}
