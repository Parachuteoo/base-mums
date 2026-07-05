import { useState, useEffect, useCallback } from 'react'
import { Tree, Button, Space, Popconfirm, Tag, message } from 'antd'
import { PlusOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons'
import type { Permission } from '@/types/permission'
import { getPermissionTree, deletePermission } from '@/api/permissions'
import PermissionFormModal from './PermissionFormModal'

const typeMap: Record<number, { color: string; text: string }> = {
  1: { color: 'blue', text: '菜单' },
  2: { color: 'orange', text: '按钮' },
  3: { color: 'purple', text: 'API' },
}

function renderTitle(node: Permission, onEdit: (n: Permission) => void, onDelete: (id: number) => void) {
  return (
    <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', width: 400 }}>
      <Space>
        <span>{node.permission_name}</span>
        <Tag color={typeMap[node.permission_type]?.color}>{typeMap[node.permission_type]?.text}</Tag>
        <span style={{ color: '#999', fontSize: 12 }}>{node.permission_code}</span>
      </Space>
      <Space size="small">
        <Button type="link" size="small" icon={<EditOutlined />} onClick={(e) => { e.stopPropagation(); onEdit(node) }} />
        {(!node.children || node.children.length === 0) && (
          <Popconfirm title="确定删除？" onConfirm={(e) => { e?.stopPropagation(); onDelete(node.id) }}>
            <Button type="link" size="small" danger icon={<DeleteOutlined />} onClick={(e) => e.stopPropagation()} />
          </Popconfirm>
        )}
      </Space>
    </div>
  )
}

function toTreeNode(node: Permission, onEdit: (n: Permission) => void, onDelete: (id: number) => void): any {
  return {
    key: node.id,
    title: renderTitle(node, onEdit, onDelete),
    children: node.children?.map((c) => toTreeNode(c, onEdit, onDelete)),
  }
}

export default function PermissionPage() {
  const [tree, setTree] = useState<Permission[]>([])
  const [modalOpen, setModalOpen] = useState(false)
  const [parentId, setParentId] = useState(0)
  const [editingPermission, setEditingPermission] = useState<Permission | null>(null)

  const loadTree = useCallback(async () => {
    const res = await getPermissionTree()
    if (res.code === 200) {
      setTree(res.data)
    }
  }, [])

  useEffect(() => {
    loadTree()
  }, [loadTree])

  const handleAddRoot = () => {
    setParentId(0)
    setEditingPermission(null)
    setModalOpen(true)
  }

  const handleAddChild = (parentId: number) => {
    setParentId(parentId)
    setEditingPermission(null)
    setModalOpen(true)
  }

  const handleEdit = (node: Permission) => {
    setEditingPermission(node)
    setParentId(node.parent_id)
    setModalOpen(true)
  }

  const handleDelete = async (id: number) => {
    await deletePermission(id)
    message.success('删除成功')
    loadTree()
  }

  const treeData = tree.map((node) => toTreeNode(node, handleEdit, handleDelete))

  return (
    <div>
      <Space direction="vertical" size="middle" style={{ width: '100%' }}>
        <Button type="primary" icon={<PlusOutlined />} onClick={handleAddRoot}>
          新增根权限
        </Button>
        <div style={{ background: '#fafafa', padding: 16, borderRadius: 8 }}>
          {treeData.length > 0 ? (
            <Tree
              showLine
              defaultExpandAll
              treeData={treeData}
              titleRender={(nodeData: any) => {
                // Find the original node
                const findNode = (nodes: Permission[], key: number): Permission | null => {
                  for (const n of nodes) {
                    if (n.id === key) return n
                    if (n.children) {
                      const found = findNode(n.children, key)
                      if (found) return found
                    }
                  }
                  return null
                }
                const original = findNode(tree, nodeData.key as number)
                if (!original) return nodeData.title

                return (
                  <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', width: 420 }}>
                    <Space>
                      <span>{original.permission_name}</span>
                      <Tag color={typeMap[original.permission_type]?.color}>{typeMap[original.permission_type]?.text}</Tag>
                      <span style={{ color: '#999', fontSize: 12 }}>{original.permission_code}</span>
                    </Space>
                    <Space size="small">
                      <Button type="link" size="small" icon={<PlusOutlined />} onClick={() => handleAddChild(original.id)}>
                        添加子项
                      </Button>
                      <Button type="link" size="small" icon={<EditOutlined />} onClick={() => handleEdit(original)} />
                      {(!original.children || original.children.length === 0) && (
                        <Popconfirm title="确定删除？" onConfirm={() => handleDelete(original.id)}>
                          <Button type="link" size="small" danger icon={<DeleteOutlined />} />
                        </Popconfirm>
                      )}
                    </Space>
                  </div>
                )
              }}
            />
          ) : (
            <div style={{ textAlign: 'center', padding: 24, color: '#999' }}>暂无权限数据</div>
          )}
        </div>
      </Space>

      <PermissionFormModal
        open={modalOpen}
        parentId={parentId}
        editingPermission={editingPermission}
        onClose={() => setModalOpen(false)}
        onSuccess={loadTree}
      />
    </div>
  )
}
