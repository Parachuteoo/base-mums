import { useEffect } from 'react'
import { Modal, Form, InputNumber, DatePicker, TimePicker, message } from 'antd'
import dayjs from 'dayjs'
import type { CreateTimeslotRequest } from '@/types/timeslot'
import { createTimeslot } from '@/api/timeslots'

interface Props {
  open: boolean
  exhibitionId: number
  onClose: () => void
  onSuccess: () => void
}

export default function TimeslotFormModal({ open, exhibitionId, onClose, onSuccess }: Props) {
  const [form] = Form.useForm()

  useEffect(() => {
    if (open) form.resetFields()
  }, [open, form])

  const handleOk = async () => {
    const values = await form.validateFields()
    const data: CreateTimeslotRequest = {
      exhibition_id: exhibitionId,
      slot_date: values.slot_date.format('YYYY-MM-DD'),
      start_time: values.start_time.format('HH:mm:ss'),
      end_time: values.end_time.format('HH:mm:ss'),
      max_capacity: values.max_capacity,
    }
    await createTimeslot(data)
    message.success('创建成功')
    onSuccess()
    onClose()
  }

  return (
    <Modal title="新增时段" open={open} onOk={handleOk} onCancel={onClose} destroyOnClose>
      <Form form={form} layout="vertical">
        <Form.Item name="slot_date" label="日期" rules={[{ required: true, message: '请选择日期' }]}>
          <DatePicker style={{ width: '100%' }} />
        </Form.Item>
        <Form.Item name="start_time" label="开始时间" rules={[{ required: true, message: '请选择开始时间' }]}>
          <TimePicker format="HH:mm:ss" style={{ width: '100%' }} />
        </Form.Item>
        <Form.Item name="end_time" label="结束时间" rules={[{ required: true, message: '请选择结束时间' }]}>
          <TimePicker format="HH:mm:ss" style={{ width: '100%' }} />
        </Form.Item>
        <Form.Item name="max_capacity" label="最大容量" rules={[{ required: true, message: '请输入最大容量' }]}>
          <InputNumber min={1} style={{ width: '100%' }} />
        </Form.Item>
      </Form>
    </Modal>
  )
}
