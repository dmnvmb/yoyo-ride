export const ORDER_STATUS = {
  0: { text: '待接单', cls: 'st-wait', type: 'warning' },
  1: { text: '司机接驾', cls: 'st-accept', type: 'primary' },
  2: { text: '行程中', cls: 'st-run', type: 'primary' },
  3: { text: '已完成', cls: 'st-done', type: 'success' },
  4: { text: '已取消', cls: 'st-cancel', type: 'info' }
}

export function statusText(s) {
  return (ORDER_STATUS[s] || {}).text || '-'
}

export function statusCls(s) {
  return (ORDER_STATUS[s] || {}).cls || ''
}

export function statusType(s) {
  return (ORDER_STATUS[s] || {}).type || 'info'
}

export function money(v) {
  if (v === null || v === undefined || v === '') return '0.00'
  return Number(v).toFixed(2)
}

export function dt(v) {
  if (!v) return '-'
  return String(v).replace('T', ' ').slice(0, 16)
}

export const DRIVER_STATUS = {
  0: { text: '待审核', type: 'warning' },
  1: { text: '已通过', type: 'success' },
  2: { text: '已驳回', type: 'danger' },
  3: { text: '已封禁', type: 'info' }
}
