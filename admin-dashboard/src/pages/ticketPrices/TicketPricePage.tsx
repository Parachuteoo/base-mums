import { useState, useEffect, useCallback } from 'react'
import { Table, Button, Space, Select, Tag, message } from 'antd'
import { PlusOutlined } from '@ant-design/icons'
import type { ColumnsType } from 'antd/es/table'
import type { TicketPriceConfig } from '@/types/ticketPrice'
import type { Exhibition } from '@/types/exhibition'
import { getTicketPrices } from '@/api/ticketPrices'
import { getExhibitions } from '@/api/exhibitions'
import TicketPriceFormModal from './TicketPriceFormModal'

const typeLabels: Record<string, string> = {
  FREE: '免费',
  ADULT: '成人票',
  CHILD: '儿童票',
  STUDENT: '学生票',
  SENIOR: '老年票',
}

const typeColors: Record<string, string> = {
  FREE: 'green',
  ADULT: 'blue',
  CHILD: 'orange',
  STUDENT: 'purple',
  SENIOR: 'cyan',
}

export default function TicketPricePage() {
  const [exhibitionId, setExhibitionId] = useState<number | null>(null)
  const [exhibitions, setExhibitions] = useState<Exhibition[]>([])
  const [prices, setPrices] = useState<TicketPriceConfig[]>([])
  const [loading, setLoading] = useState(false)
  const [modalOpen, setModalOpen] = useState(false)

  const loadExhibitions = useCallback(async () => {
    const res = await getExhibitions({ pageSize: 999 })
    if (res.code === 200) setExhibitions(res.data.records)
  }, [])

  useEffect(() => {
    loadExhibitions()
  }, [loadExhibitions])

  const loadPrices = useCallback(async () => {
    if (!exhibitionId) return
    setLoading(true)
    try {
      const res = await getTicketPrices(exhibitionId)
      if (res.code === 200) setPrices(res.data)
    } finally {
      setLoading(false)
    }
  }, [exhibitionId])

  useEffect(() => {
    loadPrices()
  }, [loadPrices])

  const columns: ColumnsType<TicketPriceConfig> = [
    {
      title: '票种',
      dataIndex: 'ticket_type',
      key: 'ticket_type',
      render: (t: string) => <Tag color={typeColors[t]}>{typeLabels[t]}</Tag>,
    },
    {
      title: '价格',
      dataIndex: 'price',
      key: 'price',
      render: (p: number) => `¥${p.toFixed(2)}`,
    },
    { title: '说明', dataIndex: 'description', key: 'description', render: (v) => v || '-' },
  ]

  return (
    <div>
      <Space style={{ marginBottom: 16 }}>
        <Select
          placeholder="选择展览"
          style={{ width: 300 }}
          value={exhibitionId}
          onChange={(v) => setExhibitionId(v)}
          showSearch
          optionFilterProp="label"
          options={exhibitions.map((e) => ({ value: e.id, label: `${e.exhibition_name} (${e.exhibition_code})` }))}
        />
        <Button
          type="primary"
          icon={<PlusOutlined />}
          disabled={!exhibitionId}
          onClick={() => setModalOpen(true)}
        >
          新增票价
        </Button>
      </Space>

      <Table
        rowKey="id"
        columns={columns}
        dataSource={prices}
        loading={loading}
        pagination={false}
      />

      <TicketPriceFormModal
        open={modalOpen}
        exhibitionId={exhibitionId || 0}
        onClose={() => setModalOpen(false)}
        onSuccess={loadPrices}
      />
    </div>
  )
}
