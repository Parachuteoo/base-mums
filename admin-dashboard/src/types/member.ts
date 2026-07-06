export interface Member {
  id: number; user_id: number; level: string; total_points: number; available_points: number
  member_card_no: string | null; card_expire_at: string | null
}
export interface PointRecord { id: number; user_id: number; points: number; type: string; ref_id: string | null; remark: string | null; create_time: string }
