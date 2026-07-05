import { Card, Row, Col, Statistic, Typography } from 'antd'
import { UserOutlined, PictureOutlined, ClockCircleOutlined } from '@ant-design/icons'
import { useAuthStore } from '@/store/authStore'

const { Title } = Typography

export default function DashboardPage() {
  const user = useAuthStore((s) => s.user)

  const today = new Date().toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'long',
  })

  return (
    <div>
      <Title level={4}>
        欢迎回来，{user?.nickname || user?.username}
      </Title>
      <Typography.Text type="secondary">{today}</Typography.Text>

      <Row gutter={16} style={{ marginTop: 24 }}>
        <Col span={8}>
          <Card>
            <Statistic title="用户总数" value={0} prefix={<UserOutlined />} />
          </Card>
        </Col>
        <Col span={8}>
          <Card>
            <Statistic title="展览总数" value={0} prefix={<PictureOutlined />} />
          </Card>
        </Col>
        <Col span={8}>
          <Card>
            <Statistic title="时段总数" value={0} prefix={<ClockCircleOutlined />} />
          </Card>
        </Col>
      </Row>
    </div>
  )
}
