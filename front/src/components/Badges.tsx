import { PRIORITY_LABELS, STATUS_LABELS, type OrderStatus, type Priority } from '../types/supportOrder';

export function StatusBadge({ status }: { status: OrderStatus }) {
  return <span className={`badge badge-status-${status.toLowerCase()}`}>{STATUS_LABELS[status]}</span>;
}

export function PriorityBadge({ priority }: { priority: Priority }) {
  return <span className={`badge badge-priority-${priority.toLowerCase()}`}>{PRIORITY_LABELS[priority]}</span>;
}

const dateFormatter = new Intl.DateTimeFormat('es-CO', { dateStyle: 'medium', timeStyle: 'short' });

export function formatDate(iso: string): string {
  return dateFormatter.format(new Date(iso));
}
