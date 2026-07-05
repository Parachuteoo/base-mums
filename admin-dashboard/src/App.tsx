import { RouterProvider, createBrowserRouter } from 'react-router-dom'
import { ConfigProvider } from 'antd'
import zhCN from 'antd/locale/zh_CN'
import { router as appRouter } from '@/router'

interface AppProps {
  router?: ReturnType<typeof createBrowserRouter>
}

export default function App({ router }: AppProps) {
  const r = router ?? appRouter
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
      <RouterProvider router={r} />
    </ConfigProvider>
  )
}
