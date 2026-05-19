import type { ServiceType } from '../api/types'

export const serviceTypeLabels: Record<ServiceType, string> = {
  SHORT_RENT: '短租自驾',
  LONG_RENT: '月租长租',
  AIRPORT_TRANSFER: '接送机预约',
  CORPORATE_RENT: '企业租车'
}

export const serviceStatusLabels: Record<string, string> = {
  OPEN: '待跟进',
  PROCESSING: '处理中',
  RESOLVED: '已完成',
  CANCELLED: '已取消'
}

export const orderStatusLabels: Record<string, string> = {
  PENDING_PAYMENT: '待支付',
  PAID: '已支付',
  CONFIRMED: '商家已确认',
  IN_USE: '用车中',
  COMPLETED: '已完成',
  CANCELLED: '已取消',
  REFUNDING: '退款中',
  REFUNDED: '已退款'
}

export const userRoleLabels: Record<string, string> = {
  USER: '用户',
  MERCHANT: '商家',
  ADMIN: '管理员'
}

export function serviceLabel(type?: string) {
  return serviceTypeLabels[type as ServiceType] || type || '-'
}

export function statusLabel(status?: string) {
  if (!status) return '-'
  return orderStatusLabels[status] || serviceStatusLabels[status] || status
}

export function money(value?: number | string | null) {
  const amount = Number(value || 0)
  return `￥${amount.toLocaleString('zh-CN', { maximumFractionDigits: 2 })}`
}

export function dateText(value?: string | null) {
  if (!value) return '-'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  return date.toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

export function fullDateText(value?: string | null) {
  if (!value) return '-'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}
