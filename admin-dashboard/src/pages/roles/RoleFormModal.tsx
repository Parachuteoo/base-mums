import { useEffect } from 'react'
import { Modal, Form, Input, InputNumber, message } from 'antd'
import type { CreateRoleRequest, UpdateRoleRequest, Role } from '@/types/role'
import { createRole, updateRole } from '@/api/roles'

interface Props {
  open: boolean
  editingRole: Role | null
  onClose: () => void
  onSuccess: () => void
}

export default function RoleFormModal({ open, editingRole, onClose, onSuccess }: Props) {
  const [form] = Form.useForm()
  const isEdit = !!editingRole

  useEffect(() => {
    if (open && editingRole) {
      form.setFieldsValue({
        role_name: editingRole.role_name,
        description: editingRole.description,
        sort_order: editingRole.sort_order,
      })
    } else if (open) {
      form.resetFields()
    }
  }, [open, editingRole, form])

  const handleOk = async () => {
    const values = await form.validateFields()
    if (isEdit && editingRole) {
      const data: UpdateRoleRequest = {
        role_name: values.role_name,
        description: values.description,
        sort_order: values.sort_order,
      }
      await updateRole(editingRole.id, data)
      message.success('更新成功')
    } else {
      const data: CreateRoleRequest = {
        role_code: values.role_code,
        role_name: values.role_name,
        description: values.description,
        sort_order: values.sort_order || 0,
      }
      await createRole(data)
      message.success('创建成功')
    }
    onSuccess()
    onClose()
  }

  return (
    <Modal
      title={isEdit ? '编辑角色' : '新增角色'}
      open={open}
      onOk={handleOk}
      onCancel={onClose}
      destroyOnClose
    >
      <Form form={form} layout="vertical" initialValues={{ sort_order: 0 }}>
        {!isEdit && (
          <Form.Item name="role_code" label="角色编码" rules={[{ required: true, message: '请输入角色编码' }]}>
            <Input />
          </Form.Item>
        )}
        <Form.Item name="role_name" label="角色名称" rules={[{ required: true, message: '请输入角色名称' }]}>
          <Input />
        </Form.Item>
        <Form.Item name="description" label="描述">
          <Input.TextArea rows={2} />
        </Form.Item>
        <Form.Item name="sort_order" label="排序">
          <InputNumber min={0} style={{ width: '100%' }} />
        </Form.Item>
      </Form>
    </Modal>
  )
}
