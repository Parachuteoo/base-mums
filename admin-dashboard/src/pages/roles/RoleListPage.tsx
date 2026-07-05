import { useState, useEffect, useCallback } from 'react'
import { Table, Button, Space, Input, Tag, Modal, Popconfirm, Tree, message } from 'antd'
import { PlusOutlined, SearchOutlined, EditOutlined, DeleteOutlined, SafetyCertificateOutlined } from '@ant-design/icons'
import type { ColumnsType } from 'antd/es/table'
import type { Role } from '@/types/role'
import type { Permission } from '@/types/permission'
import { getRoles, deleteRole, getRolePermissions, assignRolePermissions } from '@/api/roles'
import { getPermissionTree } from '@/api/permissions'
import RoleFormModal from './RoleFormModal'

export default function RoleListPage() {
  const [roles, setRoles] = useState<Role[]>([])
  const [total, setTotal] = useState(0)
  const [pageNum, setPageNum] = useState(1)
  const [pageSize] = useState(10)
  const [keyword, setKeyword] = useState('')
  const [loading, setLoading] = useState(false)

  const [modalOpen, setModalOpen] = useState(false)
  const [editingRole, setEditingRole] = useState<Role | null>(null)

  // Permission tree state
  const [permModalOpen, setPermModalOpen] = useState(false)
  const [permTree, setPermTree] = useState<Permission[]>([])
  const [checkedKeys, setCheckedKeys] = useState<number[]>([])
  const [selectedRole, setSelectedRole] = useState<Role | null>(null)

  const loadRoles = useCallback(async () => {
    setLoading(true)
    try {
      const res = await getRoles({ pageNum, pageSize, keyword: keyword || undefined })
      if (res.code === 200) {
        setRoles(res.data.records)
        setTotal(res.data.total)
      }
    } finally {
      setLoading(false)
    }
  }, [pageNum, pageSize, keyword])

  useEffect(() => {
    loadRoles()
  }, [loadRoles])

  const handleDelete = async (id: number) => {
    await deleteRole(id)
    message.success('删除成功')
    loadRoles()
  }

  const handleEdit = (record: Role) => {
    setEditingRole(record)
    setModalOpen(true)
  }

  const handleAdd = () => {
    setEditingRole(null)
    setModalOpen(true)
  }

  const handleAssignPermissions = async (record: Role) => {
    setSelectedRole(record)
    const [treeRes, permsRes] = await Promise.all([
      getPermissionTree(),
      getRolePermissions(record.id),
    ])
    if (treeRes.code === 200) {
      setPermTree(treeRes.data)
    }
    if (permsRes.code === 200) {
      setCheckedKeys(permsRes.data.map((p) => p.id))
    }
    setPermModalOpen(true)
  }

  const handlePermSubmit = async () => {
    if (!selectedRole) return
    await assignRolePermissions(selectedRole.id, { permission_ids: checkedKeys })
    message.success('权限分配成功')
    setPermModalOpen(false)
  }

  const getAllKeys = (nodes: Permission[]): number[] => {
    let keys: number[] = []
    for (const node of nodes) {
      keys.push(node.id)
      if (node.children) {
        keys = keys.concat(getAllKeys(node.children))
      }
    }
    return keys
  }

  const columns: ColumnsType<Role> = [
    { title: '角色编码', dataIndex: 'role_code', key: 'role_code' },
    { title: '角色名称', dataIndex: 'role_name', key: 'role_name' },
    { title: '描述', dataIndex: 'description', key: 'description', render: (v) => v || '-' },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (s: number) => <Tag color={s === 1 ? 'green' : 'red'}>{s === 1 ? '正常' : '禁用'}</Tag>,
    },
    { title: '排序', dataIndex: 'sort_order', key: 'sort_order' },
    {
      title: '操作',
      key: 'actions',
      render: (_, record) => (
        <Space>
          <Button type="link" size="small" icon={<EditOutlined />} onClick={() => handleEdit(record)}>
            编辑
          </Button>
          <Button type="link" size="small" icon={<SafetyCertificateOutlined />} onClick={() => handleAssignPermissions(record)}>
            权限
          </Button>
          <Popconfirm title="确定删除该角色？" onConfirm={() => handleDelete(record.id)}>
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
          placeholder="搜索角色"
          allowClear
          onSearch={(v) => { setKeyword(v); setPageNum(1) }}
          style={{ width: 240 }}
          prefix={<SearchOutlined />}
        />
        <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>
          新增角色
        </Button>
      </Space>

      <Table
        rowKey="id"
        columns={columns}
        dataSource={roles}
        loading={loading}
        pagination={{
          current: pageNum,
          pageSize,
          total,
          onChange: (p) => setPageNum(p),
          showTotal: (t) => `共 ${t} 条`,
        }}
      />

      <RoleFormModal
        open={modalOpen}
        editingRole={editingRole}
        onClose={() => setModalOpen(false)}
        onSuccess={loadRoles}
      />

      <Modal
        title={`分配权限 — ${selectedRole?.role_name}`}
        open={permModalOpen}
        onOk={handlePermSubmit}
        onCancel={() => setPermModalOpen(false)}
        width={500}
      >
        <Tree
          checkable
          checkedKeys={checkedKeys}
          onCheck={(keys) => setCheckedKeys(keys as number[])}
          treeData={permTree.map((node) => ({
            key: node.id,
            title: `${node.permission_name} (${node.permission_code})`,
            children: node.children?.map((child) => ({
              key: child.id,
              title: `${child.permission_name} (${child.permission_code})`,
              children: child.children?.map((gc) => ({
                key: gc.id,
                title: `${gc.permission_name} (${gc.permission_code})`,
              })),
            })),
          }))}
        />
      </Modal>
    </div>
  )
}
