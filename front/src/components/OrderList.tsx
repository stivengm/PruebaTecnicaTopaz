import { 
  CATEGORY_LABELS, 
  ORDER_STATUSES, 
  STATUS_LABELS, 
  type OrderStatus, 
  type PageResponse, 
  type SupportOrderSummary 
} from '../types/supportOrder';
import { 
  PriorityBadge, 
  StatusBadge, 
  formatDate 
} from './Badges';

interface Props {
  data: PageResponse<SupportOrderSummary> | null;
  loading: boolean;
  error: string | null;
  statusFilter: OrderStatus | '';
  selectedId: number | null;
  onStatusFilterChange: (status: OrderStatus | '') => void;
  onPageChange: (page: number) => void;
  onSelect: (id: number) => void;
  onRetry: () => void;
}

export function OrderList({
  data,
  loading,
  error,
  statusFilter,
  selectedId,
  onStatusFilterChange,
  onPageChange,
  onSelect,
  onRetry,
}: Props) {
  return (
    <section className="panel">
      <header className="panel-header">
        <h2 id="list-title">Órdenes</h2>
        <label className="filter">
          <span>Estado</span>
          <select value={statusFilter} onChange={(e) => onStatusFilterChange(e.target.value as OrderStatus | '')}>
            <option value="">Todos</option>
            {ORDER_STATUSES.map((s) => (
              <option key={s} value={s}>
                {STATUS_LABELS[s]}
              </option>
            ))}
          </select>
        </label>
      </header>

      {error && (
        <div className="notice notice-error" role="alert">
          <span>{error}</span>
          <button type="button" className="btn btn-small" onClick={onRetry}>
            Reintentar
          </button>
        </div>
      )}

      {loading && !data && <p className="muted">Cargando órdenes…</p>}

      {data && data.content.length === 0 && !loading && (
        <p className="empty">No hay órdenes{statusFilter ? ` en estado "${STATUS_LABELS[statusFilter]}"` : ''}.</p>
      )}

      {data && data.content.length > 0 && (
        <div className={loading ? 'is-loading' : undefined} aria-busy={loading}>
          <ul className="order-list">
            {data.content.map((order) => (
              <li key={order.id}>
                <button
                  type="button"
                  className={`order-row${order.id === selectedId ? ' is-selected' : ''}`}
                  onClick={() => onSelect(order.id)}
                  aria-current={order.id === selectedId ? 'true' : undefined}
                >
                  <span className="order-row-main">
                    <strong>{order.externalReference}</strong>
                    <span className="muted">
                      #{order.id} · {CATEGORY_LABELS[order.category]}
                    </span>
                  </span>
                  <span className="order-row-meta">
                    <StatusBadge status={order.status} />
                    <PriorityBadge priority={order.priority} />
                    <time className="muted" dateTime={order.createdAt}>
                      {formatDate(order.createdAt)}
                    </time>
                  </span>
                </button>
              </li>
            ))}
          </ul>

          {data.totalPages > 1 && (
            <nav className="pagination">
              <button
                type="button"
                className="btn btn-small"
                disabled={data.page === 0 || loading}
                onClick={() => onPageChange(data.page - 1)}
              >
                Anterior
              </button>
              <span className="muted">
                Página {data.page + 1} de {data.totalPages} · {data.totalElements} órdenes
              </span>
              <button
                type="button"
                className="btn btn-small"
                disabled={data.page + 1 >= data.totalPages || loading}
                onClick={() => onPageChange(data.page + 1)}
              >
                Siguiente
              </button>
            </nav>
          )}
        </div>
      )}
    </section>
  );
}
