export interface VerifyRecord {
  id: number
  ticket_no: string
  verify_result: string // SUCCESS | FAILED | DUPLICATE
  device_id: string | null
  operator_id: number | null
  verify_time: string
}

export interface OccupancyData {
  exhibition_id: number
  current_count: number
  max_capacity: number
}
