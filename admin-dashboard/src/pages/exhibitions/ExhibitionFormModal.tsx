import { useEffect } from 'react'
import { Modal, Form, Input, DatePicker, message } from 'antd'
import dayjs from 'dayjs'
import type { CreateExhibitionRequest, UpdateExhibitionRequest, Exhibition } from '@/types/exhibition'
import { createExhibition, updateExhibition } from '@/api/exhibitions'

interface Props {
  open: boolean
  editingExhibition: Exhibition | null
  onClose: () => void
  onSuccess: () => void
}

export default function ExhibitionFormModal({ open, editingExhibition, onClose, onSuccess }: Props) {
  const [form] = Form.useForm()
  const isEdit = !!editingExhibition

  useEffect(() => {
    if (open && editingExhibition) {
      form.setFieldsValue({
        exhibition_name: editingExhibition.exhibition_name,
        description: editingExhibition.description,
        start_date: dayjs(editingExhibition.start_date),
        end_date: dayjs(editingExhibition.end_date),
        poster_url: editingExhibition.poster_url,
        organizer: editingExhibition.organizer,
        venue: editingExhibition.venue,
      })
    } else if (open) {
      form.resetFields()
    }
  }, [open, editingExhibition, form])

  const handleOk = async () => {
    const values = await form.validateFields()
    if (isEdit && editingExhibition) {
      const data: UpdateExhibitionRequest = {
        exhibition_name: values.exhibition_name,
        description: values.description,
        start_date: values.start_date.format('YYYY-MM-DD'),
        end_date: values.end_date.format('YYYY-MM-DD'),
        poster_url: values.poster_url,
        organizer: values.organizer,
        venue: values.venue,
      }
      await updateExhibition(editingExhibition.id, data)
      message.success('更新成功')
    } else {
      const data: CreateExhibitionRequest = {
        exhibition_code: values.exhibition_code,
        exhibition_name: values.exhibition_name,
        description: values.description,
        start_date: values.start_date.format('YYYY-MM-DD'),
        end_date: values.end_date.format('YYYY-MM-DD'),
        poster_url: values.poster_url,
        organizer: values.organizer,
        venue: values.venue,
      }
      await createExhibition(data)
      message.success('创建成功')
    }
    onSuccess()
    onClose()
  }

  return (
    <Modal
      title={isEdit ? '编辑展览' : '新增展览'}
      open={open}
      onOk={handleOk}
      onCancel={onClose}
      destroyOnClose
      width={640}
    >
      <Form form={form} layout="vertical">
        {!isEdit && (
          <Form.Item name="exhibition_code" label="展览编码" rules={[{ required: true, message: '请输入展览编码' }]}>
            <Input />
          </Form.Item>
        )}
        <Form.Item name="exhibition_name" label="展览名称" rules={[{ required: true, message: '请输入展览名称' }]}>
          <Input />
        </Form.Item>
        <Form.Item name="description" label="展览描述">
          <Input.TextArea rows={3} />
        </Form.Item>
        <Form.Item name="start_date" label="开始日期" rules={[{ required: true, message: '请选择开始日期' }]}>
          <DatePicker style={{ width: '100%' }} />
        </Form.Item>
        <Form.Item name="end_date" label="结束日期" rules={[{ required: true, message: '请选择结束日期' }]}>
          <DatePicker style={{ width: '100%' }} />
        </Form.Item>
        <Form.Item name="poster_url" label="海报 URL">
          <Input />
        </Form.Item>
        <Form.Item name="organizer" label="主办方">
          <Input />
        </Form.Item>
        <Form.Item name="venue" label="展厅">
          <Input />
        </Form.Item>
      </Form>
    </Modal>
  )
}
