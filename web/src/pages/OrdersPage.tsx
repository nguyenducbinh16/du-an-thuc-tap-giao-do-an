import { useCallback, useEffect, useMemo, useState } from 'react';
import {
  fetchRestaurantOrders,
  formatDateTime,
  formatVnd,
  updateOrderStatus,
  type OrderVM,
} from '../services/restaurantPortalApi';
import '../styles/restaurant-portal.css';

interface OrdersPageProps {
  restaurantId?: number;
  token?: string | null;
}

const STATUS_META: Record<string, { label: string; tone: string }> = {
  PENDING: { label: 'Chờ xác nhận', tone: 'amber' },
  CONFIRMED: { label: 'Đã xác nhận', tone: 'blue' },
  PREPARING: { label: 'Đang chế biến', tone: 'indigo' },
  READY: { label: 'Sẵn sàng giao', tone: 'emerald' },
  READY_FOR_PICKUP: { label: 'Chờ tài xế lấy', tone: 'emerald' },
  DELIVERING: { label: 'Đang giao', tone: 'blue' },
  COMPLETED: { label: 'Hoàn tất', tone: 'emerald' },
  DELIVERED: { label: 'Đã giao', tone: 'emerald' },
  CANCELLED: { label: 'Đã hủy', tone: 'red' },
};

const NEXT_ACTION: Record<string, { status: string; label: string } | undefined> = {
  PENDING: { status: 'CONFIRMED', label: 'Xác nhận đơn' },
  CONFIRMED: { status: 'PREPARING', label: 'Bắt đầu làm' },
  PREPARING: { status: 'READY', label: 'Sẵn sàng giao' },
};

const FILTER_TABS = [
  { key: 'ALL', label: 'Tất cả' },
  { key: 'PENDING', label: 'Chờ xác nhận' },
  { key: 'CONFIRMED', label: 'Đã xác nhận' },
  { key: 'PREPARING', label: 'Đang làm' },
  { key: 'READY', label: 'Sẵn sàng' },
  { key: 'DELIVERING', label: 'Đang giao' },
  { key: 'COMPLETED', label: 'Hoàn tất' },
  { key: 'CANCELLED', label: 'Đã hủy' },
];

export function OrdersPage({ restaurantId, token }: OrdersPageProps) {
  const [orders, setOrders] = useState<OrderVM[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [keyword, setKeyword] = useState('');
  const [selected, setSelected] = useState<OrderVM | null>(null);
  const [busyId, setBusyId] = useState<number | null>(null);
  const [cancelReason, setCancelReason] = useState('');
  const [showCancelForm, setShowCancelForm] = useState(false);

  const loadOrders = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const list = await fetchRestaurantOrders(restaurantId, token);
      list.sort((a, b) => (b.createdAt ?? '').localeCompare(a.createdAt ?? '') || b.id - a.id);
      setOrders(list);
      setSelected((prev) => (prev ? list.find((o) => o.id === prev.id) ?? null : null));
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không tải được danh sách đơn hàng');
    } finally {
      setLoading(false);
    }
  }, [restaurantId, token]);

  useEffect(() => {
    void loadOrders();
  }, [loadOrders]);

  const counts = useMemo(() => {
    const map: Record<string, number> = { ALL: orders.length };
    for (const o of orders) {
      const key = o.status === 'READY_FOR_PICKUP' ? 'READY' : o.status === 'DELIVERED' ? 'COMPLETED' : o.status;
      map[key] = (map[key] ?? 0) + 1;
    }
    return map;
  }, [orders]);

  const stats = useMemo(() => {
    const pending = orders.filter((o) => o.status === 'PENDING').length;
    const processing = orders.filter((o) =>
      ['CONFIRMED', 'PREPARING', 'READY', 'READY_FOR_PICKUP', 'DELIVERING'].includes(o.status)
    ).length;
    const revenue = orders
      .filter((o) => ['COMPLETED', 'DELIVERED'].includes(o.status))
      .reduce((sum, o) => sum + o.totalAmount, 0);
    return { total: orders.length, pending, processing, revenue };
  }, [orders]);

  const filtered = useMemo(() => {
    const q = keyword.trim().toLowerCase();
    return orders.filter((o) => {
      const norm = o.status === 'READY_FOR_PICKUP' ? 'READY' : o.status === 'DELIVERED' ? 'COMPLETED' : o.status;
      if (statusFilter !== 'ALL' && norm !== statusFilter) return false;
      if (!q) return true;
      return (
        o.orderCode.toLowerCase().includes(q) ||
        o.customerName.toLowerCase().includes(q) ||
        (o.customerPhone ?? '').toLowerCase().includes(q)
      );
    });
  }, [orders, statusFilter, keyword]);

  async function handleStatusChange(order: OrderVM, nextStatus: string, note?: string) {
    setBusyId(order.id);
    setError(null);
    setNotice(null);
    try {
      await updateOrderStatus(order.id, nextStatus, note, token);
      setNotice(`Đã cập nhật đơn ${order.orderCode} sang ${STATUS_META[nextStatus]?.label ?? nextStatus}.`);
      setShowCancelForm(false);
      setCancelReason('');
      await loadOrders();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Cập nhật trạng thái thất bại');
    } finally {
      setBusyId(null);
    }
  }

  return (
    <div className="rp-page">
      <div className="rp-header">
        <div>
          <h1 className="rp-title">Quản lý đơn hàng</h1>
          <p className="rp-subtitle">Tiếp nhận, chế biến và theo dõi trạng thái thanh toán theo thời gian thực.</p>
        </div>
        <div className="rp-actions">
          <button type="button" className="rp-btn" onClick={() => void loadOrders()} disabled={loading}>
            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <path d="M21 12a9 9 0 1 1-2.64-6.36" />
              <polyline points="21 3 21 9 15 9" />
            </svg>
            Làm mới
          </button>
        </div>
      </div>

      {error && (
        <div className="rp-banner error">
          <span>{error}</span>
          <button type="button" className="rp-btn rp-btn-sm" onClick={() => setError(null)}>Đóng</button>
        </div>
      )}

      {notice && (
        <div className="rp-banner success">
          <span>{notice}</span>
          <button type="button" className="rp-btn rp-btn-sm" onClick={() => setNotice(null)}>Đóng</button>
        </div>
      )}

      <div className="rp-kpi-grid">
        <div className="rp-kpi-card">
          <div>
            <div className="rp-kpi-label">Tổng số đơn</div>
            <div className="rp-kpi-value">{stats.total}</div>
          </div>
          <div className="rp-kpi-icon slate">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <path d="M21 8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16Z" />
              <path d="m3.3 7 8.7 5 8.7-5" />
              <path d="M12 22V12" />
            </svg>
          </div>
        </div>

        <div className="rp-kpi-card">
          <div>
            <div className="rp-kpi-label">Chờ xác nhận</div>
            <div className="rp-kpi-value">{stats.pending}</div>
          </div>
          <div className="rp-kpi-icon amber">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <circle cx="12" cy="12" r="10" />
              <polyline points="12 6 12 12 16 14" />
            </svg>
          </div>
        </div>

        <div className="rp-kpi-card">
          <div>
            <div className="rp-kpi-label">Đang xử lý / giao</div>
            <div className="rp-kpi-value">{stats.processing}</div>
          </div>
          <div className="rp-kpi-icon blue">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <path d="M14 18V6a2 2 0 0 0-2-2H4a2 2 0 0 0-2 2v11a1 1 0 0 0 1 1h2" />
              <path d="M15 18H9" />
              <path d="M19 18h2a1 1 0 0 0 1-1v-3.65a1 1 0 0 0-.22-.624l-3.48-4.35A1 1 0 0 0 17.52 8H14" />
              <circle cx="17" cy="18" r="2" />
              <circle cx="7" cy="18" r="2" />
            </svg>
          </div>
        </div>

        <div className="rp-kpi-card">
          <div>
            <div className="rp-kpi-label">Doanh thu hoàn tất</div>
            <div className="rp-kpi-value">{formatVnd(stats.revenue)}</div>
          </div>
          <div className="rp-kpi-icon emerald">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <line x1="12" y1="2" x2="12" y2="22" />
              <path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6" />
            </svg>
          </div>
        </div>
      </div>

      <div className="rp-card">
        <div className="rp-toolbar">
          <div className="rp-pills">
            {FILTER_TABS.map((tab) => (
              <button
                key={tab.key}
                type="button"
                className={`rp-pill ${statusFilter === tab.key ? 'active' : ''}`}
                onClick={() => setStatusFilter(tab.key)}
              >
                {tab.label}
                <span className="rp-pill-count">{counts[tab.key] ?? 0}</span>
              </button>
            ))}
          </div>

          <div className="rp-search">
            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <circle cx="11" cy="11" r="8" />
              <path d="m21 21-4.3-4.3" />
            </svg>
            <input
              className="rp-input"
              placeholder="Tìm mã đơn, tên hoặc SĐT khách..."
              value={keyword}
              onChange={(e) => setKeyword(e.target.value)}
            />
          </div>
        </div>

        {loading ? (
          <div className="rp-empty">Đang tải danh sách đơn hàng...</div>
        ) : filtered.length === 0 ? (
          <div className="rp-empty">
            <strong>Chưa có đơn hàng phù hợp</strong>
            Thử đổi bộ lọc trạng thái hoặc kiểm tra lại dữ liệu trên order-payment-service (8083).
          </div>
        ) : (
          <div className="rp-table-wrap">
            <table className="rp-table">
              <thead>
                <tr>
                  <th>Mã đơn</th>
                  <th>Khách hàng</th>
                  <th>Món đặt</th>
                  <th>Thanh toán</th>
                  <th>Tổng tiền</th>
                  <th>Trạng thái</th>
                  <th style={{ textAlign: 'right' }}>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {filtered.map((order) => {
                  const meta = STATUS_META[order.status] ?? { label: order.status, tone: 'slate' };
                  const next = NEXT_ACTION[order.status];
                  const itemSummary =
                    order.items.length > 0
                      ? order.items.map((it) => `${it.quantity}× ${it.productName}`).slice(0, 2).join(', ')
                      : 'Xem chi tiết đơn';
                  return (
                    <tr key={order.id}>
                      <td>
                        <div className="rp-order-code">{order.orderCode}</div>
                        <div className="rp-muted">{formatDateTime(order.createdAt)}</div>
                      </td>
                      <td>
                        <div>{order.customerName}</div>
                        {order.customerPhone && <div className="rp-muted">{order.customerPhone}</div>}
                      </td>
                      <td>
                        <div>{itemSummary}</div>
                        {order.items.length > 2 && (
                          <div className="rp-muted">+{order.items.length - 2} món khác</div>
                        )}
                      </td>
                      <td>
                        <div>{order.paymentMethod ?? 'COD'}</div>
                        <div className="rp-muted">{order.paymentStatus ?? '—'}</div>
                      </td>
                      <td className="rp-money">{formatVnd(order.totalAmount)}</td>
                      <td>
                        <span className={`rp-badge ${meta.tone}`}>
                          <span className="rp-badge-dot" />
                          {meta.label}
                        </span>
                      </td>
                      <td style={{ textAlign: 'right', whiteSpace: 'nowrap' }}>
                        <div className="rp-actions" style={{ justifyContent: 'flex-end' }}>
                          {next && (
                            <button
                              type="button"
                              className="rp-btn rp-btn-primary rp-btn-sm"
                              disabled={busyId === order.id}
                              onClick={() => void handleStatusChange(order, next.status)}
                            >
                              {next.label}
                            </button>
                          )}
                          <button
                            type="button"
                            className="rp-btn rp-btn-sm"
                            onClick={() => {
                              setSelected(order);
                              setShowCancelForm(false);
                              setCancelReason('');
                            }}
                          >
                            Chi tiết
                          </button>
                        </div>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {selected && (
        <div
          className="rp-overlay"
          role="dialog"
          aria-modal="true"
          onClick={() => setSelected(null)}
        >
          <div className="rp-drawer" onClick={(e) => e.stopPropagation()}>
            <div className="rp-drawer-header">
              <div>
                <div className="rp-order-code" style={{ fontSize: 17 }}>
                  Đơn hàng {selected.orderCode}
                </div>
                <div className="rp-muted">{formatDateTime(selected.createdAt)}</div>
              </div>
              <button type="button" className="rp-btn rp-btn-sm" onClick={() => setSelected(null)}>
                Đóng
              </button>
            </div>

            <div className="rp-drawer-body">
              <div className="rp-detail-section">
                <h4>Thông tin giao hàng</h4>
                <div className="rp-kv">
                  <span className="rp-muted">Khách hàng</span>
                  <strong>{selected.customerName}</strong>
                </div>
                {selected.customerPhone && (
                  <div className="rp-kv">
                    <span className="rp-muted">Số điện thoại</span>
                    <span>{selected.customerPhone}</span>
                  </div>
                )}
                {selected.deliveryAddress && (
                  <div className="rp-kv">
                    <span className="rp-muted">Địa chỉ</span>
                    <span style={{ textAlign: 'right', maxWidth: '65%' }}>{selected.deliveryAddress}</span>
                  </div>
                )}
                {selected.note && (
                  <div className="rp-kv">
                    <span className="rp-muted">Ghi chú</span>
                    <span style={{ textAlign: 'right', maxWidth: '65%' }}>{selected.note}</span>
                  </div>
                )}
              </div>

              <div className="rp-detail-section">
                <h4>Chi tiết món ({selected.items.length})</h4>
                {selected.items.length === 0 ? (
                  <div className="rp-muted">Backend chưa trả danh sách món trong bản ghi này.</div>
                ) : (
                  selected.items.map((item) => (
                    <div key={item.id} className="rp-item-row">
                      <div>
                        <strong>{item.quantity}×</strong> {item.productName}
                        {item.note && <div className="rp-muted">{item.note}</div>}
                      </div>
                      <span className="rp-money">{formatVnd(item.subtotal)}</span>
                    </div>
                  ))
                )}
              </div>

              <div className="rp-detail-section">
                <h4>Thanh toán</h4>
                <div className="rp-kv">
                  <span className="rp-muted">Phương thức</span>
                  <span>{selected.paymentMethod ?? 'COD'}</span>
                </div>
                <div className="rp-kv">
                  <span className="rp-muted">Trạng thái</span>
                  <span>{selected.paymentStatus ?? '—'}</span>
                </div>
                {selected.deliveryFee != null && (
                  <div className="rp-kv">
                    <span className="rp-muted">Phí giao hàng</span>
                    <span>{formatVnd(selected.deliveryFee)}</span>
                  </div>
                )}
                <div className="rp-kv" style={{ marginTop: 8, paddingTop: 8, borderTop: '1px solid #e2e8f0' }}>
                  <strong>Tổng cộng</strong>
                  <strong style={{ color: '#059669', fontSize: 16 }}>
                    {formatVnd(selected.totalAmount)}
                  </strong>
                </div>
              </div>

              {showCancelForm && (
                <div className="rp-detail-section">
                  <h4>Lý do hủy đơn</h4>
                  <textarea
                    className="rp-textarea"
                    placeholder="Ví dụ: Hết nguyên liệu, quán tạm ngưng nhận đơn..."
                    value={cancelReason}
                    onChange={(e) => setCancelReason(e.target.value)}
                  />
                  <div className="rp-actions" style={{ marginTop: 10, justifyContent: 'flex-end' }}>
                    <button
                      type="button"
                      className="rp-btn rp-btn-sm"
                      onClick={() => setShowCancelForm(false)}
                    >
                      Quay lại
                    </button>
                    <button
                      type="button"
                      className="rp-btn rp-btn-danger rp-btn-sm"
                      disabled={busyId === selected.id}
                      onClick={() =>
                        void handleStatusChange(selected, 'CANCELLED', cancelReason.trim() || undefined)
                      }
                    >
                      Xác nhận hủy đơn
                    </button>
                  </div>
                </div>
              )}
            </div>

            <div className="rp-drawer-footer">
              {!['COMPLETED', 'DELIVERED', 'CANCELLED'].includes(selected.status) && !showCancelForm && (
                <button
                  type="button"
                  className="rp-btn rp-btn-danger"
                  onClick={() => setShowCancelForm(true)}
                >
                  Hủy đơn
                </button>
              )}
              {NEXT_ACTION[selected.status] && (
                <button
                  type="button"
                  className="rp-btn rp-btn-primary"
                  disabled={busyId === selected.id}
                  onClick={() => {
                    const next = NEXT_ACTION[selected.status];
                    if (next) void handleStatusChange(selected, next.status);
                  }}
                >
                  {NEXT_ACTION[selected.status]?.label}
                </button>
              )}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}