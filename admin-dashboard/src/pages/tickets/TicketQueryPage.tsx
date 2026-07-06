import { useState, useEffect, useCallback } from 'react'
import { Table, Input, Tag } from 'antd'
import { SearchOutlined } from '@ant-design/icons'
import type { ColumnsType } from 'antd/es/table'
import type { Ticket } from '@/types/ticket'
import { getMyTickets, getTicketsByOrder } from '@/api/tickets'

const verifyStatusMap: Record<string, { color: string; text: string }> = {
  UNUSED: { color: 'blue', text: '未使用' },
  USED: { color: 'green', text: '已使用' },
  REFUNDED: { color: 'red', text: '已退款' },
}

export default function TicketQueryPage() {
  const [tickets, setTickets] = useState<Ticket[]>([])
  const [loading, setLoading] = useState(false)
  const [orderNo, setOrderNo] = useState('')

  const loadTickets = useCallback(async () => {
    setLoading(true)
    try {
      const res = orderNo
        ? await getTicketsByOrder(orderNo)
        : await getMyTickets()
      if (res.code === 200) {
        setTickets(res.data)
      }
    } finally {
      setLoading(false)
    }
  }, [orderNo])

  useEffect(() => {
    loadTickets()
  }, [loadTickets])

  const columns: ColumnsType<Ticket> = [
    { title: '票号', dataIndex: 'ticket_no', key: 'ticket_no' },
    { title: '订单号', dataIndex: 'order_no', key: 'order_no' },
    {
      title: '票种',
      dataIndex: 'ticket_type',
      key: 'ticket_type',
      render: (v: string) => <Tag>{v}</Tag>,
    },
    {
      title: '核销状态',
      dataIndex: 'verify_status',
      key: 'verify_status',
      render: (s: string) => (
        <Tag color={verifyStatusMap[s]?.color}>{verifyStatusMap[s]?.text || s}</Tag>
      ),
    },
    { title: '创建时间', dataIndex: 'create_time', key: 'create_time' },
  ]

  return (
    <div>
      <Input.Search
        placeholder="搜索订单号"
        allowClear
        value={orderNo}
        onChange={(e) => setOrderNo(e.target.value)}
        onSearch={(v) => setOrderNo(v)}
        style={{ width: 280, marginBottom: 16 }}
        prefix={<SearchOutlined />}
      />

      <Table
        rowKey="id"
        columns={columns}
        dataSource={tickets}
        loading={loading}
        pagination={{ showTotal: (t) => `共 ${t} 条` }}
      />
    </div>
  )
}
