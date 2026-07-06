import { useState, useEffect, useRef } from 'react'
import { Card, Row, Col, Statistic } from 'antd'
import {
  UserOutlined,
  DollarOutlined,
  TeamOutlined,
  PictureOutlined,
} from '@ant-design/icons'
import ReactECharts from 'echarts-for-react'
import dayjs from 'dayjs'
import axios from 'axios'

/** 日营收记录 */
interface RevenueItem {
  date?: string
  report_date?: string
  amount?: number
  revenue?: number
}

export default function DashboardV2Page() {
  /* ----- KPI 状态（后续接真实接口） ----- */
  const [visitorsToday] = useState(1256)
  const [revenueToday] = useState(35800.0)
  const [occupancy, setOccupancy] = useState(0)
  const [exhibitionCount] = useState(8)

  /* ----- 营收趋势图数据 ----- */
  const [revenueDates, setRevenueDates] = useState<string[]>([])
  const [revenueAmounts, setRevenueAmounts] = useState<number[]>([])

  const wsRef = useRef<WebSocket | null>(null)

  /* ---- 1. 获取最近 7 天营收数据 ---- */
  useEffect(() => {
    const fetchRevenue = async () => {
      try {
        const endDate = dayjs().format('YYYY-MM-DD')
        const startDate = dayjs().subtract(6, 'day').format('YYYY-MM-DD')
        const res = await axios.get('/api/report/revenue', {
          params: { startDate, endDate },
        })

        // 兼容多种 API 响应结构
        const raw: RevenueItem[] =
          (res.data as any)?.data ?? (res.data as any)?.records ?? res.data ?? []

        if (Array.isArray(raw) && raw.length > 0) {
          const dates: string[] = []
          const amounts: number[] = []
          raw.forEach((item) => {
            dates.push(dayjs(item.date || item.report_date).format('MM/DD'))
            amounts.push(Number(item.amount ?? item.revenue ?? 0))
          })
          setRevenueDates(dates)
          setRevenueAmounts(amounts)
          return
        }
      } catch {
        /* API 不可用时使用模拟数据 */
      }

      // Fallback: 7 天模拟数据
      const dates: string[] = []
      const amounts: number[] = []
      for (let i = 6; i >= 0; i--) {
        dates.push(dayjs().subtract(i, 'day').format('MM/DD'))
        amounts.push(Math.floor(Math.random() * 8000) + 2000)
      }
      setRevenueDates(dates)
      setRevenueAmounts(amounts)
    }

    fetchRevenue()
  }, [])

  /* ---- 2. WebSocket 推在馆人数 ---- */
  useEffect(() => {
    try {
      const ws = new WebSocket('ws://localhost:8088/api/dashboard/ws')
      wsRef.current = ws

      ws.onmessage = (event: MessageEvent) => {
        try {
          const data = JSON.parse(event.data)
          if (typeof data.occupancy === 'number') {
            setOccupancy(data.occupancy)
          } else if (typeof data === 'number') {
            setOccupancy(data)
          }
        } catch {
          /* 忽略非 JSON 消息 */
        }
      }

      ws.onerror = () => {
        /* 连接失败，保持默认值 */
      }
    } catch {
      /* 浏览器不支持 WebSocket */
    }

    return () => {
      wsRef.current?.close()
    }
  }, [])

  /* ======== ECharts 配置 ======== */

  /** 营收趋势折线图 */
  const lineOption = {
    tooltip: {
      trigger: 'axis' as const,
      backgroundColor: '#1a1a3e',
      borderColor: '#2a2a5e',
      textStyle: { color: '#fff' },
    },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category' as const,
      data: revenueDates,
      axisLine: { lineStyle: { color: '#2a2a5e' } },
      axisLabel: { color: '#8a8ab5' },
    },
    yAxis: {
      type: 'value' as const,
      axisLine: { show: false },
      axisLabel: { color: '#8a8ab5' },
      splitLine: { lineStyle: { color: '#2a2a5e', type: 'dashed' as const } },
    },
    series: [
      {
        data: revenueAmounts,
        type: 'line' as const,
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: { width: 3, color: '#00d4ff' },
        areaStyle: {
          color: {
            type: 'linear' as const,
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(0, 212, 255, 0.3)' },
              { offset: 1, color: 'rgba(0, 212, 255, 0.01)' },
            ],
          },
        },
        itemStyle: { color: '#00d4ff' },
      },
    ],
  }

  /** 票种分布饼图（模拟数据） */
  const pieOption = {
    tooltip: {
      trigger: 'item' as const,
      backgroundColor: '#1a1a3e',
      borderColor: '#2a2a5e',
      textStyle: { color: '#fff' },
    },
    series: [
      {
        type: 'pie' as const,
        radius: ['40%', '70%'],
        center: ['50%', '50%'],
        avoidLabelOverlap: false,
        label: {
          show: true,
          formatter: '{b}: {d}%',
          color: '#8a8ab5',
        },
        labelLine: { lineStyle: { color: '#2a2a5e' } },
        data: [
          { name: '成人票', value: 856, itemStyle: { color: '#00d4ff' } },
          { name: '儿童票', value: 325, itemStyle: { color: '#ffd700' } },
          { name: '老人票', value: 128, itemStyle: { color: '#00e676' } },
          { name: '团体票', value: 67, itemStyle: { color: '#7c4dff' } },
          { name: '其他', value: 34, itemStyle: { color: '#ff6b6b' } },
        ],
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)',
          },
        },
      },
    ],
  }

  /** 核销率柱状图 */
  const barOption = {
    tooltip: {
      trigger: 'axis' as const,
      backgroundColor: '#1a1a3e',
      borderColor: '#2a2a5e',
      textStyle: { color: '#fff' },
    },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category' as const,
      data: ['已使用', '未使用', '已退款'],
      axisLine: { lineStyle: { color: '#2a2a5e' } },
      axisLabel: { color: '#8a8ab5' },
    },
    yAxis: {
      type: 'value' as const,
      axisLine: { show: false },
      axisLabel: { color: '#8a8ab5' },
      splitLine: { lineStyle: { color: '#2a2a5e', type: 'dashed' as const } },
    },
    series: [
      {
        type: 'bar' as const,
        barWidth: '40%',
        data: [
          { value: 723, itemStyle: { color: '#00e676' } },
          { value: 215, itemStyle: { color: '#ffd700' } },
          { value: 62, itemStyle: { color: '#ff6b6b' } },
        ],
      },
    ],
  }

  /* ======== 渲染 ======== */

  const cardStyle: React.CSSProperties = {
    background: '#1a1a3e',
    border: 'none',
    borderRadius: 8,
  }

  const cardHeadStyle: React.CSSProperties = {
    borderBottom: '1px solid #2a2a5e',
  }

  const cardTitleStyle: React.CSSProperties = {
    color: '#fff',
    fontSize: 16,
  }

  return (
    <div
      style={{
        background: '#0a0a2e',
        minHeight: '100vh',
        padding: 24,
      }}
    >
      {/* Row 1: KPI 卡片 */}
      <Row gutter={[16, 16]}>
        <Col xs={24} sm={12} lg={6}>
          <Card style={cardStyle}>
            <Statistic
              title={<span style={{ color: '#8a8ab5' }}>今日访客</span>}
              value={visitorsToday}
              prefix={<UserOutlined style={{ color: '#00d4ff' }} />}
              valueStyle={{ color: '#fff', fontSize: 28, fontWeight: 600 }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card style={cardStyle}>
            <Statistic
              title={<span style={{ color: '#8a8ab5' }}>今日收入</span>}
              value={revenueToday}
              precision={2}
              prefix={
                <span style={{ color: '#ffd700', marginRight: 4 }}>¥</span>
              }
              valueStyle={{ color: '#ffd700', fontSize: 28, fontWeight: 600 }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card style={cardStyle}>
            <Statistic
              title={<span style={{ color: '#8a8ab5' }}>在馆人数</span>}
              value={occupancy}
              prefix={<TeamOutlined style={{ color: '#00e676' }} />}
              valueStyle={{ color: '#00e676', fontSize: 28, fontWeight: 600 }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card style={cardStyle}>
            <Statistic
              title={<span style={{ color: '#8a8ab5' }}>展览总数</span>}
              value={exhibitionCount}
              prefix={<PictureOutlined style={{ color: '#7c4dff' }} />}
              valueStyle={{ color: '#7c4dff', fontSize: 28, fontWeight: 600 }}
            />
          </Card>
        </Col>
      </Row>

      {/* Row 2: 营收趋势折线图 */}
      <Row gutter={[16, 16]} style={{ marginTop: 24 }}>
        <Col span={24}>
          <Card
            title={<span style={cardTitleStyle}>营收趋势</span>}
            style={cardStyle}
            styles={{ header: cardHeadStyle }}
          >
            <ReactECharts option={lineOption} style={{ height: 350 }} />
          </Card>
        </Col>
      </Row>

      {/* Row 3: 票种分布（饼图）+ 核销率（柱状图） */}
      <Row gutter={[16, 16]} style={{ marginTop: 24 }}>
        <Col xs={24} lg={12}>
          <Card
            title={<span style={cardTitleStyle}>票种分布</span>}
            style={cardStyle}
            styles={{ header: cardHeadStyle }}
          >
            <ReactECharts option={pieOption} style={{ height: 350 }} />
          </Card>
        </Col>
        <Col xs={24} lg={12}>
          <Card
            title={<span style={cardTitleStyle}>核销率</span>}
            style={cardStyle}
            styles={{ header: cardHeadStyle }}
          >
            <ReactECharts option={barOption} style={{ height: 350 }} />
          </Card>
        </Col>
      </Row>
    </div>
  )
}
