import { useState, useEffect, useCallback } from 'react'
import {
  Tabs, Table, Button, Space, Input, Tag, Modal, Form, Select, DatePicker, TimePicker,
  InputNumber, Rate, Popconfirm, message,
} from 'antd'
import { PlusOutlined, EditOutlined, DeleteOutlined, StopOutlined, CheckCircleOutlined } from '@ant-design/icons'
import type { ColumnsType } from 'antd/es/table'
import dayjs from 'dayjs'
import type { Guide, GuideSchedule, GuideAppointment, GuideReview, CreateGuideRequest, CreateScheduleRequest } from '@/types/guide'
import {
  getGuides, createGuide, updateGuide, setGuideStatus, deleteGuide,
  getGuideSchedules, createSchedule, deleteSchedule,
  getMyAppointments, cancelAppointment, completeAppointment,
  getGuideReviews,
} from '@/api/guides'

const statusMap: Record<number, { color: string; text: string }> = {
  0: { color: 'red', text: '禁用' },
  1: { color: 'green', text: '正常' },
}

export default function GuidePage() {
  // ---------- Guides state (Tab 1) ----------
  const [guides, setGuides] = useState<Guide[]>([])
  const [guidesTotal, setGuidesTotal] = useState(0)
  const [pageNum, setPageNum] = useState(1)
  const [pageSize] = useState(10)
  const [keyword, setKeyword] = useState('')
  const [guidesLoading, setGuidesLoading] = useState(false)

  // Guide form modal
  const [guideModalOpen, setGuideModalOpen] = useState(false)
  const [editingGuide, setEditingGuide] = useState<Guide | null>(null)
  const [guideForm] = Form.useForm<CreateGuideRequest>()

  // ---------- Schedule state (Tab 2) ----------
  const [selectedGuideId, setSelectedGuideId] = useState<number | undefined>()
  const [schedules, setSchedules] = useState<GuideSchedule[]>([])
  const [schedulesLoading, setSchedulesLoading] = useState(false)
  const [scheduleModalOpen, setScheduleModalOpen] = useState(false)
  const [scheduleForm] = Form.useForm()

  // ---------- Appointment state (Tab 3) ----------
  const [appointments, setAppointments] = useState<GuideAppointment[]>([])
  const [appointmentsLoading, setAppointmentsLoading] = useState(false)

  // ---------- Review state (Tab 4) ----------
  const [reviewGuideId, setReviewGuideId] = useState<number | undefined>()
  const [reviews, setReviews] = useState<GuideReview[]>([])
  const [reviewsLoading, setReviewsLoading] = useState(false)

  // Guide lookup map for display
  const guideMap = new Map(guides.map((g) => [g.id, g]))

  // ==================== Tab 1: Guides ====================

  const loadGuides = useCallback(async () => {
    setGuidesLoading(true)
    try {
      const res = await getGuides({ pageNum, pageSize, keyword: keyword || undefined })
      if (res.code === 200) {
        setGuides(res.data.records)
        setGuidesTotal(res.data.total)
      }
    } finally {
      setGuidesLoading(false)
    }
  }, [pageNum, pageSize, keyword])

  useEffect(() => {
    loadGuides()
  }, [loadGuides])

  const handleCreateGuide = () => {
    setEditingGuide(null)
    guideForm.resetFields()
    setGuideModalOpen(true)
  }

  const handleEditGuide = (record: Guide) => {
    setEditingGuide(record)
    guideForm.setFieldsValue({
      name: record.name,
      phone: record.phone,
      languages: record.languages || undefined,
      bio: record.bio || undefined,
      avatar_url: record.avatar_url || undefined,
    })
    setGuideModalOpen(true)
  }

  const handleGuideFormSubmit = async () => {
    const values = await guideForm.validateFields()
    if (editingGuide) {
      await updateGuide(editingGuide.id, values)
      message.success('更新成功')
    } else {
      await createGuide(values)
      message.success('创建成功')
    }
    setGuideModalOpen(false)
    loadGuides()
  }

  const handleToggleStatus = async (record: Guide) => {
    const newStatus = record.status === 1 ? 0 : 1
    await setGuideStatus(record.id, newStatus)
    message.success(newStatus === 1 ? '已启用' : '已禁用')
    loadGuides()
  }

  const handleDeleteGuide = async (id: number) => {
    await deleteGuide(id)
    message.success('删除成功')
    loadGuides()
  }

  const guideColumns: ColumnsType<Guide> = [
    { title: '姓名', dataIndex: 'name', key: 'name' },
    { title: '手机号', dataIndex: 'phone', key: 'phone' },
    { title: '语言', dataIndex: 'languages', key: 'languages', render: (v: string) => v || '-' },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (s: number) => <Tag color={statusMap[s]?.color}>{statusMap[s]?.text}</Tag>,
    },
    {
      title: '评分',
      dataIndex: 'rating',
      key: 'rating',
      render: (r: number) => <Rate disabled value={r} allowHalf />,
    },
    { title: '评价数', dataIndex: 'review_count', key: 'review_count' },
    { title: '创建时间', dataIndex: 'create_time', key: 'create_time' },
    {
      title: '操作',
      key: 'actions',
      render: (_, record) => (
        <Space>
          <Button type="link" size="small" icon={<EditOutlined />} onClick={() => handleEditGuide(record)}>
            编辑
          </Button>
          <Button
            type="link"
            size="small"
            icon={record.status === 1 ? <StopOutlined /> : <CheckCircleOutlined />}
            onClick={() => handleToggleStatus(record)}
          >
            {record.status === 1 ? '禁用' : '启用'}
          </Button>
          <Popconfirm title="确定删除该讲解员？" onConfirm={() => handleDeleteGuide(record.id)}>
            <Button type="link" size="small" danger icon={<DeleteOutlined />}>
              删除
            </Button>
          </Popconfirm>
        </Space>
      ),
    },
  ]

  // ==================== Tab 2: Schedules ====================

  const loadSchedules = useCallback(async () => {
    if (!selectedGuideId) {
      setSchedules([])
      return
    }
    setSchedulesLoading(true)
    try {
      const res = await getGuideSchedules(selectedGuideId)
      if (res.code === 200) {
        setSchedules(res.data)
      }
    } finally {
      setSchedulesLoading(false)
    }
  }, [selectedGuideId])

  useEffect(() => {
    loadSchedules()
  }, [loadSchedules])

  const handleCreateSchedule = () => {
    scheduleForm.resetFields()
    scheduleForm.setFieldsValue({ guide_id: selectedGuideId })
    setScheduleModalOpen(true)
  }

  const handleScheduleFormSubmit = async () => {
    const values = await scheduleForm.validateFields()
    const payload: CreateScheduleRequest = {
      guide_id: selectedGuideId!,
      schedule_date: values.schedule_date.format('YYYY-MM-DD'),
      start_time: values.start_time.format('HH:mm:ss'),
      end_time: values.end_time.format('HH:mm:ss'),
      max_appointments: values.max_appointments,
    }
    await createSchedule(payload)
    message.success('排班创建成功')
    setScheduleModalOpen(false)
    loadSchedules()
  }

  const handleDeleteSchedule = async (id: number) => {
    await deleteSchedule(id)
    message.success('排班已删除')
    loadSchedules()
  }

  const scheduleColumns: ColumnsType<GuideSchedule> = [
    { title: '日期', dataIndex: 'schedule_date', key: 'schedule_date' },
    { title: '开始时间', dataIndex: 'start_time', key: 'start_time' },
    { title: '结束时间', dataIndex: 'end_time', key: 'end_time' },
    { title: '最大预约数', dataIndex: 'max_appointments', key: 'max_appointments' },
    { title: '已预约数', dataIndex: 'booked_count', key: 'booked_count' },
    {
      title: '操作',
      key: 'actions',
      render: (_, record) => (
        <Popconfirm title="确定删除该排班？" onConfirm={() => handleDeleteSchedule(record.id)}>
          <Button type="link" size="small" danger icon={<DeleteOutlined />}>
            删除
          </Button>
        </Popconfirm>
      ),
    },
  ]

  // ==================== Tab 3: Appointments ====================

  const loadAppointments = useCallback(async () => {
    setAppointmentsLoading(true)
    try {
      const res = await getMyAppointments()
      if (res.code === 200) {
        setAppointments(res.data)
      }
    } finally {
      setAppointmentsLoading(false)
    }
  }, [])

  useEffect(() => {
    loadAppointments()
  }, [loadAppointments])

  const handleCancelAppointment = async (id: number) => {
    await cancelAppointment(id)
    message.success('预约已取消')
    loadAppointments()
  }

  const handleCompleteAppointment = async (id: number) => {
    await completeAppointment(id)
    message.success('预约已完成')
    loadAppointments()
  }

  const appointmentColumns: ColumnsType<GuideAppointment> = [
    {
      title: '讲解员',
      dataIndex: 'guide_id',
      key: 'guide_id',
      render: (gid: number) => guideMap.get(gid)?.name ?? `ID: ${gid}`,
    },
    { title: '用户ID', dataIndex: 'user_id', key: 'user_id' },
    { title: '展览ID', dataIndex: 'exhibition_id', key: 'exhibition_id' },
    { title: '人数', dataIndex: 'visitor_count', key: 'visitor_count' },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (s: string) => {
        const colorMap: Record<string, string> = { pending: 'orange', confirmed: 'blue', cancelled: 'red', completed: 'green' }
        return <Tag color={colorMap[s] || 'default'}>{s}</Tag>
      },
    },
    { title: '创建时间', dataIndex: 'create_time', key: 'create_time' },
    {
      title: '操作',
      key: 'actions',
      render: (_, record) => {
        const canCancel = record.status !== 'cancelled' && record.status !== 'completed'
        const canComplete = record.status === 'confirmed' || record.status === 'pending'
        return (
          <Space>
            {canComplete && (
              <Button type="link" size="small" onClick={() => handleCompleteAppointment(record.id)}>
                完成
              </Button>
            )}
            {canCancel && (
              <Popconfirm title="确定取消该预约？" onConfirm={() => handleCancelAppointment(record.id)}>
                <Button type="link" size="small" danger>
                  取消
                </Button>
              </Popconfirm>
            )}
          </Space>
        )
      },
    },
  ]

  // ==================== Tab 4: Reviews ====================

  const loadReviews = useCallback(async () => {
    if (!reviewGuideId) {
      setReviews([])
      return
    }
    setReviewsLoading(true)
    try {
      const res = await getGuideReviews(reviewGuideId)
      if (res.code === 200) {
        setReviews(res.data)
      }
    } finally {
      setReviewsLoading(false)
    }
  }, [reviewGuideId])

  useEffect(() => {
    loadReviews()
  }, [loadReviews])

  const reviewColumns: ColumnsType<GuideReview> = [
    {
      title: '讲解员',
      dataIndex: 'guide_id',
      key: 'guide_id',
      render: (gid: number) => guideMap.get(gid)?.name ?? `ID: ${gid}`,
    },
    { title: '用户ID', dataIndex: 'user_id', key: 'user_id' },
    { title: '评价', dataIndex: 'rating', key: 'rating', render: (r: number) => <Rate disabled value={r} allowHalf /> },
    { title: '内容', dataIndex: 'content', key: 'content', render: (v: string) => v || '-' },
    { title: '创建时间', dataIndex: 'create_time', key: 'create_time' },
  ]

  // ==================== Render ====================

  const tabItems = [
    {
      key: 'guides',
      label: '讲解员',
      children: (
        <div>
          <Space style={{ marginBottom: 16 }}>
            <Input.Search
              placeholder="搜索姓名/手机号"
              allowClear
              onSearch={(v) => { setKeyword(v); setPageNum(1) }}
              style={{ width: 240 }}
            />
            <Button type="primary" icon={<PlusOutlined />} onClick={handleCreateGuide}>
              新增讲解员
            </Button>
          </Space>
          <Table
            rowKey="id"
            columns={guideColumns}
            dataSource={guides}
            loading={guidesLoading}
            pagination={{
              current: pageNum,
              pageSize,
              total: guidesTotal,
              onChange: (p) => setPageNum(p),
              showTotal: (t) => `共 ${t} 条`,
            }}
          />
          <Modal
            title={editingGuide ? '编辑讲解员' : '新增讲解员'}
            open={guideModalOpen}
            onOk={handleGuideFormSubmit}
            onCancel={() => setGuideModalOpen(false)}
            destroyOnClose
          >
            <Form form={guideForm} layout="vertical" preserve={false}>
              <Form.Item name="name" label="姓名" rules={[{ required: true, message: '请输入姓名' }]}>
                <Input />
              </Form.Item>
              <Form.Item name="phone" label="手机号" rules={[{ required: true, message: '请输入手机号' }]}>
                <Input />
              </Form.Item>
              <Form.Item name="languages" label="语言">
                <Input placeholder="例：中文, English" />
              </Form.Item>
              <Form.Item name="bio" label="简介">
                <Input.TextArea rows={3} />
              </Form.Item>
              <Form.Item name="avatar_url" label="头像URL">
                <Input placeholder="https://..." />
              </Form.Item>
            </Form>
          </Modal>
        </div>
      ),
    },
    {
      key: 'schedules',
      label: '排班',
      children: (
        <div>
          <Space style={{ marginBottom: 16 }}>
            <Select
              placeholder="请选择讲解员"
              style={{ width: 240 }}
              value={selectedGuideId}
              onChange={(id) => setSelectedGuideId(id)}
              allowClear
              options={guides.map((g) => ({ label: g.name, value: g.id }))}
            />
            <Button type="primary" icon={<PlusOutlined />} disabled={!selectedGuideId} onClick={handleCreateSchedule}>
              新增排班
            </Button>
          </Space>
          <Table
            rowKey="id"
            columns={scheduleColumns}
            dataSource={schedules}
            loading={schedulesLoading}
            pagination={false}
          />
          <Modal
            title="新增排班"
            open={scheduleModalOpen}
            onOk={handleScheduleFormSubmit}
            onCancel={() => setScheduleModalOpen(false)}
            destroyOnClose
          >
            <Form form={scheduleForm} layout="vertical" preserve={false}>
              <Form.Item name="schedule_date" label="日期" rules={[{ required: true, message: '请选择日期' }]}>
                <DatePicker style={{ width: '100%' }} />
              </Form.Item>
              <Form.Item name="start_time" label="开始时间" rules={[{ required: true, message: '请选择开始时间' }]}>
                <TimePicker style={{ width: '100%' }} format="HH:mm:ss" />
              </Form.Item>
              <Form.Item name="end_time" label="结束时间" rules={[{ required: true, message: '请选择结束时间' }]}>
                <TimePicker style={{ width: '100%' }} format="HH:mm:ss" />
              </Form.Item>
              <Form.Item name="max_appointments" label="最大预约数" rules={[{ required: true, message: '请输入最大预约数' }]}>
                <InputNumber min={1} style={{ width: '100%' }} />
              </Form.Item>
            </Form>
          </Modal>
        </div>
      ),
    },
    {
      key: 'appointments',
      label: '预约',
      children: (
        <Table
          rowKey="id"
          columns={appointmentColumns}
          dataSource={appointments}
          loading={appointmentsLoading}
          pagination={false}
        />
      ),
    },
    {
      key: 'reviews',
      label: '评价',
      children: (
        <div>
          <Space style={{ marginBottom: 16 }}>
            <Select
              placeholder="请选择讲解员（筛选评价）"
              style={{ width: 240 }}
              value={reviewGuideId}
              onChange={(id) => setReviewGuideId(id)}
              allowClear
              options={guides.map((g) => ({ label: g.name, value: g.id }))}
            />
          </Space>
          <Table
            rowKey="id"
            columns={reviewColumns}
            dataSource={reviews}
            loading={reviewsLoading}
            pagination={false}
          />
        </div>
      ),
    },
  ]

  return (
    <div>
      <Tabs items={tabItems} />
    </div>
  )
}
