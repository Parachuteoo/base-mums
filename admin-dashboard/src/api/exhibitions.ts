import { api } from './client'
import type { ApiResponse, PageResult } from '@/types/api'
import type {
  Exhibition,
  ExhibitionQuery,
  CreateExhibitionRequest,
  UpdateExhibitionRequest,
} from '@/types/exhibition'

export async function getPublishedExhibitions(): Promise<ApiResponse<Exhibition[]>> {
  const res = await api.get<ApiResponse<Exhibition[]>>('/api/exhibition/published')
  return res.data
}

export async function getExhibitions(
  query: ExhibitionQuery,
): Promise<ApiResponse<PageResult<Exhibition>>> {
  const res = await api.get<ApiResponse<PageResult<Exhibition>>>('/api/exhibition', { params: query })
  return res.data
}

export async function getExhibition(id: number): Promise<ApiResponse<Exhibition>> {
  const res = await api.get<ApiResponse<Exhibition>>(`/api/exhibition/${id}`)
  return res.data
}

export async function createExhibition(
  data: CreateExhibitionRequest,
): Promise<ApiResponse<Exhibition>> {
  const res = await api.post<ApiResponse<Exhibition>>('/api/exhibition', data)
  return res.data
}

export async function updateExhibition(
  id: number,
  data: UpdateExhibitionRequest,
): Promise<ApiResponse<Exhibition>> {
  const res = await api.put<ApiResponse<Exhibition>>(`/api/exhibition/${id}`, data)
  return res.data
}

export async function publishExhibition(id: number): Promise<ApiResponse<null>> {
  const res = await api.post<ApiResponse<null>>(`/api/exhibition/${id}/publish`)
  return res.data
}

export async function closeExhibition(id: number): Promise<ApiResponse<null>> {
  const res = await api.post<ApiResponse<null>>(`/api/exhibition/${id}/close`)
  return res.data
}

export async function deleteExhibition(id: number): Promise<ApiResponse<null>> {
  const res = await api.delete<ApiResponse<null>>(`/api/exhibition/${id}`)
  return res.data
}
