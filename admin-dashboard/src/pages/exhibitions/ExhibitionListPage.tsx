import { useState, useEffect, useCallback } from 'react'
import { Table, Button, Space, Input, Tag, Popconfirm, message } from 'antd'
import { PlusOutlined, SearchOutlined, EditOutlined, DeleteOutlined, SendOutlined, StopOutlined } from '@ant-design/icons'
import type { ColumnsType } from 'antd/es/table'
import type { Exhibition } from '@/types/exhibition'
import { getExhibitions, deleteExhibition, publishExhibition, closeExhibition } from '@/api/exhibitions'
import ExhibitionFormModal from './ExhibitionFormModal'

const statusMap: Record<number, { color: string; text: string }> = {
  0: { color: 'default', text: '草稿' },
  1: { color: 'green', text: '已发布' },
  2: { color: 'red', text: '已关闭' },
}

export default function ExhibitionListPage() {
  const [exhibitions, setExhibitions] = useState<Exhibition[]>([])
  const [total, setTotal] = useState(0)
  const [pageNum, setPageNum] = useState(1)
  const [pageSize] = useState(10)
  const [keyword, setKeyword] = useState('')
  const [status, setStatus] = useState<number | undefined>()
  const [loading, setLoading] = useState(false)

  const [modalOpen, setModalOpen] = useState(false)
  const [editingExhibition, setEditingExhibition] = useState<Exhibition | null>(null)

  const loadExhibitions = useCallback(async () => {
    setLoading(true)
    try {
      const res = await getExhibitions({ pageNum, pageSize, keyword: keyword || undefined, status })
      if (res.code === 200) {
        setExhibitions(res.data.records)
        setTotal(res.data.total)
      }
    } finally {
      setLoading(false)
    }
  }, [pageNum, pageSize, keyword, status])

  useEffect(() => {
    loadExhibitions()
  }, [loadExhibitions])

  const handleDelete = async (id: number) => {
    await deleteExhibition(id)
    message.success('删除成功')
    loadExhibitions()
  }

  const handlePublish = async (id: number) => {
    const res = await publishExhibition(id)
    if (res.code === 200) {
      message.success('发布成功')
      loadExhibitions()
    }
  }

  const handleClose = async (id: number) => {
    const res = await closeExhibition(id)
    if (res.code === 200) {
      message.success('已关闭')
      loadExhibitions()
    }
  }

  const handleEdit = (record: Exhibition) => {
    if (record.status === 2) {
      message.warning('已关闭的展览不可编辑')
      return
    }
    setEditingExhibition(record)
    setModalOpen(true)
  }

  const handleAdd = () => {
    setEditingExhibition(null)
    setModalOpen(true)
  }

  const columns: ColumnsType<Exhibition> = [
    { title: '编码', dataIndex: 'exhibition_code', key: 'exhibition_code', width: 120 },
    { title: '展览名称', dataIndex: 'exhibition_name', key: 'exhibition_name' },
    { title: '开始日期', dataIndex: 'start_date', key: 'start_date', width: 110 },
    { title: '结束日期', dataIndex: 'end_date', key: 'end_date', width: 110 },
    { title: '展厅', dataIndex: 'venue', key: 'venue', render: (v) => v || '-' },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      width: 90,
      render: (s: number) => <Tag color={statusMap[s]?.color}>{statusMap[s]?.text}</Tag>,
    },
    {
      title: '操作',
      key: 'actions',
      width: 260,
      render: (_, record) => (
        <Space>
          {record.status === 0 && (
            <Button type="link" size="small" icon={<SendOutlined />} onClick={() => handlePublish(record.id)}>
              发布
            </Button>
          )}
          {record.status === 1 && (
            <Button type="link" size="small" icon={<StopOutlined />} onClick={() => handleClose(record.id)}>
              关闭
            </Button>
          )}
          <Button type="link" size="small" icon={<EditOutlined />} onClick={() => handleEdit(record)}>
            编辑
          </Button>
          <Popconfirm title="确定删除该展览？" onConfirm={() => handleDelete(record.id)}>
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
          placeholder="搜索展览"
          allowClear
          onSearch={(v) => { setKeyword(v); setPageNum(1) }}
          style={{ width: 240 }}
          prefix={<SearchOutlined />}
        />
        <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>
          新增展览
        </Button>
      </Space>

      <Table
        rowKey="id"
        columns={columns}
        dataSource={exhibitions}
        loading={loading}
        pagination={{
          current: pageNum,
          pageSize,
          total,
          onChange: (p) => setPageNum(p),
          showTotal: (t) => `共 ${t} 条`,
        }}
      />

      <ExhibitionFormModal
        open={modalOpen}
        editingExhibition={editingExhibition}
        onClose={() => setModalOpen(false)}
        onSuccess={loadExhibitions}
      />
    </div>
  )
}
