import { useCallback, useEffect, useRef, useState } from 'react';
import { ApiError, supportOrdersApi } from '../api/supportOrdersApi';
import type { OrderStatus, PageResponse, SupportOrderDetail, SupportOrderSummary } from '../types/supportOrder';

const PAGE_SIZE = 10;

function messageOf(err: unknown, fallback: string): string {
  return err instanceof ApiError ? err.message : fallback;
}

export function useOrderList() {
  const [ statusFilter, setStatusFilter ] = useState<OrderStatus | ''>('');
  const [ page, setPage ] = useState(0);
  const [ data, setData ] = useState<PageResponse<SupportOrderSummary> | null>(null);
  const [ loading, setLoading ] = useState(false);
  const [ error, setError ] = useState<string | null>(null);
  const requestSeq = useRef(0);

  const load = useCallback(async () => {
    const seq = ++ requestSeq.current;
    setLoading(true);
    setError(null);
    try {
      const result = await supportOrdersApi.list({ status: statusFilter || undefined, page, size: PAGE_SIZE });
      if (seq === requestSeq.current) setData(result);
    } catch (err) {
      if (seq === requestSeq.current) setError(messageOf(err, 'No se pudo cargar el listado.'));
    } finally {
      if (seq === requestSeq.current) setLoading(false);
    }
  }, [statusFilter, page]);

  useEffect(() => {
    void load();
  }, [load]);

  const changeFilter = (status: OrderStatus | '') => {
    setStatusFilter(status);
    setPage(0);
  };

  return { data, loading, error, statusFilter, changeFilter, setPage, reload: load };
}

export function useOrderDetail() {
  const [selectedId, setSelectedId] = useState<number | null>(null);
  const [order, setOrder] = useState<SupportOrderDetail | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (selectedId === null) {
      setOrder(null);
      setError(null);
      return;
    }
    let cancelled = false;
    setLoading(true);
    setError(null);
    supportOrdersApi
      .get(selectedId)
      .then((o) => !cancelled && setOrder(o))
      .catch((err) => {
        if (!cancelled) {
          setOrder(null);
          setError(messageOf(err, 'No se pudo cargar la orden.'));
        }
      })
      .finally(() => !cancelled && setLoading(false));
    return () => {
      cancelled = true;
    };
  }, [selectedId]);

  const show = (detail: SupportOrderDetail) => {
    setOrder(detail);
    setSelectedId(detail.id);
  };

  return { selectedId, select: setSelectedId, order, setOrder, show, loading, error };
}
