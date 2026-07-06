import { api } from './client'; import type { ApiResponse, PageResult } from '@/types/api'
import type { Guide, GuideQuery, CreateGuideRequest, GuideSchedule, CreateScheduleRequest, GuideAppointment, GuideReview } from '@/types/guide'

export async function getGuides(q: GuideQuery) { return (await api.get<ApiResponse<PageResult<Guide>>>('/api/guide', { params: q })).data }
export async function createGuide(d: CreateGuideRequest) { return (await api.post<ApiResponse<Guide>>('/api/guide', d)).data }
export async function updateGuide(id: number, d: Partial<CreateGuideRequest>) { return (await api.put<ApiResponse<Guide>>(`/api/guide/${id}`, d)).data }
export async function setGuideStatus(id: number, status: number) { return (await api.put<ApiResponse<null>>(`/api/guide/${id}/status?status=${status}`)).data }
export async function deleteGuide(id: number) { return (await api.delete<ApiResponse<null>>(`/api/guide/${id}`)).data }
export async function getGuideSchedules(guideId: number) { return (await api.get<ApiResponse<GuideSchedule[]>>(`/api/guide-schedule/guide/${guideId}`)).data }
export async function createSchedule(d: CreateScheduleRequest) { return (await api.post<ApiResponse<GuideSchedule>>('/api/guide-schedule', d)).data }
export async function deleteSchedule(id: number) { return (await api.delete<ApiResponse<null>>(`/api/guide-schedule/${id}`)).data }
export async function getMyAppointments() { return (await api.get<ApiResponse<GuideAppointment[]>>('/api/guide-appointment/my')).data }
export async function cancelAppointment(id: number) { return (await api.put<ApiResponse<null>>(`/api/guide-appointment/${id}/cancel`)).data }
export async function completeAppointment(id: number) { return (await api.put<ApiResponse<null>>(`/api/guide-appointment/${id}/complete`)).data }
export async function getGuideReviews(guideId: number) { return (await api.get<ApiResponse<GuideReview[]>>(`/api/guide-review?guideId=${guideId}`)).data }
