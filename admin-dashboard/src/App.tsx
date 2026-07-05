import { RouterProvider } from 'react-router-dom'
import { ConfigProvider } from 'antd'
import zhCN from 'antd/locale/zh_CN'
import { router as appRouter } from '@/router'

export default function App() {
  return (
    <ConfigProvider
      locale={zhCN}
      theme={{
        token: {
          colorPrimary: '#8B0000',
          borderRadius: 6,
        },
      }}
    >
      <RouterProvider router={appRouter} />
    </ConfigProvider>
  )
}
