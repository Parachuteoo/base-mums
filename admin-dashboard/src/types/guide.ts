export interface Guide {
  id: number; name: string; phone: string; languages: string; bio: string | null
  avatar_url: string | null; status: number; rating: number; review_count: number
  create_time: string
}
export interface GuideQuery { pageNum?: number; pageSize?: number; keyword?: string; status?: number }
export interface CreateGuideRequest { name: string; phone: string; languages?: string; bio?: string; avatar_url?: string }
export interface GuideSchedule {
  id: number; guide_id: number; schedule_date: string; start_time: string; end_time: string
  max_appointments: number; booked_count: number
}
export interface CreateScheduleRequest { guide_id: number; schedule_date: string; start_time: string; end_time: string; max_appointments: number }
export interface GuideAppointment {
  id: number; guide_id: number; schedule_id: number; exhibition_id: number; user_id: number
  visitor_count: number; status: string; create_time: string
}
export interface GuideReview { id: number; guide_id: number; user_id: number; appointment_id: number; rating: number; content: string; create_time: string }
