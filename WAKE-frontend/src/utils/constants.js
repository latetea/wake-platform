export const ROLE_LABELS = {
  ADMIN: "管理员",
  EMPLOYER: "雇主",
  FREELANCER: "威客"
};

export const USER_STATUS_LABELS = {
  ENABLED: "启用",
  DISABLED: "禁用"
};

export const TASK_STATUS_LABELS = {
  OPEN: "待承接",
  IN_PROGRESS: "进行中",
  DELIVERED: "待确认",
  COMPLETED: "已完成",
  CLOSED: "已关闭"
};

export const DELIVERY_STATUS_LABELS = {
  NOT_DELIVERED: "未交付",
  DELIVERED: "已交付",
  CONFIRMED: "已确认"
};

export const PAYMENT_STATUS_LABELS = {
  PENDING: "待支付",
  PAID: "已支付",
  REFUND_PENDING: "退款中",
  REFUNDED: "已退款",
  FAILED: "支付失败"
};

export const STATUS_TAG_TYPES = {
  OPEN: "info",
  IN_PROGRESS: "warning",
  DELIVERED: "warning",
  COMPLETED: "success",
  CLOSED: "danger",
  NOT_DELIVERED: "info",
  CONFIRMED: "success",
  ENABLED: "success",
  DISABLED: "danger",
  PENDING: "warning",
  PAID: "success",
  REFUND_PENDING: "warning",
  REFUNDED: "info",
  FAILED: "danger"
};

export function labelOf(map, value) {
  return map[value] || value || "-";
}
