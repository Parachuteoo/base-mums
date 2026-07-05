import { useEffect } from 'react'
import { Modal, Form, Input, message } from 'antd'
import type { CreateUserRequest, UpdateUserRequest, User } from '@/types/user'
import { createUser, updateUser } from '@/api/users'

interface Props {
  open: boolean
  editingUser: User | null
  onClose: () => void
  onSuccess: () => void
}

export default function UserFormModal({ open, editingUser, onClose, onSuccess }: Props) {
  const [form] = Form.useForm()
  const isEdit = !!editingUser

  useEffect(() => {
    if (open && editingUser) {
      form.setFieldsValue({
        nickname: editingUser.nickname,
        email: editingUser.email,
        phone: editingUser.phone,
        status: editingUser.status,
      })
    } else if (open) {
      form.resetFields()
    }
  }, [open, editingUser, form])

  const handleOk = async () => {
    const values = await form.validateFields()
    try {
      if (isEdit && editingUser) {
        const data: UpdateUserRequest = {
          nickname: values.nickname,
          email: values.email,
          phone: values.phone,
          status: values.status,
        }
        await updateUser(editingUser.id, data)
        message.success('更新成功')
      } else {
        const data: CreateUserRequest = {
          username: values.username,
          password: values.password,
          nickname: values.nickname,
          email: values.email,
          phone: values.phone,
        }
        await createUser(data)
        message.success('创建成功')
      }
      onSuccess()
      onClose()
    } catch {
      // form validation error or API error already handled
    }
  }

  return (
    <Modal
      title={isEdit ? '编辑用户' : '新增用户'}
      open={open}
      onOk={handleOk}
      onCancel={onClose}
      destroyOnClose
    >
      <Form form={form} layout="vertical" initialValues={{ status: 1 }}>
        {!isEdit && (
          <>
            <Form.Item name="username" label="用户名" rules={[{ required: true, message: '请输入用户名' }]}>
              <Input />
            </Form.Item>
            <Form.Item name="password" label="密码" rules={[{ required: true, message: '请输入密码' }]}>
              <Input.Password />
            </Form.Item>
          </>
        )}
        <Form.Item name="nickname" label="昵称" rules={[{ required: true, message: '请输入昵称' }]}>
          <Input />
        </Form.Item>
        <Form.Item name="email" label="邮箱">
          <Input />
        </Form.Item>
        <Form.Item name="phone" label="手机号">
          <Input />
        </Form.Item>
      </Form>
    </Modal>
  )
}
