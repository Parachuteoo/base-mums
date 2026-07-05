import { useEffect } from 'react'
import { Modal, Form, Select, InputNumber, Input, message } from 'antd'
import type { CreateTicketPriceRequest, TicketType } from '@/types/ticketPrice'
import { createTicketPrice } from '@/api/ticketPrices'

const ticketTypes: { value: TicketType; label: string }[] = [
  { value: 'FREE', label: '免费' },
  { value: 'ADULT', label: '成人票' },
  { value: 'CHILD', label: '儿童票' },
  { value: 'STUDENT', label: '学生票' },
  { value: 'SENIOR', label: '老年票' },
]

interface Props {
  open: boolean
  exhibitionId: number
  onClose: () => void
  onSuccess: () => void
}

export default function TicketPriceFormModal({ open, exhibitionId, onClose, onSuccess }: Props) {
  const [form] = Form.useForm()

  useEffect(() => {
    if (open) form.resetFields()
  }, [open, form])

  const handleOk = async () => {
    const values = await form.validateFields()
    const data: CreateTicketPriceRequest = {
      exhibition_id: exhibitionId,
      ticket_type: values.ticket_type,
      price: values.price,
      description: values.description,
    }
    await createTicketPrice(data)
    message.success('创建成功')
    onSuccess()
    onClose()
  }

  return (
    <Modal title="新增票价" open={open} onOk={handleOk} onCancel={onClose} destroyOnClose>
      <Form form={form} layout="vertical">
        <Form.Item name="ticket_type" label="票种" rules={[{ required: true, message: '请选择票种' }]}>
          <Select options={ticketTypes} />
        </Form.Item>
        <Form.Item name="price" label="价格（元）" rules={[{ required: true, message: '请输入价格' }]}>
          <InputNumber min={0} precision={2} style={{ width: '100%' }} prefix="¥" />
        </Form.Item>
        <Form.Item name="description" label="说明">
          <Input />
        </Form.Item>
      </Form>
    </Modal>
  )
}
