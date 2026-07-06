import { useState, useEffect, useCallback } from 'react'
import { Table, Button, Space, Tag, Modal, Select, InputNumber, message } from 'antd'
import { CreditCardOutlined, OrderedListOutlined } from '@ant-design/icons'
import type { ColumnsType } from 'antd/es/table'
import type { Member, PointRecord } from '@/types/member'
import { getMyMember, getPointRecords, buyCard } from '@/api/members'

const levelColorMap: Record<string, string> = {
  BRONZE: '#cd7f32',
  SILVER: '#c0c0c0',
  GOLD: '#ffd700',
  PLATINUM: '#e5e4e2',
}

export default function MemberPage() {
  const [members, setMembers] = useState<Member[]>([])
  const [loading, setLoading] = useState(false)

  // Point Records Modal
  const [recordsModalOpen, setRecordsModalOpen] = useState(false)
  const [records, setRecords] = useState<PointRecord[]>([])
  const [recordsLoading, setRecordsLoading] = useState(false)

  // Purchase Card Modal
  const [cardModalOpen, setCardModalOpen] = useState(false)
  const [cardUserId, setCardUserId] = useState<number | undefined>(undefined)
  const [cardType, setCardType] = useState<string>('SILVER')

  const loadMembers = useCallback(async () => {
    setLoading(true)
    try {
      const res = await getMyMember()
      if (res.code === 200) {
        const data = res.data
        setMembers(Array.isArray(data) ? data : [data])
      }
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    loadMembers()
  }, [loadMembers])

  const handleViewRecords = async () => {
    setRecordsModalOpen(true)
    setRecordsLoading(true)
    try {
      const res = await getPointRecords()
      if (res.code === 200) {
        setRecords(res.data)
      }
    } finally {
      setRecordsLoading(false)
    }
  }

  const handleBuyCard = async () => {
    if (!cardUserId) {
      message.warning('请输入用户ID')
      return
    }
    await buyCard(cardUserId, cardType)
    message.success('购卡成功')
    setCardModalOpen(false)
    loadMembers()
  }

  const columns: ColumnsType<Member> = [
    { title: '用户ID', dataIndex: 'user_id', key: 'user_id' },
    {
      title: '等级',
      dataIndex: 'level',
      key: 'level',
      render: (level: string) => (
        <Tag color={levelColorMap[level] || 'default'}>{level}</Tag>
      ),
    },
    { title: '总积分', dataIndex: 'total_points', key: 'total_points' },
    { title: '可用积分', dataIndex: 'available_points', key: 'available_points' },
    {
      title: '会员卡号',
      dataIndex: 'member_card_no',
      key: 'member_card_no',
      render: (v: string | null) => v || '-',
    },
    {
      title: '卡有效期',
      dataIndex: 'card_expire_at',
      key: 'card_expire_at',
      render: (v: string | null) => v || '-',
    },
    {
      title: '操作',
      key: 'actions',
      render: () => (
        <Space>
          <Button type="link" size="small" icon={<OrderedListOutlined />} onClick={handleViewRecords}>
            积分流水
          </Button>
        </Space>
      ),
    },
  ]

  const recordColumns: ColumnsType<PointRecord> = [
    { title: '积分', dataIndex: 'points', key: 'points' },
    { title: '类型', dataIndex: 'type', key: 'type' },
    { title: '关联ID', dataIndex: 'ref_id', key: 'ref_id', render: (v: string | null) => v || '-' },
    { title: '备注', dataIndex: 'remark', key: 'remark', render: (v: string | null) => v || '-' },
    { title: '时间', dataIndex: 'create_time', key: 'create_time' },
  ]

  return (
    <div>
      <Space style={{ marginBottom: 16 }}>
        <Button type="primary" icon={<CreditCardOutlined />} onClick={() => setCardModalOpen(true)}>
          购买会员卡
        </Button>
      </Space>

      <Table
        rowKey="id"
        columns={columns}
        dataSource={members}
        loading={loading}
        pagination={false}
      />

      {/* Point Records Modal */}
      <Modal
        title="积分流水"
        open={recordsModalOpen}
        onCancel={() => setRecordsModalOpen(false)}
        footer={null}
        width={700}
      >
        <Table
          rowKey="id"
          columns={recordColumns}
          dataSource={records}
          loading={recordsLoading}
          pagination={false}
          size="small"
        />
      </Modal>

      {/* Purchase Card Modal */}
      <Modal
        title="购买会员卡"
        open={cardModalOpen}
        onOk={handleBuyCard}
        onCancel={() => {
          setCardModalOpen(false)
          setCardUserId(undefined)
          setCardType('SILVER')
        }}
        destroyOnClose
      >
        <Space direction="vertical" style={{ width: '100%' }} size="middle">
          <div>
            <span style={{ display: 'inline-block', width: 80 }}>用户ID：</span>
            <InputNumber
              placeholder="请输入用户ID"
              style={{ width: 200 }}
              value={cardUserId}
              onChange={(v) => setCardUserId(v ?? undefined)}
            />
          </div>
          <div>
            <span style={{ display: 'inline-block', width: 80 }}>卡类型：</span>
            <Select
              style={{ width: 200 }}
              value={cardType}
              onChange={(v) => setCardType(v)}
              options={[
                { value: 'SILVER', label: 'SILVER' },
                { value: 'GOLD', label: 'GOLD' },
                { value: 'PLATINUM', label: 'PLATINUM' },
              ]}
            />
          </div>
        </Space>
      </Modal>
    </div>
  )
}
