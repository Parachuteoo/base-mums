export interface Exhibition {
  id: number
  exhibition_code: string
  exhibition_name: string
  description: string | null
  start_date: string
  end_date: string
  status: number // 0=草稿, 1=已发布, 2=已关闭
  poster_url: string | null
  organizer: string | null
  venue: string | null
  create_time: string
}

export interface ExhibitionQuery {
  pageNum?: number
  pageSize?: number
  keyword?: string
  status?: number
}

export interface CreateExhibitionRequest {
  exhibition_code: string
  exhibition_name: string
  description?: string
  start_date: string
  end_date: string
  poster_url?: string
  organizer?: string
  venue?: string
}

export interface UpdateExhibitionRequest {
  exhibition_name?: string
  description?: string
  start_date?: string
  end_date?: string
  poster_url?: string
  organizer?: string
  venue?: string
}
