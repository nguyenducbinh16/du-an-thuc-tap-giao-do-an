export interface OrderItemVM {
  id: number | string;
  productName: string;
  quantity: number;
  unitPrice: number;
  subtotal: number;
  note?: string;
}

export interface OrderVM {
  id: number;
  orderCode: string;
  customerName: string;
  customerPhone?: string;
  deliveryAddress?: string;
  note?: string;
  status: string;
  paymentMethod?: string;
  paymentStatus?: string;
  totalAmount: number;
  deliveryFee?: number;
  createdAt?: string;
  items: OrderItemVM[];
}

export interface NotificationVM {
  id: number;
  title: string;
  message: string;
  type: string;
  isRead: boolean;
  createdAt?: string;
}

export interface ReviewVM {
  id: number;
  reviewType: 'RESTAURANT' | 'PRODUCT';
  authorName: string;
  rating: number;
  comment: string;
  productName?: string;
  reply?: string;
  status?: string;
  createdAt?: string;
}

type UnknownRecord = Record<string, unknown>;

const ORDER_BASE_URL =
  (import.meta.env.VITE_ORDER_API_URL as string | undefined)?.replace(/\/$/, '') ||
  '';

const INTERACTION_BASE_URL =
  (import.meta.env.VITE_INTERACTION_API_URL as string | undefined)?.replace(/\/$/, '') ||
  '';

export const ENDPOINTS = {
  listOrders: (restaurantId?: number) =>
    `/api/v1/restaurants/${restaurantId ?? 1}/orders`,
  updateOrderStatus: (orderId: number) => `/api/v1/orders/${orderId}/status`,

  listNotifications: () => '/api/v1/notifications/me',
  markNotificationRead: (id: number) => `/api/v1/notifications/${id}/read`,
  markAllNotificationsRead: () => '/api/v1/notifications/read-all',

  listReviews: (restaurantId?: number) =>
    restaurantId ? `/api/v1/reviews/restaurants/${restaurantId}` : '/api/v1/reviews/restaurants/1',
  replyReview: (id: number) => `/api/v1/reviews/${id}/reply`,
  reportReview: (id: number) => `/api/v1/reviews/${id}/report`,
};

function readTokenFromStorage(): string | null {
  const directKeys = ['ff_jwt_token', 'accessToken', 'token', 'jwt', 'authToken', 'access_token'];
  for (const key of directKeys) {
    const val = localStorage.getItem(key);
    if (val && val.trim()) return val.trim().replace(/^Bearer\s+/i, '');
  }
  const objectKeys = ['auth', 'user', 'session'];
  for (const key of objectKeys) {
    const raw = localStorage.getItem(key);
    if (!raw) continue;
    try {
      const parsed = JSON.parse(raw) as UnknownRecord;
      const candidate = parsed.accessToken ?? parsed.token ?? parsed.jwt;
      if (typeof candidate === 'string' && candidate.trim()) {
        return candidate.trim().replace(/^Bearer\s+/i, '');
      }
    } catch {
      // bo qua JSON loi
    }
  }
  return null;
}

async function requestJson<T>(
  baseUrl: string,
  path: string,
  options: RequestInit = {},
  explicitToken?: string | null
): Promise<T> {
  const token = explicitToken ?? readTokenFromStorage();
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    ...(options.headers as Record<string, string> | undefined),
  };
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  const response = await fetch(`${baseUrl}${path}`, {
    ...options,
    headers,
  });

  if (!response.ok) {
    let detail = `${response.status} ${response.statusText}`;
    try {
      const errBody = (await response.json()) as UnknownRecord;
      const msg = errBody.message ?? errBody.error ?? errBody.detail;
      if (typeof msg === 'string' && msg.trim()) detail = msg;
    } catch {
      // khong co JSON loi
    }
    throw new Error(`[${baseUrl}${path}] ${detail}`);
  }

  if (response.status === 204) {
    return undefined as T;
  }

  const text = await response.text();
  if (!text.trim()) return undefined as T;
  return JSON.parse(text) as T;
}

function unwrapArray(payload: unknown): UnknownRecord[] {
  if (Array.isArray(payload)) return payload as UnknownRecord[];
  if (payload && typeof payload === 'object') {
    const rec = payload as UnknownRecord;
    if (Array.isArray(rec.content)) return rec.content as UnknownRecord[];
    if (Array.isArray(rec.data)) return rec.data as UnknownRecord[];
    if (rec.data && typeof rec.data === 'object') {
      const nested = rec.data as UnknownRecord;
      if (Array.isArray(nested.content)) return nested.content as UnknownRecord[];
      if (Array.isArray(nested.items)) return nested.items as UnknownRecord[];
    }
    if (Array.isArray(rec.items)) return rec.items as UnknownRecord[];
  }
  return [];
}

function asString(v: unknown, fallback = ''): string {
  return typeof v === 'string' ? v : v != null ? String(v) : fallback;
}

function asNumber(v: unknown, fallback = 0): number {
  const n = typeof v === 'number' ? v : Number(v);
  return Number.isFinite(n) ? n : fallback;
}

function mapOrder(raw: UnknownRecord): OrderVM {
  const rawItems = Array.isArray(raw.items)
    ? raw.items
    : Array.isArray(raw.orderItems)
      ? raw.orderItems
      : [];

  const items: OrderItemVM[] = rawItems.map((item, idx) => {
    const r = (item ?? {}) as UnknownRecord;
    const qty = asNumber(r.quantity, 1);
    const unit = asNumber(r.unitPrice ?? r.price, 0);
    return {
      id: (r.id as number | string | undefined) ?? idx,
      productName: asString(r.productName ?? r.name, `Món #${idx + 1}`),
      quantity: qty,
      unitPrice: unit,
      subtotal: asNumber(r.subtotal ?? r.lineTotal, qty * unit),
      note: typeof r.note === 'string' ? r.note : undefined,
    };
  });

  const id = asNumber(raw.id, 0);
  return {
    id,
    orderCode: asString(raw.orderCode ?? raw.code, `#${id}`),
    customerName: asString(raw.customerName ?? raw.recipientName, raw.userId ? `Khách #${raw.userId}` : 'Khách lẻ'),
    customerPhone: typeof raw.customerPhone === 'string'
      ? raw.customerPhone
      : typeof raw.phone === 'string'
        ? raw.phone
        : undefined,
    deliveryAddress: typeof raw.deliveryAddress === 'string'
      ? raw.deliveryAddress
      : typeof raw.address === 'string'
        ? raw.address
        : undefined,
    note: typeof raw.note === 'string' ? raw.note : undefined,
    status: asString(raw.status, 'PENDING').toUpperCase(),
    paymentMethod: typeof raw.paymentMethod === 'string' ? raw.paymentMethod : undefined,
    paymentStatus: typeof raw.paymentStatus === 'string' ? raw.paymentStatus : undefined,
    totalAmount: asNumber(raw.totalAmount ?? raw.totalPrice ?? raw.finalAmount, 0),
    deliveryFee: raw.deliveryFee != null ? asNumber(raw.deliveryFee, 0) : undefined,
    createdAt: typeof raw.createdAt === 'string' ? raw.createdAt : undefined,
    items,
  };
}

function mapNotification(raw: UnknownRecord): NotificationVM {
  return {
    id: asNumber(raw.id, 0),
    title: asString(raw.title ?? raw.subject, 'Thông báo'),
    message: asString(raw.message ?? raw.content ?? raw.body, ''),
    type: asString(raw.type ?? raw.eventType, 'SYSTEM').toUpperCase(),
    isRead: Boolean(raw.isRead ?? raw.read),
    createdAt: typeof raw.createdAt === 'string' ? raw.createdAt : undefined,
  };
}

function mapReview(raw: UnknownRecord): ReviewVM {
  return {
    id: asNumber(raw.id, 0),
    reviewType: asString(raw.targetType, 'RESTAURANT').toUpperCase() === 'PRODUCT' ? 'PRODUCT' : 'RESTAURANT',
    authorName: asString(raw.userName ?? raw.customerName, raw.userId ? `Khách #${raw.userId}` : 'Khách hàng'),
    rating: Math.max(1, Math.min(5, asNumber(raw.rating, 5))),
    comment: asString(raw.comment ?? raw.content, ''),
    productName: typeof raw.productName === 'string' ? raw.productName : undefined,
    reply: typeof raw.reply === 'string'
      ? raw.reply
      : typeof raw.restaurantReply === 'string'
        ? raw.restaurantReply
        : undefined,
    status: typeof raw.status === 'string' ? raw.status : undefined,
    createdAt: typeof raw.createdAt === 'string' ? raw.createdAt : undefined,
  };
}

export async function fetchRestaurantOrders(
  restaurantId?: number,
  token?: string | null
): Promise<OrderVM[]> {
  const data = await requestJson<unknown>(
    ORDER_BASE_URL,
    ENDPOINTS.listOrders(restaurantId),
    { method: 'GET' },
    token
  );
  return unwrapArray(data).map(mapOrder);
}

export async function updateOrderStatus(
  orderId: number,
  status: string,
  note?: string,
  token?: string | null
): Promise<void> {
  if (status === 'CANCELLED') {
    await requestJson<unknown>(
      ORDER_BASE_URL,
      `/api/v1/orders/${orderId}/cancel`,
      {
        method: 'POST',
        body: JSON.stringify(note ? { reason: note } : {}),
      },
      token
    );
    return;
  }
  await requestJson<unknown>(
    ORDER_BASE_URL,
    ENDPOINTS.updateOrderStatus(orderId),
    {
      method: 'PATCH',
      body: JSON.stringify(note ? { status, reason: note } : { status }),
    },
    token
  );
}

export async function fetchMyNotifications(token?: string | null): Promise<NotificationVM[]> {
  const data = await requestJson<unknown>(
    INTERACTION_BASE_URL,
    ENDPOINTS.listNotifications(),
    { method: 'GET' },
    token
  );
  return unwrapArray(data).map(mapNotification);
}

export async function markNotificationRead(id: number, token?: string | null): Promise<void> {
  await requestJson<unknown>(
    INTERACTION_BASE_URL,
    ENDPOINTS.markNotificationRead(id),
    { method: 'PATCH' },
    token
  );
}

export async function markAllNotificationsRead(token?: string | null): Promise<void> {
  await requestJson<unknown>(
    INTERACTION_BASE_URL,
    ENDPOINTS.markAllNotificationsRead(),
    { method: 'PATCH' },
    token
  );
}

export async function fetchRestaurantReviews(
  restaurantId?: number,
  token?: string | null
): Promise<ReviewVM[]> {
  const data = await requestJson<unknown>(
    INTERACTION_BASE_URL,
    ENDPOINTS.listReviews(restaurantId),
    { method: 'GET' },
    token
  );
  return unwrapArray(data).map(mapReview);
}

export async function replyToReview(
  reviewId: number,
  reply: string,
  token?: string | null
): Promise<void> {
  await requestJson<unknown>(
    INTERACTION_BASE_URL,
    ENDPOINTS.replyReview(reviewId),
    {
      method: 'POST',
      body: JSON.stringify({ reply }),
    },
    token
  );
}

export async function reportReview(
  reviewId: number,
  reason: string,
  token?: string | null
): Promise<void> {
  await requestJson<unknown>(
    INTERACTION_BASE_URL,
    ENDPOINTS.reportReview(reviewId),
    {
      method: 'POST',
      body: JSON.stringify({ reason }),
    },
    token
  );
}

export function formatVnd(amount: number): string {
  return new Intl.NumberFormat('vi-VN', {
    style: 'currency',
    currency: 'VND',
    maximumFractionDigits: 0,
  }).format(amount || 0);
}

export function formatDateTime(iso?: string): string {
  if (!iso) return '—';
  const d = new Date(iso);
  if (Number.isNaN(d.getTime())) return iso;
  return d.toLocaleString('vi-VN', {
    hour: '2-digit',
    minute: '2-digit',
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
  });
}