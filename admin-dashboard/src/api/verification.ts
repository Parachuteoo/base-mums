import { api } from './client'
import type { ApiResponse } from '@/types/api'
import type { OccupancyData } from '@/types/verification'

export async function getOccupancy(exhibitionId: number): Promise<ApiResponse<OccupancyData>> {
  const res = await api.get<ApiResponse<OccupancyData>>(`/api/verify/occupancy/${exhibitionId}`)
  return res.data
}
