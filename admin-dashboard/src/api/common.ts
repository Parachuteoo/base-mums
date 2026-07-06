import { api } from './client'; import type { ApiResponse } from '@/types/api'; import type { UploadedFile, Notification } from '@/types/common'

export async function uploadFile(file: File) { const fd = new FormData(); fd.append('file', file); return (await api.post<ApiResponse<UploadedFile>>('/api/file/upload', fd, { headers: { 'Content-Type': 'multipart/form-data' } })).data }
export async function getNotifications(pageNum = 1, pageSize = 20) { return (await api.get<ApiResponse<{ total: number; records: Notification[] }>>('/api/notification/my', { params: { pageNum, pageSize } })).data }
export async function getUnreadCount() { return (await api.get<ApiResponse<number>>('/api/notification/unread-count')).data }
export async function markRead(id: number) { return (await api.put<ApiResponse<null>>(`/api/notification/${id}/read`)).data }
