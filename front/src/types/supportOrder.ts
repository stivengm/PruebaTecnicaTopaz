export const ORDER_STATUSES = ['OPEN', 'IN_PROGRESS', 'RESOLVED', 'CANCELLED'] as const;
export const PRIORITIES = ['LOW', 'MEDIUM', 'HIGH'] as const;
export const CATEGORIES = ['PAYMENT', 'ACCOUNT', 'TECHNICAL', 'DELIVERY', 'OTHER'] as const;
export const CHANNELS = ['MOBILE_APP', 'WEB', 'CALL_CENTER', 'EMAIL'] as const;

export type OrderStatus = (typeof ORDER_STATUSES)[number];
export type Priority = (typeof PRIORITIES)[number];
export type Category = (typeof CATEGORIES)[number];
export type Channel = (typeof CHANNELS)[number];

export interface SupportOrderSummary {
  id: number;
  externalReference: string;
  category: Category;
  priority: Priority;
  status: OrderStatus;
  createdAt: string;
}

export interface StatusChange {
  from: OrderStatus | null;
  to: OrderStatus;
  changedAt: string;
}

export interface SupportOrderDetail extends SupportOrderSummary {
  customerId: string;
  description: string;
  channel: Channel;
  active: boolean;
  allowedTransitions: OrderStatus[];
  updatedAt: string;
  statusHistory: StatusChange[];
}

export interface CreateSupportOrderRequest {
  externalReference: string;
  customerId: string;
  category: Category;
  description: string;
  channel: Channel;
  priority: Priority;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface FieldError {
  field: string;
  message: string;
}

export interface ProblemDetail {
  title?: string;
  status?: number;
  detail?: string;
  code?: string;
  errors?: FieldError[];
  allowedTransitions?: OrderStatus[];
}

export const STATUS_LABELS: Record<OrderStatus, string> = {
  OPEN: 'Abierta',
  IN_PROGRESS: 'En progreso',
  RESOLVED: 'Resuelta',
  CANCELLED: 'Cancelada',
};

export const PRIORITY_LABELS: Record<Priority, string> = {
  LOW: 'Baja',
  MEDIUM: 'Media',
  HIGH: 'Alta',
};

export const CATEGORY_LABELS: Record<Category, string> = {
  PAYMENT: 'Pagos',
  ACCOUNT: 'Cuenta',
  TECHNICAL: 'Técnico',
  DELIVERY: 'Entrega',
  OTHER: 'Otro',
};

export const CHANNEL_LABELS: Record<Channel, string> = {
  MOBILE_APP: 'App móvil',
  WEB: 'Web',
  CALL_CENTER: 'Call center',
  EMAIL: 'Email',
};

export const TRANSITION_ACTION_LABELS: Record<OrderStatus, string> = {
  OPEN: 'Reabrir',
  IN_PROGRESS: 'Iniciar atención',
  RESOLVED: 'Marcar resuelta',
  CANCELLED: 'Cancelar orden',
};
