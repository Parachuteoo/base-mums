import { useState, useEffect, useCallback } from 'react'
import { Table, Button, Space, Select, Popconfirm, Modal, DatePicker, Form, InputNumber, TimePicker, message } from 'antd'
import { PlusOutlined, DeleteOutlined } from '@ant-design/icons'
import type { ColumnsType } from 'antd/es/table'
import type { TimeSlot, CreateTimeslotRequest } from '@/types/timeslot'
import type { Exhibition } from '@/types/exhibition'
import { getTimeslotsByExhibition, deleteTimeslot, batchCreateTimeslots } from '@/api/timeslots'
import { getExhibitions } from '@/api/exhibitions'
import TimeslotFormModal from './TimeslotFormModal'
import dayjs from 'dayjs'

export default function TimeslotPage() {
  const [exhibitionId, setExhibitionId] = useState<number | null>(null)
  const [exhibitions, setExhibitions] = useState<Exhibition[]>([])
  const [timeslots, setTimeslots] = useState<TimeSlot[]>([])
  const [loading, setLoading] = useState(false)
  const [modalOpen, setModalOpen] = useState(false)

  // Batch create
  const [batchModalOpen, setBatchModalOpen] = useState(false)
  const [batchForm] = Form.useForm()

  const loadExhibitions = useCallback(async () => {
    const res = await getExhibitions({ pageSize: 999 })
    if (res.code === 200) setExhibitions(res.data.records)
  }, [])

  useEffect(() => {
    loadExhibitions()
  }, [loadExhibitions])

  const loadTimeslots = useCallback(async () => {
    if (!exhibitionId) return
    setLoading(true)
    try {
      const res = await getTimeslotsByExhibition(exhibitionId)
      if (res.code === 200) setTimeslots(res.data)
    } finally {
      setLoading(false)
    }
  }, [exhibitionId])

  useEffect(() => {
    loadTimeslots()
  }, [loadTimeslots])

  const handleDelete = async (id: number) => {
    await deleteTimeslot(id)
    message.success('删除成功')
    loadTimeslots()
  }

  const handleBatchCreate = async () => {
    const values = await batchForm.validateFields()
    const startDate: dayjs.Dayjs = values.date_range[0]
    const endDate: dayjs.Dayjs = values.date_range[1]
    const startTime = values.start_time.format('HH:mm:ss')
    const endTime = values.end_time.format('HH:mm:ss')
    const maxCapacity = values.max_capacity

    const data: CreateTimeslotRequest[] = []
    const current = startDate.clone()
    while (current.isBefore(endDate) || current.isSame(endDate, 'day')) {
      data.push({
        exhibition_id: exhibitionId!,
        slot_date: current.format('YYYY-MM-DD'),
        start_time: startTime,
        end_time: endTime,
        max_capacity: maxCapacity,
      })
      current.add(1, 'day')
    }

    await batchCreateTimeslots(data)
    message.success(`成功创建 ${data.length} 个时段`)
    setBatchModalOpen(false)
    loadTimeslots()
  }

  const columns: ColumnsType<TimeSlot> = [
    { title: '日期', dataIndex: 'slot_date', key: 'slot_date', width: 120 },
    { title: '开始时间', dataIndex: 'start_time', key: 'start_time', width: 100 },
    { title: '结束时间', dataIndex: 'end_time', key: 'end_time', width: 100 },
    { title: '最大容量', dataIndex: 'max_capacity', key: 'max_capacity', width: 100 },
    { title: '已预约', dataIndex: 'reserved_count', key: 'reserved_count', width: 100 },
    {
      title: '操作',
      key: 'actions',
      render: (_, record) => (
        <Popconfirm title="确定删除此时段？" onConfirm={() => handleDelete(record.id)}>
          <Button type="link" size="small" danger icon={<DeleteOutlined />}>删除</Button>
        </Popconfirm>
      ),
    },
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
          新增时段
        </Button>
        <Button disabled={!exhibitionId} onClick={() => setBatchModalOpen(true)}>
          批量创建
        </Button>
      </Space>

      <Table
        rowKey="id"
        columns={columns}
        dataSource={timeslots}
        loading={loading}
        pagination={false}
      />

      <TimeslotFormModal
        open={modalOpen}
        exhibitionId={exhibitionId || 0}
        onClose={() => setModalOpen(false)}
        onSuccess={loadTimeslots}
      />

      <Modal
        title="批量创建时段"
        open={batchModalOpen}
        onOk={handleBatchCreate}
        onCancel={() => setBatchModalOpen(false)}
        destroyOnClose
      >
        <Form form={batchForm} layout="vertical">
          <Form.Item name="date_range" label="日期范围" rules={[{ required: true, message: '请选择日期范围' }]}>
            <DatePicker.RangePicker style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="start_time" label="开始时间" rules={[{ required: true }]}>
            <TimePicker format="HH:mm:ss" style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="end_time" label="结束时间" rules={[{ required: true }]}>
            <TimePicker format="HH:mm:ss" style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="max_capacity" label="最大容量" rules={[{ required: true }]}>
            <InputNumber min={1} style={{ width: '100%' }} />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}
