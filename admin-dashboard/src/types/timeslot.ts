export interface TimeSlot {
  id: number
  exhibition_id: number
  slot_date: string
  start_time: string
  end_time: string
  max_capacity: number
  reserved_count: number
}

export interface CreateTimeslotRequest {
  exhibition_id: number
  slot_date: string
  start_time: string
  end_time: string
  max_capacity: number
}

export interface TimeSlotCapacity {
  max_capacity: number
  reserved_count: number
  remaining: number
}
