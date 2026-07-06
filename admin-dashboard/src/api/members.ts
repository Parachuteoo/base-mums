import { api } from './client'; import type { ApiResponse } from '@/types/api'; import type { Member, PointRecord } from '@/types/member'

export async function getMyMember() { return (await api.get<ApiResponse<Member>>('/api/member/me')).data }
export async function earnPoints(d: { user_id: number; points: number; type: string; ref_id?: string; remark?: string }) { return (await api.post<ApiResponse<Member>>('/api/member/earn-points', d)).data }
export async function spendPoints(d: { user_id: number; points: number; type: string; ref_id?: string; remark?: string }) { return (await api.post<ApiResponse<Member>>('/api/member/spend-points', d)).data }
export async function getPointRecords() { return (await api.get<ApiResponse<PointRecord[]>>('/api/member/records')).data }
export async function buyCard(userId: number, cardType: string) { return (await api.post<ApiResponse<Member>>(`/api/member/buy-card?userId=${userId}&cardType=${cardType}`)).data }
