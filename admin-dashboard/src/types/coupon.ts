export interface CouponTemplate { id: number; name: string; type: string; discount_value: number; min_amount: number; total_quantity: number; points_required: number; description: string | null }
export interface UserCoupon { id: number; template_id: number; coupon_code: string; status: string; expire_time: string }
