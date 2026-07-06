import { useState, useEffect, useCallback } from 'react'
import { Table, Button, Tag, message } from 'antd'
import { CheckOutlined } from '@ant-design/icons'
import type { ColumnsType } from 'antd/es/table'
import type { Notification } from '@/types/common'
import { getNotifications, markRead } from '@/api/common'

export default function NotificationPage() {
  const [notifications, setNotifications] = useState<Notification[]>([])
  const [total, setTotal] = useState(0)
  const [pageNum, setPageNum] = useState(1)
  const [pageSize] = useState(20)
  const [loading, setLoading] = useState(false)

  const loadNotifications = useCallback(async () => {
    setLoading(true)
    try {
      const res = await getNotifications(pageNum, pageSize)
      if (res.code === 200) {
        setNotifications(res.data.records)
        setTotal(res.data.total)
      }
    } finally {
      setLoading(false)
    }
  }, [pageNum, pageSize])

  useEffect(() => {
    loadNotifications()
  }, [loadNotifications])

  const handleMarkRead = async (id: number) => {
    await markRead(id)
    message.success('已标记为已读')
    loadNotifications()
  }

  const columns: ColumnsType<Notification> = [
    { title: '标题', dataIndex: 'title', key: 'title' },
    {
      title: '内容',
      dataIndex: 'content',
      key: 'content',
      render: (v: string) => (v.length > 50 ? `${v.slice(0, 50)}...` : v),
    },
    {
      title: '状态',
      dataIndex: 'is_read',
      key: 'is_read',
      render: (r: number) => (
        <Tag color={r === 0 ? 'blue' : 'default'}>{r === 0 ? '未读' : '已读'}</Tag>
      ),
    },
    { title: '时间', dataIndex: 'create_time', key: 'create_time' },
    {
      title: '操作',
      key: 'actions',
      render: (_, record) =>
        record.is_read === 0 ? (
          <Button type="link" size="small" icon={<CheckOutlined />} onClick={() => handleMarkRead(record.id)}>
            标为已读
          </Button>
        ) : null,
    },
  ]

  return (
    <div>
      <Table
        rowKey="id"
        columns={columns}
        dataSource={notifications}
        loading={loading}
        pagination={{
          current: pageNum,
          pageSize,
          total,
          onChange: (p) => setPageNum(p),
          showTotal: (t) => `共 ${t} 条`,
        }}
      />
    </div>
  )
}
