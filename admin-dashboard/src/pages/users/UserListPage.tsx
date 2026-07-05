import { useState, useEffect, useCallback } from 'react'
import { Table, Button, Space, Input, Tag, Modal, Popconfirm, message } from 'antd'
import { PlusOutlined, SearchOutlined, EditOutlined, DeleteOutlined, KeyOutlined, TeamOutlined } from '@ant-design/icons'
import type { ColumnsType } from 'antd/es/table'
import type { User } from '@/types/user'
import { getUsers, deleteUser, assignUserRoles, resetUserPassword } from '@/api/users'
import { getAllRoles } from '@/api/roles'
import type { Role } from '@/types/role'
import UserFormModal from './UserFormModal'

const statusMap: Record<number, { color: string; text: string }> = {
  0: { color: 'red', text: '禁用' },
  1: { color: 'green', text: '正常' },
}

export default function UserListPage() {
  const [users, setUsers] = useState<User[]>([])
  const [total, setTotal] = useState(0)
  const [pageNum, setPageNum] = useState(1)
  const [pageSize] = useState(10)
  const [keyword, setKeyword] = useState('')
  const [loading, setLoading] = useState(false)

  // Modal state
  const [modalOpen, setModalOpen] = useState(false)
  const [editingUser, setEditingUser] = useState<User | null>(null)

  // Role drawer state
  const [roleDrawerOpen, setRoleDrawerOpen] = useState(false)
  const [selectedUser, setSelectedUser] = useState<User | null>(null)
  const [allRoles, setAllRoles] = useState<Role[]>([])
  const [userRoleIds, setUserRoleIds] = useState<number[]>([])

  // Password modal state
  const [passwordModalOpen, setPasswordModalOpen] = useState(false)
  const [passwordTarget, setPasswordTarget] = useState<User | null>(null)
  const [newPassword, setNewPassword] = useState('')

  const loadUsers = useCallback(async () => {
    setLoading(true)
    try {
      const res = await getUsers({ pageNum, pageSize, keyword: keyword || undefined })
      if (res.code === 200) {
        setUsers(res.data.records)
        setTotal(res.data.total)
      }
    } finally {
      setLoading(false)
    }
  }, [pageNum, pageSize, keyword])

  useEffect(() => {
    loadUsers()
  }, [loadUsers])

  const handleDelete = async (id: number) => {
    await deleteUser(id)
    message.success('删除成功')
    loadUsers()
  }

  const handleEdit = (record: User) => {
    setEditingUser(record)
    setModalOpen(true)
  }

  const handleAdd = () => {
    setEditingUser(null)
    setModalOpen(true)
  }

  const handleAssignRoles = async (record: User) => {
    setSelectedUser(record)
    // Load all roles and user's current roles
    const [rolesRes] = await Promise.all([getAllRoles()])
    if (rolesRes.code === 200) {
      setAllRoles(rolesRes.data)
      // Extract role IDs from role_codes (approximate — we match by code)
      const roleIds = rolesRes.data
        .filter((r) => record.role_codes?.includes(r.role_code))
        .map((r) => r.id)
      setUserRoleIds(roleIds)
    }
    setRoleDrawerOpen(true)
  }

  const handleRoleAssignSubmit = async () => {
    if (!selectedUser) return
    await assignUserRoles(selectedUser.id, { role_ids: userRoleIds })
    message.success('角色分配成功')
    setRoleDrawerOpen(false)
    loadUsers()
  }

  const handleResetPassword = (record: User) => {
    setPasswordTarget(record)
    setNewPassword('')
    setPasswordModalOpen(true)
  }

  const handlePasswordResetSubmit = async () => {
    if (!passwordTarget) return
    await resetUserPassword(passwordTarget.id, { new_password: newPassword })
    message.success('密码重置成功')
    setPasswordModalOpen(false)
  }

  const columns: ColumnsType<User> = [
    { title: '用户名', dataIndex: 'username', key: 'username' },
    { title: '昵称', dataIndex: 'nickname', key: 'nickname' },
    { title: '邮箱', dataIndex: 'email', key: 'email', render: (v) => v || '-' },
    { title: '手机号', dataIndex: 'phone', key: 'phone', render: (v) => v || '-' },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (s: number) => <Tag color={statusMap[s]?.color}>{statusMap[s]?.text}</Tag>,
    },
    {
      title: '角色',
      dataIndex: 'role_codes',
      key: 'role_codes',
      render: (codes: string[]) => codes?.map((c) => <Tag key={c}>{c}</Tag>),
    },
    { title: '创建时间', dataIndex: 'create_time', key: 'create_time' },
    {
      title: '操作',
      key: 'actions',
      render: (_, record) => (
        <Space>
          <Button type="link" size="small" icon={<EditOutlined />} onClick={() => handleEdit(record)}>
            编辑
          </Button>
          <Button type="link" size="small" icon={<TeamOutlined />} onClick={() => handleAssignRoles(record)}>
            角色
          </Button>
          <Button type="link" size="small" icon={<KeyOutlined />} onClick={() => handleResetPassword(record)}>
            密码
          </Button>
          <Popconfirm title="确定删除该用户？" onConfirm={() => handleDelete(record.id)}>
            <Button type="link" size="small" danger icon={<DeleteOutlined />}>
              删除
            </Button>
          </Popconfirm>
        </Space>
      ),
    },
  ]

  return (
    <div>
      <Space style={{ marginBottom: 16 }}>
        <Input.Search
          placeholder="搜索用户名/昵称"
          allowClear
          onSearch={(v) => { setKeyword(v); setPageNum(1) }}
          style={{ width: 240 }}
          prefix={<SearchOutlined />}
        />
        <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>
          新增用户
        </Button>
      </Space>

      <Table
        rowKey="id"
        columns={columns}
        dataSource={users}
        loading={loading}
        pagination={{
          current: pageNum,
          pageSize,
          total,
          onChange: (p) => setPageNum(p),
          showTotal: (t) => `共 ${t} 条`,
        }}
      />

      <UserFormModal
        open={modalOpen}
        editingUser={editingUser}
        onClose={() => setModalOpen(false)}
        onSuccess={loadUsers}
      />

      <Modal
        title={`分配角色 — ${selectedUser?.username}`}
        open={roleDrawerOpen}
        onOk={handleRoleAssignSubmit}
        onCancel={() => setRoleDrawerOpen(false)}
      >
        <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
          {allRoles.map((role) => (
            <label key={role.id}>
              <input
                type="checkbox"
                checked={userRoleIds.includes(role.id)}
                onChange={(e) => {
                  if (e.target.checked) {
                    setUserRoleIds([...userRoleIds, role.id])
                  } else {
                    setUserRoleIds(userRoleIds.filter((id) => id !== role.id))
                  }
                }}
              />{' '}
              {role.role_name} ({role.role_code})
            </label>
          ))}
        </div>
      </Modal>

      <Modal
        title={`重置密码 — ${passwordTarget?.username}`}
        open={passwordModalOpen}
        onOk={handlePasswordResetSubmit}
        onCancel={() => setPasswordModalOpen(false)}
      >
        <Input.Password
          placeholder="请输入新密码"
          value={newPassword}
          onChange={(e) => setNewPassword(e.target.value)}
        />
      </Modal>
    </div>
  )
}
