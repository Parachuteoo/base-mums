import { api } from './client'; import type { ApiResponse } from '@/types/api'; import type { CouponTemplate, UserCoupon } from '@/types/coupon'

export async function getCouponTemplates() { return (await api.get<ApiResponse<CouponTemplate[]>>('/api/coupon/templates')).data }
export async function createCouponTemplate(d: any) { return (await api.post<ApiResponse<CouponTemplate>>('/api/coupon/templates', d)).data }
export async function exchangeCoupon(templateId: number) { return (await api.post<ApiResponse<UserCoupon>>('/api/coupon/exchange', { template_id: templateId })).data }
export async function getMyCoupons() { return (await api.get<ApiResponse<UserCoupon[]>>('/api/coupon/my')).data }
export async function useCoupon(d: { coupon_code: string; order_no: string }) { return (await api.post<ApiResponse<null>>('/api/coupon/use', d)).data }
