import { useState } from 'react';
import { 
  ApiError, 
  supportOrdersApi 
} from '../api/supportOrdersApi';
import {
  CATEGORY_LABELS,
  CHANNEL_LABELS,
  STATUS_LABELS,
  TRANSITION_ACTION_LABELS,
  type OrderStatus,
  type SupportOrderDetail,
} from '../types/supportOrder';
import { 
  PriorityBadge, 
  StatusBadge, 
  formatDate
} from './Badges';
import { 
  Notice, 
  type NoticeMessage 
} from './Notice';

interface Props {
  order: SupportOrderDetail | null;
  loading: boolean;
  error: string | null;
  onUpdated: (order: SupportOrderDetail) => void;
  onClose: () => void;
}

export function OrderDetail({ order, loading, error, onUpdated, onClose }: Props) {
  const [pending, setPending] = useState<OrderStatus | null>(null);
  const [notice, setNotice] = useState<NoticeMessage | null>(null);

  const changeStatus = async (target: OrderStatus) => {
    if (!order) return;
    if (target === 'CANCELLED' && !window.confirm(`¿Desea cancelar la orden Nro. ${order.id}? Esta acción no se puede revertir.`)) return;
    setPending(target);
    setNotice(null);
    try {
      const updated = await supportOrdersApi.changeStatus(order.id, target);
      setNotice({ kind: 'success', text: `Estado actualizado a "${STATUS_LABELS[updated.status]}".` });
      onUpdated(updated);
    } catch (err) {
      setNotice({ kind: 'error', text: err instanceof ApiError ? err.message : 'Ha ocurrido un error al actualizar el estado.' });
    } finally {
      setPending(null);
    }
  };

  return (
    <section className="panel detail" aria-busy={loading}>
      <header className="panel-header">
        <h2 id="detail-title">{order ? `Orden #${order.id}` : 'Detalle'}</h2>
        {order && (
          <button type="button" className="btn btn-small btn-ghost" onClick={onClose}>
            Cerrar
          </button>
        )}
      </header>

      {loading && <p className="muted">Cargando detalle…</p>}
      {error && !loading && <Notice notice={{ kind: 'error', text: error }} />}
      {!order && !loading && !error && <p className="empty">Selecciona una orden para ver su detalle.</p>}

      {order && !loading && (
        <>
          <div className="detail-badges">
            <StatusBadge status={order.status} />
            <PriorityBadge priority={order.priority} />
            {!order.active && <span className="badge badge-final">Estado final</span>}
          </div>

          <dl className="detail-grid">
            <dt>Referencia externa</dt>
            <dd>{ order.externalReference }</dd>
            <dt>Cliente</dt>
            <dd>{ order.customerId} </dd>
            <dt>Categoría</dt>
            <dd>{CATEGORY_LABELS[order.category]}</dd>
            <dt>Canal</dt>
            <dd>{CHANNEL_LABELS[order.channel]}</dd>
            <dt>Creada</dt>
            <dd>{formatDate(order.createdAt)}</dd>
            <dt>Actualizada</dt>
            <dd>{formatDate(order.updatedAt)}</dd>
          </dl>

          <h3>Descripción</h3>
          <p className="description">{order.description}</p>

          <h3>Acciones</h3>
          {order.allowedTransitions.length === 0 ? (
            <p className="muted">La orden está en un estado final y no admite más cambios.</p>
          ) : (
            <div className="actions">
              {order.allowedTransitions.map((target) => (
                <button
                  key={target}
                  type="button"
                  className={`btn ${target === 'CANCELLED' ? 'btn-danger' : 'btn-primary'}`}
                  disabled={pending !== null}
                  onClick={() => changeStatus(target)}
                >
                  {pending === target ? 'Actualizando…' : TRANSITION_ACTION_LABELS[target]}
                </button>
              ))}
            </div>
          )}
          <Notice notice={notice} onClose={() => setNotice(null)} />

          <h3>Historial</h3>
          <ol className="history">
            {order.statusHistory.map((change, i) => (
              <li key={i}>
                <span>
                  {change.from ? `${STATUS_LABELS[change.from]} → ` : 'Creada · '}
                  <strong>{STATUS_LABELS[change.to]}</strong>
                </span>
                <time className="muted" dateTime={change.changedAt}>
                  {formatDate(change.changedAt)}
                </time>
              </li>
            ))}
          </ol>
        </>
      )}
    </section>
  );
}
