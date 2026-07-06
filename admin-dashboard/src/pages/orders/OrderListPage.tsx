import { useState, useEffect, useCallback } from 'react'
import {
  Table, Button, Space, Input, Select, Tag, Modal, Popconfirm,
  message, DatePicker, InputNumber, Divider, Descriptions,
} from 'antd'
import {
  PlusOutlined, SearchOutlined, DollarOutlined,
  RollbackOutlined, EyeOutlined, DeleteOutlined,
  AuditOutlined, ShopOutlined,
} from '@ant-design/icons'
import type { ColumnsType } from 'antd/es/table'
import type { PaymentOrder, OrderQuery, ReconciliationReport } from '@/types/order'
import {
  getOrders, getOrder, createOrder, payOrder, refundOrder,
  onsiteOrder, getReconciliation,
} from '@/api/orders'
import { getTicketsByOrder } from '@/api/tickets'
import type { Exhibition } from '@/types/exhibition'
import { getExhibitions } from '@/api/exhibitions'
import type { TimeSlot } from '@/types/timeslot'
import { getTimeslotsByExhibition } from '@/api/timeslots'
import type { TicketPriceConfig } from '@/types/ticketPrice'
import { getTicketPrices } from '@/api/ticketPrices'
import type { Ticket } from '@/types/ticket'
import { api } from '@/api/client'
import dayjs from 'dayjs'

// ── Constants ──────────────────────────────────────────

const orderStatusMap: Record<string, { color: string; text: string }> = {
  UNPAID: { color: 'default', text: '未支付' },
  PAID: { color: 'green', text: '已支付' },
  PARTIAL_REFUND: { color: 'orange', text: '部分退款' },
  FULL_REFUND: { color: 'red', text: '全额退款' },
  CLOSED: { color: 'red', text: '已关闭' },
}

const paymentMethodLabels: Record<string, string> = {
  WECHAT: '微信支付',
  ALIPAY: '支付宝',
  COUNTER_CASH: '现金柜台',
}

const typeLabels: Record<string, string> = {
  FREE: '免费',
  ADULT: '成人票',
  CHILD: '儿童票',
  STUDENT: '学生票',
  SENIOR: '老年票',
}

const verifyStatusMap: Record<string, { color: string; text: string }> = {
  UNUSED: { color: 'default', text: '未使用' },
  USED: { color: 'green', text: '已使用' },
  REFUNDED: { color: 'red', text: '已退款' },
}

// ── Component ──────────────────────────────────────────

export default function OrderListPage() {
  // ── Pagination & Search ──
  const [orders, setOrders] = useState<PaymentOrder[]>([])
  const [total, setTotal] = useState(0)
  const [pageNum, setPageNum] = useState(1)
  const [pageSize] = useState(10)
  const [keywordInput, setKeywordInput] = useState('')
  const [keyword, setKeyword] = useState('')
  const [orderStatus, setOrderStatus] = useState<string | undefined>(undefined)
  const [startDate, setStartDate] = useState<string | undefined>(undefined)
  const [endDate, setEndDate] = useState<string | undefined>(undefined)
  const [loading, setLoading] = useState(false)

  // ── Create/Onsite Order Modal ──
  const [orderModalOpen, setOrderModalOpen] = useState(false)
  const [orderModalMode, setOrderModalMode] = useState<'create' | 'onsite'>('create')
  const [exhibitions, setExhibitions] = useState<Exhibition[]>([])
  const [selExhibitionId, setSelExhibitionId] = useState<number | undefined>(undefined)
  const [timeslots, setTimeslots] = useState<TimeSlot[]>([])
  const [selSlotId, setSelSlotId] = useState<number | undefined>(undefined)
  const [ticketPrices, setTicketPrices] = useState<TicketPriceConfig[]>([])
  const [orderUserId, setOrderUserId] = useState<number | undefined>(undefined)
  const [orderItems, setOrderItems] = useState<
    { ticket_type: string; quantity: number; unit_price?: number }[]
  >([])
  const [remark, setRemark] = useState('')
  const [orderSubmitting, setOrderSubmitting] = useState(false)

  // ── Pay Modal ──
  const [payModalOpen, setPayModalOpen] = useState(false)
  const [payOrderNo, setPayOrderNo] = useState('')
  const [paymentMethod, setPaymentMethod] = useState<string>('WECHAT')

  // ── Refund Modal ──
  const [refundModalOpen, setRefundModalOpen] = useState(false)
  const [refundOrderData, setRefundOrderData] = useState<PaymentOrder | null>(null)
  const [refundTickets, setRefundTickets] = useState<Ticket[]>([])
  const [selectedTicketIds, setSelectedTicketIds] = useState<number[]>([])
  const [refundReason, setRefundReason] = useState('')
  const [operatorId, setOperatorId] = useState<number | undefined>(undefined)

  // ── Detail Modal ──
  const [detailModalOpen, setDetailModalOpen] = useState(false)
  const [detailOrderData, setDetailOrderData] = useState<PaymentOrder | null>(null)
  const [detailTickets, setDetailTickets] = useState<Ticket[]>([])
  const [detailLoading, setDetailLoading] = useState(false)

  // ── Reconciliation Modal ──
  const [reconModalOpen, setReconModalOpen] = useState(false)
  const [reconDate, setReconDate] = useState<string>(dayjs().format('YYYY-MM-DD'))
  const [reconReport, setReconReport] = useState<ReconciliationReport | null>(null)
  const [reconLoading, setReconLoading] = useState(false)

  // ── Data Loading ──

  const loadOrders = useCallback(async () => {
    setLoading(true)
    try {
      const params: OrderQuery = { pageNum, pageSize }
      if (keyword) params.keyword = keyword
      if (orderStatus) params.orderStatus = orderStatus
      if (startDate) params.startDate = startDate
      if (endDate) params.endDate = endDate
      const res = await getOrders(params)
      if (res.code === 200) {
        setOrders(res.data.records)
        setTotal(res.data.total)
      }
    } finally {
      setLoading(false)
    }
  }, [pageNum, pageSize, keyword, orderStatus, startDate, endDate])

  useEffect(() => {
    loadOrders()
  }, [loadOrders])

  // ── Search Handlers ──

  const handleSearch = () => {
    setKeyword(keywordInput)
    setPageNum(1)
  }

  const handleReset = () => {
    setKeywordInput('')
    setKeyword('')
    setOrderStatus(undefined)
    setStartDate(undefined)
    setEndDate(undefined)
    setPageNum(1)
  }

  // ── Create/Onsite Order Handlers ──

  const openOrderModal = async (mode: 'create' | 'onsite') => {
    setOrderModalMode(mode)
    setSelExhibitionId(undefined)
    setSelSlotId(undefined)
    setOrderUserId(undefined)
    setOrderItems([])
    setRemark('')
    setOrderModalOpen(true)
    const res = await getExhibitions({ pageSize: 999 })
    if (res.code === 200) setExhibitions(res.data.records)
  }

  const handleExhibitionChange = async (value: number) => {
    setSelExhibitionId(value)
    setSelSlotId(undefined)
    setOrderItems([])
    const [timeslotsRes, pricesRes] = await Promise.all([
      getTimeslotsByExhibition(value),
      getTicketPrices(value),
    ])
    if (timeslotsRes.code === 200) setTimeslots(timeslotsRes.data)
    if (pricesRes.code === 200) setTicketPrices(pricesRes.data)
  }

  const addOrderItem = () => {
    setOrderItems([...orderItems, { ticket_type: '', quantity: 1, unit_price: undefined }])
  }

  const removeOrderItem = (index: number) => {
    setOrderItems(orderItems.filter((_, i) => i !== index))
  }

  const updateOrderItem = (index: number, field: string, value: number | string) => {
    const items = [...orderItems]
    if (field === 'ticket_type') {
      items[index].ticket_type = value as string
      const price = ticketPrices.find((p) => p.ticket_type === value)
      items[index].unit_price = price?.price
    } else if (field === 'quantity') {
      items[index].quantity = value as number
    } else if (field === 'unit_price') {
      items[index].unit_price = value as number
    }
    setOrderItems(items)
  }

  const handleOrderSubmit = async () => {
    if (!orderUserId || !selExhibitionId || !selSlotId || orderItems.length === 0) {
      message.warning('请填写完整信息')
      return
    }
    const hasEmptyType = orderItems.some((i) => !i.ticket_type)
    if (hasEmptyType) {
      message.warning('请选择所有票种的类型')
      return
    }
    setOrderSubmitting(true)
    try {
      const payload = {
        user_id: orderUserId,
        exhibition_id: selExhibitionId,
        slot_id: selSlotId,
        items: orderItems.map((i) => ({
          ticket_type: i.ticket_type,
          quantity: i.quantity,
          ...(i.unit_price !== undefined ? { unit_price: i.unit_price } : {}),
        })),
        ...(remark ? { remark } : {}),
      }
      if (orderModalMode === 'create') {
        await createOrder(payload)
        message.success('订单创建成功')
      } else {
        await onsiteOrder(payload)
        message.success('现场售票成功')
      }
      setOrderModalOpen(false)
      loadOrders()
    } finally {
      setOrderSubmitting(false)
    }
  }

  // ── Pay Handlers ──

  const openPayModal = (record: PaymentOrder) => {
    setPayOrderNo(record.order_no)
    setPaymentMethod('WECHAT')
    setPayModalOpen(true)
  }

  const handlePaySubmit = async () => {
    await payOrder({ order_no: payOrderNo, payment_method: paymentMethod })
    message.success('支付成功')
    setPayModalOpen(false)
    loadOrders()
  }

  // ── Refund Handlers ──

  const openRefundModal = async (record: PaymentOrder) => {
    setRefundOrderData(record)
    setRefundReason('')
    setOperatorId(undefined)
    setSelectedTicketIds([])
    setRefundModalOpen(true)
    const res = await getTicketsByOrder(record.order_no)
    if (res.code === 200) setRefundTickets(res.data)
  }

  const handleRefundSubmit = async () => {
    if (!refundOrderData || !refundReason || operatorId === undefined) {
      message.warning('请填写完整退款信息')
      return
    }
    await refundOrder({
      order_no: refundOrderData.order_no,
      refund_reason: refundReason,
      ticket_ids: selectedTicketIds.length > 0 ? selectedTicketIds : undefined,
      operator_id: operatorId,
    })
    message.success('退款成功')
    setRefundModalOpen(false)
    loadOrders()
  }

  // ── Detail Handlers ──

  const openDetailModal = async (record: PaymentOrder) => {
    setDetailLoading(true)
    setDetailModalOpen(true)
    try {
      const res = await getOrder(record.order_no)
      if (res.code === 200) setDetailOrderData(res.data)
      const ticketsRes = await getTicketsByOrder(record.order_no)
      if (ticketsRes.code === 200) setDetailTickets(ticketsRes.data)
    } finally {
      setDetailLoading(false)
    }
  }

  // ── Delete Handler ──

  const handleDelete = async (orderNo: string) => {
    await api.delete(`/api/payment/order/${orderNo}`)
    message.success('删除成功')
    loadOrders()
  }

  // ── Reconciliation Handlers ──

  const openReconModal = () => {
    setReconDate(dayjs().format('YYYY-MM-DD'))
    setReconReport(null)
    setReconModalOpen(true)
  }

  const handleReconSearch = async () => {
    setReconLoading(true)
    try {
      const res = await getReconciliation(reconDate)
      if (res.code === 200) setReconReport(res.data)
    } finally {
      setReconLoading(false)
    }
  }

  // ── Table Columns ──

  const columns: ColumnsType<PaymentOrder> = [
    { title: '订单号', dataIndex: 'order_no', key: 'order_no', width: 180 },
    { title: '用户ID', dataIndex: 'user_id', key: 'user_id', width: 80 },
    {
      title: '金额',
      dataIndex: 'total_amount',
      key: 'total_amount',
      width: 100,
      render: (v: number) => `¥${v.toFixed(2)}`,
    },
    {
      title: '状态',
      dataIndex: 'order_status',
      key: 'order_status',
      width: 100,
      render: (s: string) => {
        const m = orderStatusMap[s]
        return <Tag color={m?.color}>{m?.text || s}</Tag>
      },
    },
    { title: '时间', dataIndex: 'create_time', key: 'create_time', width: 180 },
    {
      title: '操作',
      key: 'actions',
      width: 300,
      render: (_, record) => (
        <Space size="small">
          <Button type="link" size="small" icon={<EyeOutlined />} onClick={() => openDetailModal(record)}>
            详情
          </Button>
          {record.order_status === 'UNPAID' && (
            <Button type="link" size="small" icon={<DollarOutlined />} onClick={() => openPayModal(record)}>
              支付
            </Button>
          )}
          {(record.order_status === 'PAID' || record.order_status === 'PARTIAL_REFUND') && (
            <Button type="link" size="small" icon={<RollbackOutlined />} onClick={() => openRefundModal(record)}>
              退款
            </Button>
          )}
          <Popconfirm title="确定删除该订单？" onConfirm={() => handleDelete(record.order_no)}>
            <Button type="link" size="small" danger icon={<DeleteOutlined />}>
              删除
            </Button>
          </Popconfirm>
        </Space>
      ),
    },
  ]

  // ── Render ──

  return (
    <div>
      {/* ── Search Bar ── */}
      <Space style={{ marginBottom: 16 }} wrap>
        <Input
          placeholder="搜索订单号"
          allowClear
          value={keywordInput}
          onChange={(e) => setKeywordInput(e.target.value)}
          onPressEnter={handleSearch}
          style={{ width: 200 }}
          prefix={<SearchOutlined />}
        />
        <Select
          placeholder="订单状态"
          allowClear
          style={{ width: 140 }}
          value={orderStatus}
          onChange={(v) => setOrderStatus(v)}
          options={Object.entries(orderStatusMap).map(([key, val]) => ({
            value: key,
            label: val.text,
          }))}
        />
        <DatePicker.RangePicker
          value={
            startDate && endDate
              ? [dayjs(startDate), dayjs(endDate)]
              : undefined
          }
          onChange={(_, dateStrings) => {
            setStartDate(dateStrings[0] || undefined)
            setEndDate(dateStrings[1] || undefined)
          }}
        />
        <Button type="primary" onClick={handleSearch}>
          查询
        </Button>
        <Button onClick={handleReset}>重置</Button>
      </Space>

      {/* ── Toolbar ── */}
      <Space style={{ marginBottom: 16 }}>
        <Button type="primary" icon={<PlusOutlined />} onClick={() => openOrderModal('create')}>
          创建订单
        </Button>
        <Button icon={<ShopOutlined />} onClick={() => openOrderModal('onsite')}>
          现场售票
        </Button>
        <Button icon={<AuditOutlined />} onClick={openReconModal}>
          对账报表
        </Button>
      </Space>

      {/* ── Table ── */}
      <Table
        rowKey="id"
        columns={columns}
        dataSource={orders}
        loading={loading}
        scroll={{ x: 960 }}
        pagination={{
          current: pageNum,
          pageSize,
          total,
          onChange: (p) => setPageNum(p),
          showTotal: (t) => `共 ${t} 条`,
        }}
      />

      {/* ═══════════════════════════════════════════════════
          Create / Onsite Order Modal
         ═══════════════════════════════════════════════════ */}
      <Modal
        title={orderModalMode === 'create' ? '创建订单' : '现场售票'}
        open={orderModalOpen}
        onOk={handleOrderSubmit}
        onCancel={() => setOrderModalOpen(false)}
        confirmLoading={orderSubmitting}
        width={640}
        destroyOnHidden
      >
        <Space direction="vertical" style={{ width: '100%' }} size="middle">
          {/* User ID */}
          <div>
            <span style={{ display: 'inline-block', width: 80 }}>用户ID：</span>
            <InputNumber
              placeholder="请输入用户ID"
              style={{ width: 200 }}
              value={orderUserId}
              onChange={(v) => setOrderUserId(v ?? undefined)}
            />
          </div>

          {/* Exhibition */}
          <div>
            <span style={{ display: 'inline-block', width: 80 }}>展览：</span>
            <Select
              placeholder="请选择展览"
              style={{ width: 400 }}
              value={selExhibitionId}
              onChange={handleExhibitionChange}
              showSearch
              optionFilterProp="label"
              options={exhibitions.map((e) => ({
                value: e.id,
                label: `${e.exhibition_name} (${e.exhibition_code})`,
              }))}
            />
          </div>

          {/* Timeslot */}
          <div>
            <span style={{ display: 'inline-block', width: 80 }}>时段：</span>
            <Select
              placeholder="请选择时段"
              style={{ width: 400 }}
              value={selSlotId}
              onChange={(v) => setSelSlotId(v)}
              disabled={!selExhibitionId}
              options={timeslots.map((t) => ({
                value: t.id,
                label: `${t.slot_date} ${t.start_time}-${t.end_time} (余${t.max_capacity - t.reserved_count})`,
              }))}
            />
          </div>

          {/* Order Items */}
          <Divider orientation="left" plain>票种明细</Divider>
          {orderItems.map((item, index) => (
            <Space key={index} style={{ width: '100%' }} align="baseline">
              <Select
                placeholder="票种"
                style={{ width: 130 }}
                value={item.ticket_type || undefined}
                onChange={(v) => updateOrderItem(index, 'ticket_type', v)}
                options={ticketPrices.map((p) => ({
                  value: p.ticket_type,
                  label: `${typeLabels[p.ticket_type] || p.ticket_type} (¥${p.price.toFixed(2)})`,
                }))}
              />
              <InputNumber
                placeholder="数量"
                min={1}
                style={{ width: 70 }}
                value={item.quantity}
                onChange={(v) => updateOrderItem(index, 'quantity', v ?? 1)}
              />
              <InputNumber
                placeholder="单价"
                min={0}
                step={0.01}
                style={{ width: 110 }}
                value={item.unit_price}
                onChange={(v) => updateOrderItem(index, 'unit_price', v ?? 0)}
                prefix="¥"
              />
              <Button danger size="small" onClick={() => removeOrderItem(index)}>
                移除
              </Button>
            </Space>
          ))}
          <Button type="dashed" onClick={addOrderItem} block>
            + 添加票种
          </Button>

          {/* Remark */}
          <div>
            <span style={{ display: 'inline-block', width: 80 }}>备注：</span>
            <Input
              placeholder="订单备注（可选）"
              value={remark}
              onChange={(e) => setRemark(e.target.value)}
              style={{ width: 400 }}
            />
          </div>
        </Space>
      </Modal>

      {/* ═══════════════════════════════════════════════════
          Pay Modal
         ═══════════════════════════════════════════════════ */}
      <Modal
        title="支付确认"
        open={payModalOpen}
        onOk={handlePaySubmit}
        onCancel={() => setPayModalOpen(false)}
        destroyOnHidden
      >
        <Space direction="vertical" style={{ width: '100%' }} size="middle">
          <div>订单号：{payOrderNo}</div>
          <div>
            <span style={{ display: 'inline-block', width: 80 }}>支付方式：</span>
            <Select
              style={{ width: 200 }}
              value={paymentMethod}
              onChange={(v) => setPaymentMethod(v)}
              options={[
                { value: 'WECHAT', label: '微信支付' },
                { value: 'ALIPAY', label: '支付宝' },
                { value: 'COUNTER_CASH', label: '现金柜台' },
              ]}
            />
          </div>
        </Space>
      </Modal>

      {/* ═══════════════════════════════════════════════════
          Refund Modal
         ═══════════════════════════════════════════════════ */}
      <Modal
        title="退款处理"
        open={refundModalOpen}
        onOk={handleRefundSubmit}
        onCancel={() => setRefundModalOpen(false)}
        width={520}
        destroyOnHidden
      >
        <Space direction="vertical" style={{ width: '100%' }} size="middle">
          <div>订单号：{refundOrderData?.order_no}</div>

          {refundTickets.length > 0 && (
            <>
              <Divider orientation="left" plain>选择退票</Divider>
              {refundTickets
                .filter((t) => t.verify_status !== 'REFUNDED')
                .map((ticket) => (
                  <label key={ticket.id} style={{ display: 'block' }}>
                    <input
                      type="checkbox"
                      checked={selectedTicketIds.includes(ticket.id)}
                      onChange={(e) => {
                        if (e.target.checked) {
                          setSelectedTicketIds([...selectedTicketIds, ticket.id])
                        } else {
                          setSelectedTicketIds(selectedTicketIds.filter((id) => id !== ticket.id))
                        }
                      }}
                    />{' '}
                    {ticket.ticket_no} ({typeLabels[ticket.ticket_type] || ticket.ticket_type}){' '}
                    <Tag color={verifyStatusMap[ticket.verify_status]?.color}>
                      {verifyStatusMap[ticket.verify_status]?.text || ticket.verify_status}
                    </Tag>
                  </label>
                ))}
              {refundTickets.filter((t) => t.verify_status !== 'REFUNDED').length === 0 && (
                <div style={{ color: '#999' }}>该订单所有门票均已退款</div>
              )}
            </>
          )}

          <Divider orientation="left" plain>退款信息</Divider>
          <div>
            <span style={{ display: 'inline-block', width: 80 }}>退款原因：</span>
            <Input
              placeholder="请输入退款原因"
              value={refundReason}
              onChange={(e) => setRefundReason(e.target.value)}
              style={{ width: 300 }}
            />
          </div>
          <div>
            <span style={{ display: 'inline-block', width: 80 }}>操作人ID：</span>
            <InputNumber
              placeholder="请输入操作人ID"
              style={{ width: 200 }}
              value={operatorId}
              onChange={(v) => setOperatorId(v ?? undefined)}
            />
          </div>
        </Space>
      </Modal>

      {/* ═══════════════════════════════════════════════════
          Detail Modal
         ═══════════════════════════════════════════════════ */}
      <Modal
        title="订单详情"
        open={detailModalOpen}
        onCancel={() => setDetailModalOpen(false)}
        footer={null}
        width={700}
        destroyOnHidden
      >
        {detailLoading ? (
          <div style={{ textAlign: 'center', padding: 24 }}>加载中...</div>
        ) : detailOrderData ? (
          <>
            <Descriptions column={2} bordered size="small">
              <Descriptions.Item label="订单号">{detailOrderData.order_no}</Descriptions.Item>
              <Descriptions.Item label="用户ID">{detailOrderData.user_id}</Descriptions.Item>
              <Descriptions.Item label="总金额">¥{detailOrderData.total_amount.toFixed(2)}</Descriptions.Item>
              <Descriptions.Item label="已支付">¥{detailOrderData.paid_amount.toFixed(2)}</Descriptions.Item>
              <Descriptions.Item label="已退款">¥{detailOrderData.refund_amount.toFixed(2)}</Descriptions.Item>
              <Descriptions.Item label="状态">
                <Tag color={orderStatusMap[detailOrderData.order_status]?.color}>
                  {orderStatusMap[detailOrderData.order_status]?.text || detailOrderData.order_status}
                </Tag>
              </Descriptions.Item>
              <Descriptions.Item label="支付方式">
                {detailOrderData.payment_method
                  ? paymentMethodLabels[detailOrderData.payment_method] || detailOrderData.payment_method
                  : '-'}
              </Descriptions.Item>
              <Descriptions.Item label="交易号">
                {detailOrderData.transaction_id || '-'}
              </Descriptions.Item>
              <Descriptions.Item label="支付时间">
                {detailOrderData.paid_time || '-'}
              </Descriptions.Item>
              <Descriptions.Item label="备注">{detailOrderData.remark || '-'}</Descriptions.Item>
              <Descriptions.Item label="创建时间" span={2}>
                {detailOrderData.create_time}
              </Descriptions.Item>
            </Descriptions>

            {detailOrderData.items && detailOrderData.items.length > 0 && (
              <>
                <Divider orientation="left" plain>订单明细</Divider>
                <Table
                  rowKey="id"
                  dataSource={detailOrderData.items}
                  columns={[
                    {
                      title: '票种',
                      dataIndex: 'ticket_type',
                      key: 'ticket_type',
                      render: (t: string) => typeLabels[t] || t,
                    },
                    { title: '数量', dataIndex: 'quantity', key: 'quantity' },
                    {
                      title: '单价',
                      dataIndex: 'unit_price',
                      key: 'unit_price',
                      render: (v: number) => `¥${v.toFixed(2)}`,
                    },
                    {
                      title: '小计',
                      dataIndex: 'subtotal',
                      key: 'subtotal',
                      render: (v: number) => `¥${v.toFixed(2)}`,
                    },
                  ]}
                  pagination={false}
                  size="small"
                />
              </>
            )}

            {detailTickets.length > 0 && (
              <>
                <Divider orientation="left" plain>关联门票</Divider>
                <Table
                  rowKey="id"
                  dataSource={detailTickets}
                  columns={[
                    { title: '票号', dataIndex: 'ticket_no', key: 'ticket_no' },
                    {
                      title: '票种',
                      dataIndex: 'ticket_type',
                      key: 'ticket_type',
                      render: (t: string) => typeLabels[t] || t,
                    },
                    {
                      title: '状态',
                      dataIndex: 'verify_status',
                      key: 'verify_status',
                      render: (s: string) => (
                        <Tag color={verifyStatusMap[s]?.color}>
                          {verifyStatusMap[s]?.text || s}
                        </Tag>
                      ),
                    },
                  ]}
                  pagination={false}
                  size="small"
                />
              </>
            )}
          </>
        ) : null}
      </Modal>

      {/* ═══════════════════════════════════════════════════
          Reconciliation Modal
         ═══════════════════════════════════════════════════ */}
      <Modal
        title="对账报表"
        open={reconModalOpen}
        onCancel={() => setReconModalOpen(false)}
        footer={null}
        destroyOnHidden
      >
        <Space direction="vertical" style={{ width: '100%' }} size="middle">
          <Space>
            <DatePicker
              value={dayjs(reconDate)}
              onChange={(date) =>
                setReconDate(date ? date.format('YYYY-MM-DD') : dayjs().format('YYYY-MM-DD'))
              }
            />
            <Button type="primary" onClick={handleReconSearch} loading={reconLoading}>
              查询
            </Button>
          </Space>

          {reconReport && (
            <>
              <Divider />
              <Descriptions column={2} bordered size="small">
                <Descriptions.Item label="日期">{reconReport.date}</Descriptions.Item>
                <Descriptions.Item label="总订单数">{reconReport.total_orders}</Descriptions.Item>
                <Descriptions.Item label="总金额">¥{reconReport.total_amount.toFixed(2)}</Descriptions.Item>
                <Descriptions.Item label="总退款笔数">{reconReport.total_refunds}</Descriptions.Item>
                <Descriptions.Item label="总退款金额">
                  ¥{reconReport.total_refund_amount.toFixed(2)}
                </Descriptions.Item>
                <Descriptions.Item label="净收入">¥{reconReport.net_amount.toFixed(2)}</Descriptions.Item>
              </Descriptions>
            </>
          )}

          {!reconReport && (
            <div style={{ color: '#999', textAlign: 'center', padding: 24 }}>
              选择日期后点击「查询」查看对账报表
            </div>
          )}
        </Space>
      </Modal>
    </div>
  )
}
