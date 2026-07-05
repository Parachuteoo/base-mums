import { useEffect } from 'react'
import { Modal, Form, Input, InputNumber, Select, message } from 'antd'
import type { CreatePermissionRequest, UpdatePermissionRequest, Permission } from '@/types/permission'
import { createPermission, updatePermission } from '@/api/permissions'

interface Props {
  open: boolean
  parentId: number
  editingPermission: Permission | null
  onClose: () => void
  onSuccess: () => void
}

export default function PermissionFormModal({ open, parentId, editingPermission, onClose, onSuccess }: Props) {
  const [form] = Form.useForm()
  const isEdit = !!editingPermission

  useEffect(() => {
    if (open && editingPermission) {
      form.setFieldsValue({
        permission_name: editingPermission.permission_name,
        permission_type: editingPermission.permission_type,
        sort_order: editingPermission.sort_order,
      })
    } else if (open) {
      form.resetFields()
    }
  }, [open, editingPermission, form])

  const handleOk = async () => {
    const values = await form.validateFields()
    if (isEdit && editingPermission) {
      const data: UpdatePermissionRequest = {
        permission_name: values.permission_name,
        permission_type: values.permission_type,
        sort_order: values.sort_order,
      }
      await updatePermission(editingPermission.id, data)
      message.success('更新成功')
    } else {
      const data: CreatePermissionRequest = {
        parent_id: parentId,
        permission_code: values.permission_code,
        permission_name: values.permission_name,
        permission_type: values.permission_type,
        sort_order: values.sort_order || 0,
      }
      await createPermission(data)
      message.success('创建成功')
    }
    onSuccess()
    onClose()
  }

  return (
    <Modal
      title={isEdit ? '编辑权限' : '新增权限'}
      open={open}
      onOk={handleOk}
      onCancel={onClose}
      destroyOnClose
    >
      <Form form={form} layout="vertical" initialValues={{ permission_type: 1, sort_order: 0 }}>
        {!isEdit && (
          <Form.Item name="permission_code" label="权限编码" rules={[{ required: true, message: '请输入权限编码' }]}>
            <Input />
          </Form.Item>
        )}
        <Form.Item name="permission_name" label="权限名称" rules={[{ required: true, message: '请输入权限名称' }]}>
          <Input />
        </Form.Item>
        <Form.Item name="permission_type" label="权限类型" rules={[{ required: true }]}>
          <Select
            options={[
              { value: 1, label: '菜单' },
              { value: 2, label: '按钮' },
              { value: 3, label: 'API' },
            ]}
          />
        </Form.Item>
        <Form.Item name="sort_order" label="排序">
          <InputNumber min={0} style={{ width: '100%' }} />
        </Form.Item>
      </Form>
    </Modal>
  )
}
