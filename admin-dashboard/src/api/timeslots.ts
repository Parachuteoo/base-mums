import { api } from './client'
import type { ApiResponse } from '@/types/api'
import type { TimeSlot, CreateTimeslotRequest, TimeSlotCapacity } from '@/types/timeslot'

export async function getTimeslotsByExhibition(
  exhibitionId: number,
): Promise<ApiResponse<TimeSlot[]>> {
  const res = await api.get<ApiResponse<TimeSlot[]>>(`/api/timeslot/exhibition/${exhibitionId}`)
  return res.data
}

export async function getAvailableTimeslots(
  exhibitionId: number,
  date: string,
): Promise<ApiResponse<TimeSlot[]>> {
  const res = await api.get<ApiResponse<TimeSlot[]>>('/api/timeslot/available', {
    params: { exhibitionId, date },
  })
  return res.data
}

export async function getTimeslotCapacity(id: number): Promise<ApiResponse<TimeSlotCapacity>> {
  const res = await api.get<ApiResponse<TimeSlotCapacity>>(`/api/timeslot/${id}/capacity`)
  return res.data
}

export async function createTimeslot(data: CreateTimeslotRequest): Promise<ApiResponse<TimeSlot>> {
  const res = await api.post<ApiResponse<TimeSlot>>('/api/timeslot', data)
  return res.data
}

export async function batchCreateTimeslots(
  data: CreateTimeslotRequest[],
): Promise<ApiResponse<TimeSlot[]>> {
  const res = await api.post<ApiResponse<TimeSlot[]>>('/api/timeslot/batch', data)
  return res.data
}

export async function deleteTimeslot(id: number): Promise<ApiResponse<null>> {
  const res = await api.delete<ApiResponse<null>>(`/api/timeslot/${id}`)
  return res.data
}
