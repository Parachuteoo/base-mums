import { useState } from 'react'
import { Table, Upload, Button, message, Space } from 'antd'
import { UploadOutlined } from '@ant-design/icons'
import type { UploadProps } from 'antd'
import type { ColumnsType } from 'antd/es/table'
import type { UploadedFile } from '@/types/common'
import { uploadFile } from '@/api/common'

export default function FilePage() {
  const [files, setFiles] = useState<UploadedFile[]>([])

  const handleUpload: UploadProps['customRequest'] = async ({ file, onSuccess, onError }) => {
    try {
      const res = await uploadFile(file as File)
      if (res.code === 200) {
        message.success('上传成功')
        onSuccess?.(res.data)
        setFiles((prev) => [...prev, res.data])
      } else {
        onError?.(new Error(res.message || '上传失败'))
      }
    } catch (err) {
      onError?.(err as Error)
      message.error('上传失败')
    }
  }

  const columns: ColumnsType<UploadedFile> = [
    { title: '文件名', dataIndex: 'original_name', key: 'original_name' },
    { title: '路径', dataIndex: 'file_path', key: 'file_path' },
    {
      title: '大小',
      dataIndex: 'file_size',
      key: 'file_size',
      render: (v: number) => `${(v / 1024).toFixed(1)} KB`,
    },
    { title: '上传时间', dataIndex: 'create_time', key: 'create_time' },
  ]

  return (
    <div>
      <Space style={{ marginBottom: 16 }}>
        <Upload customRequest={handleUpload} showUploadList={false}>
          <Button icon={<UploadOutlined />}>上传文件</Button>
        </Upload>
      </Space>

      <Table
        rowKey="id"
        columns={columns}
        dataSource={files}
        pagination={false}
      />
    </div>
  )
}
