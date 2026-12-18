import { useEffect, useRef } from 'react';
import { CreateOrderForm } from './components/CreateOrderForm';
import { OrderDetail } from './components/OrderDetail';
import { OrderList } from './components/OrderList';
import { useOrderDetail, useOrderList } from './hooks/useSupportOrders';
import type { SupportOrderDetail } from './types/supportOrder';

export default function App() {
  const list = useOrderList();
  const detail = useOrderDetail();
  const detailRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (detail.selectedId !== null && window.matchMedia('(max-width: 899px)').matches) {
      detailRef.current?.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }
  }, [detail.selectedId]);

  const handleCreated = (order: SupportOrderDetail) => {
    detail.show(order);
    void list.reload();
  };

  const handleUpdated = (order: SupportOrderDetail) => {
    detail.setOrder(order);
    void list.reload();
  };

  return (
    <div className="app">
      <header className="app-header">
        <div>
          <h1>Órdenes de soporte</h1>
          <p className="muted">Consola de operaciones · incidencias reportadas desde la app móvil</p>
        </div>
      </header>

      <main className="layout">
        <div className="column">
          <CreateOrderForm onCreated={handleCreated} />
          <OrderList
            data={list.data}
            loading={list.loading}
            error={list.error}
            statusFilter={list.statusFilter}
            selectedId={detail.selectedId}
            onStatusFilterChange={list.changeFilter}
            onPageChange={list.setPage}
            onSelect={detail.select}
            onRetry={() => void list.reload()}
          />
        </div>
        <div className="column column-detail" ref={detailRef}>
          <OrderDetail
            order={detail.order}
            loading={detail.loading}
            error={detail.error}
            onUpdated={handleUpdated}
            onClose={() => detail.select(null)}
          />
        </div>
      </main>
    </div>
  );
}
