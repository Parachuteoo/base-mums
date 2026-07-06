import { useState, useEffect, useCallback } from 'react'
import { Table, Button, Space, Tag, Modal, Form, Input, InputNumber, Select, message } from 'antd'
import { PlusOutlined } from '@ant-design/icons'
import type { ColumnsType } from 'antd/es/table'
import type { CouponTemplate } from '@/types/coupon'
import { getCouponTemplates, createCouponTemplate } from '@/api/coupons'

const typeColorMap: Record<string, string> = {
  DISCOUNT: 'blue',
  FULL_REDUCTION: 'green',
}

export default function CouponPage() {
  const [templates, setTemplates] = useState<CouponTemplate[]>([])
  const [loading, setLoading] = useState(false)
  const [modalOpen, setModalOpen] = useState(false)
  const [form] = Form.useForm()

  const loadTemplates = useCallback(async () => {
    setLoading(true)
    try {
      const res = await getCouponTemplates()
      if (res.code === 200) {
        setTemplates(res.data)
      }
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    loadTemplates()
  }, [loadTemplates])

  const handleCreate = () => {
    form.resetFields()
    setModalOpen(true)
  }

  const handleSubmit = async () => {
    const values = await form.validateFields()
    await createCouponTemplate(values)
    message.success('优惠券模板创建成功')
    setModalOpen(false)
    loadTemplates()
  }

  const columns: ColumnsType<CouponTemplate> = [
    { title: '名称', dataIndex: 'name', key: 'name' },
    {
      title: '类型',
      dataIndex: 'type',
      key: 'type',
      render: (t: string) => <Tag color={typeColorMap[t] || 'default'}>{t}</Tag>,
    },
    {
      title: '折扣值',
      dataIndex: 'discount_value',
      key: 'discount_value',
      render: (v: number) => v.toFixed(2),
    },
    {
      title: '最低金额',
      dataIndex: 'min_amount',
      key: 'min_amount',
      render: (v: number) => `¥${v.toFixed(2)}`,
    },
    { title: '总库存', dataIndex: 'total_quantity', key: 'total_quantity' },
    { title: '所需积分', dataIndex: 'points_required', key: 'points_required' },
    {
      title: '描述',
      dataIndex: 'description',
      key: 'description',
      render: (v: string | null) => v || '-',
    },
  ]

  return (
    <div>
      <Space style={{ marginBottom: 16 }}>
        <Button type="primary" icon={<PlusOutlined />} onClick={handleCreate}>
          创建模板
        </Button>
      </Space>

      <Table
        rowKey="id"
        columns={columns}
        dataSource={templates}
        loading={loading}
        pagination={false}
      />

      <Modal
        title="创建优惠券模板"
        open={modalOpen}
        onOk={handleSubmit}
        onCancel={() => setModalOpen(false)}
        destroyOnClose
      >
        <Form form={form} layout="vertical" preserve={false}>
          <Form.Item name="name" label="名称" rules={[{ required: true, message: '请输入名称' }]}>
            <Input />
          </Form.Item>
          <Form.Item name="type" label="类型" rules={[{ required: true, message: '请选择类型' }]}>
            <Select
              options={[
                { value: 'DISCOUNT', label: 'DISCOUNT' },
                { value: 'FULL_REDUCTION', label: 'FULL_REDUCTION' },
              ]}
            />
          </Form.Item>
          <Form.Item name="discount_value" label="折扣值" rules={[{ required: true, message: '请输入折扣值' }]}>
            <InputNumber min={0} step={0.01} style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="min_amount" label="最低金额" rules={[{ required: true, message: '请输入最低金额' }]}>
            <InputNumber min={0} step={0.01} style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="total_quantity" label="总库存" rules={[{ required: true, message: '请输入总库存' }]}>
            <InputNumber min={0} style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="points_required" label="所需积分" rules={[{ required: true, message: '请输入所需积分' }]}>
            <InputNumber min={0} style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="description" label="描述">
            <Input.TextArea rows={3} />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}
