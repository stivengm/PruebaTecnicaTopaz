import type {
  CreateSupportOrderRequest,
  FieldError,
  OrderStatus,
  PageResponse,
  ProblemDetail,
  SupportOrderDetail,
  SupportOrderSummary,
} from '../types/supportOrder';

const BASE_URL = `${import.meta.env.VITE_API_BASE_URL ?? ''}/api/support-orders`;

const MESSAGES_BY_CODE: Record<string, string> = {
  ERROR_VALIDATION: 'Revisa los campos del formulario.',
  MALFORMED_REQUEST: 'La solicitud no tiene un formato válido.',
  ORDER_NOT_FOUND: 'La orden no existe.',
  DUPLICATE_ACTIVE_ORDER: 'Ya existe una orden activa con esa referencia.',
  INVALID_STATUS_TRANSITION: 'El cambio de estado no está permitido desde el estado actual.',
  CONCURRENT_MODIFICATION: 'Otra persona modificó la orden. Recarga e inténtalo de nuevo.',
  ERR_INTERNAL: 'Error interno del servidor. Inténtalo más tarde.',
};

export class ApiError extends Error {
  readonly status: number;
  readonly code?: string;
  readonly fieldErrors: FieldError[];

  constructor(
    status: number, 
    problem: ProblemDetail | null
  ) {
    super(
      ( problem?.code && MESSAGES_BY_CODE[ problem.code ] ) ??
        problem?.detail ??
        problem?.title ??
        `Error HTTP ${ status }`,
    );
    this.name = 'ApiError';
    this.status = status;
    this.code = problem?.code;
    this.fieldErrors = problem?.errors ?? [];
  }
}

async function request<T>(
  path: string, 
  init?: RequestInit
): Promise<T> {
  let response: Response;
  try {
    response = await fetch(`${BASE_URL}${path}`, {
      ...init,
      headers: { Accept: 'application/json', 'Content-Type': 'application/json', ...init?.headers },
    });
  } catch {
    throw new ApiError(0, { detail: 'No fue posible conectar con el servidor.' });
  }

  if (!response.ok) {
    let err: ProblemDetail | null = null;
    try {
      err = (await response.json()) as ProblemDetail;
    } catch {
      throw console.log('Ha ocurrido un error.');
    }
    throw new ApiError(response.status, err);
  }
  return (await response.json()) as T;
}

export const supportOrdersApi = {
  list(
    params: { 
      status?: OrderStatus; 
      page?: number; 
      size?: number 
    } = {}
  ) {
    const query = new URLSearchParams();
    if (params.status) query.set('status', params.status);
    query.set('page', String(params.page ?? 0));
    query.set('size', String(params.size ?? 10));
    return request<PageResponse<SupportOrderSummary>>(`?${query.toString()}`);
  },

  get(id: number) {
    return request<SupportOrderDetail>(`/${id}`);
  },

  create(body: CreateSupportOrderRequest) {
    return request<SupportOrderDetail>('', { method: 'POST', body: JSON.stringify(body) });
  },

  changeStatus(
    id: number, 
    status: OrderStatus
  ) {
    return request<SupportOrderDetail>(`/${id}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ status }),
    });
  },
};
