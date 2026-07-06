import { useState, useEffect, useCallback } from 'react'
import { Card, Select, Typography } from 'antd'
import { TeamOutlined } from '@ant-design/icons'
import type { Exhibition } from '@/types/exhibition'
import type { OccupancyData } from '@/types/verification'
import { getPublishedExhibitions } from '@/api/exhibitions'
import { getOccupancy } from '@/api/verification'

const { Title } = Typography

export default function VerifyRecordPage() {
  const [exhibitions, setExhibitions] = useState<Exhibition[]>([])
  const [selectedExhibitionId, setSelectedExhibitionId] = useState<number | undefined>()
  const [occupancy, setOccupancy] = useState<OccupancyData | null>(null)
  const [loadingExhibitions, setLoadingExhibitions] = useState(false)
  const [loadingOccupancy, setLoadingOccupancy] = useState(false)

  useEffect(() => {
    setLoadingExhibitions(true)
    getPublishedExhibitions()
      .then((res) => {
        if (res.code === 200) {
          setExhibitions(res.data)
        }
      })
      .finally(() => setLoadingExhibitions(false))
  }, [])

  const loadOccupancy = useCallback(async (exhibitionId: number) => {
    setLoadingOccupancy(true)
    try {
      const res = await getOccupancy(exhibitionId)
      if (res.code === 200) {
        setOccupancy(res.data)
      }
    } finally {
      setLoadingOccupancy(false)
    }
  }, [])

  const handleExhibitionChange = (value: number) => {
    setSelectedExhibitionId(value)
    loadOccupancy(value)
  }

  return (
    <div>
      <Title level={4}>核销记录</Title>

      <div style={{ marginBottom: 16 }}>
        <span style={{ marginRight: 8 }}>选择展览</span>
        <Select
          placeholder="请选择展览"
          allowClear
          style={{ width: 280 }}
          loading={loadingExhibitions}
          value={selectedExhibitionId}
          onChange={handleExhibitionChange}
          options={exhibitions.map((e) => ({
            label: e.exhibition_name,
            value: e.id,
          }))}
        />
      </div>

      <Card loading={loadingOccupancy} style={{ width: 320 }}>
        <Card.Meta
          avatar={<TeamOutlined style={{ fontSize: 32, color: '#1677ff' }} />}
          title="在馆人数"
          description={
            occupancy
              ? `${occupancy.current_count} / ${occupancy.max_capacity}`
              : '请选择展览查看在馆人数'
          }
        />
      </Card>
    </div>
  )
}
