import React from 'react'
import { Navigate } from 'react-router-dom'
import { useAuthStore } from '@/store/authStore'

interface Props {
  permission?: string
  children: React.ReactNode
}

const PermissionGuard: React.FC<Props> = ({ permission, children }) => {
  const token = useAuthStore((s) => s.token)
  const roles = useAuthStore((s) => s.roles)

  // 未登录跳 /login
  if (!token) return <Navigate to="/login" replace />

  // ADMIN 角色拥有所有权限
  if (roles.includes('ADMIN')) return <>{children}</>

  // 无权限跳 /403
  if (permission && !roles.includes(permission)) {
    return <Navigate to="/403" replace />
  }

  return <>{children}</>
}

export default PermissionGuard
