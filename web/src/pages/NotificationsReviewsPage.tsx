import { useCallback, useEffect, useMemo, useState, type FormEvent } from 'react';
import {
  fetchMyNotifications,
  fetchRestaurantReviews,
  formatDateTime,
  markAllNotificationsRead,
  markNotificationRead,
  replyToReview,
  reportReview,
  type NotificationVM,
  type ReviewVM,
} from '../services/restaurantPortalApi';
import '../styles/restaurant-portal.css';

interface NotificationsReviewsPageProps {
  restaurantId?: number;
  token?: string | null;
  defaultTab?: 'notifications' | 'reviews';
}

function Stars({ value }: { value: number }) {
  return (
    <span aria-label={`${value} trên 5 sao`} style={{ display: 'inline-flex', gap: 2 }}>
      {[1, 2, 3, 4, 5].map((n) => (
        <svg
          key={n}
          width="15"
          height="15"
          viewBox="0 0 24 24"
          fill={n <= value ? '#f59e0b' : '#e2e8f0'}
          stroke={n <= value ? '#f59e0b' : '#cbd5e1'}
          strokeWidth="1.5"
        >
          <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2" />
        </svg>
      ))}
    </span>
  );
}

export function NotificationsReviewsPage({
  restaurantId,
  token,
  defaultTab = 'notifications',
}: NotificationsReviewsPageProps) {
  const [tab, setTab] = useState<'notifications' | 'reviews'>(defaultTab);
  const [notifications, setNotifications] = useState<NotificationVM[]>([]);
  const [reviews, setReviews] = useState<ReviewVM[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  const [onlyUnread, setOnlyUnread] = useState(false);
  const [starFilter, setStarFilter] = useState<number | 'ALL'>('ALL');
  const [replyingId, setReplyingId] = useState<number | null>(null);
  const [replyText, setReplyText] = useState('');
  const [reportTarget, setReportTarget] = useState<ReviewVM | null>(null);
  const [reportReason, setReportReason] = useState('');
  const [busy, setBusy] = useState(false);

  const loadAll = useCallback(async () => {
    setLoading(true);
    setError(null);
    const [notifRes, revRes] = await Promise.allSettled([
      fetchMyNotifications(token),
      fetchRestaurantReviews(restaurantId, token),
    ]);

    const errors: string[] = [];
    if (notifRes.status === 'fulfilled') {
      setNotifications(notifRes.value);
    } else {
      errors.push(`Thông báo: ${notifRes.reason instanceof Error ? notifRes.reason.message : 'lỗi kết nối'}`);
    }

    if (revRes.status === 'fulfilled') {
      setReviews(revRes.value);
    } else {
      errors.push(`Đánh giá: ${revRes.reason instanceof Error ? revRes.reason.message : 'lỗi kết nối'}`);
    }

    if (errors.length > 0) setError(errors.join(' | '));
    setLoading(false);
  }, [restaurantId, token]);

  useEffect(() => {
    void loadAll();
  }, [loadAll]);

  const unreadCount = useMemo(
    () => notifications.filter((n) => !n.isRead).length,
    [notifications]
  );

  const visibleNotifs = useMemo(
    () => (onlyUnread ? notifications.filter((n) => !n.isRead) : notifications),
    [notifications, onlyUnread]
  );

  const ratingSummary = useMemo(() => {
    const total = reviews.length;
    const avg = total ? reviews.reduce((s, r) => s + r.rating, 0) / total : 0;
    const dist = [5, 4, 3, 2, 1].map((star) => ({
      star,
      count: reviews.filter((r) => r.rating === star).length,
    }));
    return { total, avg, dist };
  }, [reviews]);

  const visibleReviews = useMemo(
    () => (starFilter === 'ALL' ? reviews : reviews.filter((r) => r.rating === starFilter)),
    [reviews, starFilter]
  );

  async function handleMarkRead(id: number) {
    setBusy(true);
    try {
      await markNotificationRead(id, token);
      setNotifications((prev) => prev.map((n) => (n.id === id ? { ...n, isRead: true } : n)));
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không đánh dấu đã đọc được');
    } finally {
      setBusy(false);
    }
  }

  async function handleMarkAllRead() {
    setBusy(true);
    try {
      await markAllNotificationsRead(token);
      setNotifications((prev) => prev.map((n) => ({ ...n, isRead: true })));
      setNotice('Đã đánh dấu tất cả thông báo là đã đọc.');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không đánh dấu tất cả được');
    } finally {
      setBusy(false);
    }
  }

  async function handleReplySubmit(e: FormEvent<HTMLFormElement>, reviewId: number) {
    e.preventDefault();
    if (!replyText.trim()) return;
    setBusy(true);
    setError(null);
    try {
      await replyToReview(reviewId, replyText.trim(), token);
      setReviews((prev) =>
        prev.map((r) => (r.id === reviewId ? { ...r, reply: replyText.trim() } : r))
      );
      setReplyingId(null);
      setReplyText('');
      setNotice('Đã gửi phản hồi đánh giá.');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Gửi phản hồi thất bại');
    } finally {
      setBusy(false);
    }
  }

  async function handleReportSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    if (!reportTarget || !reportReason.trim()) return;
    setBusy(true);
    setError(null);
    try {
      await reportReview(reportTarget.id, reportReason.trim(), token);
      setNotice(`Đã gửi báo cáo đánh giá #${reportTarget.id} tới Admin.`);
      setReportTarget(null);
      setReportReason('');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Gửi báo cáo thất bại');
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="rp-page">
      <div className="rp-header">
        <div>
          <h1 className="rp-title">Thông báo & Đánh giá</h1>
          <p className="rp-subtitle">Theo dõi cập nhật đơn hàng và phản hồi trải nghiệm khách hàng.</p>
        </div>

        <div className="rp-actions">
          <div className="rp-tabs">
            <button
              type="button"
              className={`rp-tab ${tab === 'notifications' ? 'active' : ''}`}
              onClick={() => setTab('notifications')}
            >
              Thông báo
              {unreadCount > 0 && <span className="rp-tab-badge">{unreadCount}</span>}
            </button>
            <button
              type="button"
              className={`rp-tab ${tab === 'reviews' ? 'active' : ''}`}
              onClick={() => setTab('reviews')}
            >
              Đánh giá ({reviews.length})
            </button>
          </div>

          <button type="button" className="rp-btn" onClick={() => void loadAll()} disabled={loading}>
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

      {tab === 'notifications' ? (
        <div className="rp-card">
          <div className="rp-toolbar">
            <div className="rp-pills">
              <button
                type="button"
                className={`rp-pill ${!onlyUnread ? 'active' : ''}`}
                onClick={() => setOnlyUnread(false)}
              >
                Tất cả
                <span className="rp-pill-count">{notifications.length}</span>
              </button>
              <button
                type="button"
                className={`rp-pill ${onlyUnread ? 'active' : ''}`}
                onClick={() => setOnlyUnread(true)}
              >
                Chưa đọc
                <span className="rp-pill-count">{unreadCount}</span>
              </button>
            </div>

            {unreadCount > 0 && (
              <button
                type="button"
                className="rp-btn rp-btn-sm"
                disabled={busy}
                onClick={() => void handleMarkAllRead()}
              >
                Đánh dấu tất cả đã đọc
              </button>
            )}
          </div>

          {loading ? (
            <div className="rp-empty">Đang tải thông báo...</div>
          ) : visibleNotifs.length === 0 ? (
            <div className="rp-empty">
              <strong>Không có thông báo</strong>
              Khi có đơn mới hoặc cập nhật từ hệ thống sẽ hiển thị tại đây.
            </div>
          ) : (
            visibleNotifs.map((n) => (
              <div key={n.id} className={`rp-notif-item ${n.isRead ? '' : 'unread'}`}>
                <span className="rp-notif-dot" />
                <div style={{ flex: 1 }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', gap: 12, flexWrap: 'wrap' }}>
                    <strong>{n.title}</strong>
                    <span className="rp-muted">{formatDateTime(n.createdAt)}</span>
                  </div>
                  <p style={{ margin: '4px 0 8px', fontSize: 13.5, color: '#334155' }}>{n.message}</p>
                  <div className="rp-actions">
                    <span className="rp-badge slate">{n.type}</span>
                    {!n.isRead && (
                      <button
                        type="button"
                        className="rp-btn rp-btn-sm"
                        disabled={busy}
                        onClick={() => void handleMarkRead(n.id)}
                      >
                        Đánh dấu đã đọc
                      </button>
                    )}
                  </div>
                </div>
              </div>
            ))
          )}
        </div>
      ) : (
        <>
          <div className="rp-card">
            <div className="rp-rating-summary">
              <div style={{ textAlign: 'center' }}>
                <div className="rp-rating-score">{ratingSummary.avg.toFixed(1)}</div>
                <div style={{ margin: '8px 0 4px' }}>
                  <Stars value={Math.round(ratingSummary.avg)} />
                </div>
                <div className="rp-muted">{ratingSummary.total} lượt đánh giá</div>
              </div>
              <div>
                {ratingSummary.dist.map((row) => {
                  const pct = ratingSummary.total ? (row.count / ratingSummary.total) * 100 : 0;
                  return (
                    <div key={row.star} className="rp-star-bar-row">
                      <span>{row.star} ★</span>
                      <div className="rp-star-track">
                        <div className="rp-star-fill" style={{ width: `${pct}%` }} />
                      </div>
                      <span style={{ textAlign: 'right' }}>{row.count}</span>
                    </div>
                  );
                })}
              </div>
            </div>
          </div>

          <div className="rp-card">
            <div className="rp-toolbar">
              <div className="rp-pills">
                <button
                  type="button"
                  className={`rp-pill ${starFilter === 'ALL' ? 'active' : ''}`}
                  onClick={() => setStarFilter('ALL')}
                >
                  Tất cả
                </button>
                {[5, 4, 3, 2, 1].map((s) => (
                  <button
                    key={s}
                    type="button"
                    className={`rp-pill ${starFilter === s ? 'active' : ''}`}
                    onClick={() => setStarFilter(s)}
                  >
                    {s} sao
                  </button>
                ))}
              </div>
            </div>

            {loading ? (
              <div className="rp-empty">Đang tải đánh giá...</div>
            ) : visibleReviews.length === 0 ? (
              <div className="rp-empty">
                <strong>Chưa có đánh giá nào</strong>
                Khách hàng gửi đánh giá xong sẽ xuất hiện tại đây.
              </div>
            ) : (
              visibleReviews.map((review) => (
                <div key={review.id} className="rp-review-card">
                  <div style={{ display: 'flex', justifyContent: 'space-between', gap: 12, flexWrap: 'wrap' }}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: 10, flexWrap: 'wrap' }}>
                      <strong>{review.authorName}</strong>
                      <Stars value={review.rating} />
                      {review.productName && <span className="rp-badge slate">{review.productName}</span>}
                    </div>
                    <span className="rp-muted">{formatDateTime(review.createdAt)}</span>
                  </div>

                  <div style={{ fontSize: 14, color: '#1e293b', lineHeight: 1.55 }}>
                    {review.comment || 'Khách không để lại bình luận.'}
                  </div>

                  {review.reply && (
                    <div className="rp-reply-box">
                      <strong style={{ color: '#047857' }}>Phản hồi của quán:</strong> {review.reply}
                    </div>
                  )}

                  {replyingId === review.id ? (
                    <form onSubmit={(e) => void handleReplySubmit(e, review.id)} style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
                      <textarea
                        className="rp-textarea"
                        placeholder="Nhập phản hồi lịch sự gửi khách hàng..."
                        value={replyText}
                        onChange={(e) => setReplyText(e.target.value)}
                      />
                      <div className="rp-actions" style={{ justifyContent: 'flex-end' }}>
                        <button
                          type="button"
                          className="rp-btn rp-btn-sm"
                          onClick={() => {
                            setReplyingId(null);
                            setReplyText('');
                          }}
                        >
                          Hủy
                        </button>
                        <button type="submit" className="rp-btn rp-btn-primary rp-btn-sm" disabled={busy}>
                          Gửi phản hồi
                        </button>
                      </div>
                    </form>
                  ) : (
                    <div className="rp-actions">
                      <button
                        type="button"
                        className="rp-btn rp-btn-sm"
                        onClick={() => {
                          setReplyingId(review.id);
                          setReplyText(review.reply ?? '');
                        }}
                      >
                        {review.reply ? 'Sửa phản hồi' : 'Phản hồi'}
                      </button>
                      <button
                        type="button"
                        className="rp-btn rp-btn-danger rp-btn-sm"
                        onClick={() => {
                          setReportTarget(review);
                          setReportReason('');
                        }}
                      >
                        Báo cáo Admin
                      </button>
                    </div>
                  )}
                </div>
              ))
            )}
          </div>
        </>
      )}

      {reportTarget && (
        <div
          className="rp-overlay center"
          role="dialog"
          aria-modal="true"
          onClick={() => setReportTarget(null)}
        >
          <div className="rp-modal" onClick={(e) => e.stopPropagation()}>
            <div className="rp-drawer-header">
              <strong>Báo cáo đánh giá #{reportTarget.id}</strong>
              <button type="button" className="rp-btn rp-btn-sm" onClick={() => setReportTarget(null)}>
                Đóng
              </button>
            </div>
            <form onSubmit={(e) => void handleReportSubmit(e)}>
              <div className="rp-drawer-body">
                <div className="rp-muted">Đánh giá của {reportTarget.authorName}</div>
                <textarea
                  className="rp-textarea"
                  placeholder="Nhập lý do báo cáo (ngôn từ không phù hợp, spam, sai sự thật...)"
                  value={reportReason}
                  onChange={(e) => setReportReason(e.target.value)}
                  required
                />
              </div>
              <div className="rp-drawer-footer">
                <button type="button" className="rp-btn" onClick={() => setReportTarget(null)}>
                  Hủy
                </button>
                <button type="submit" className="rp-btn rp-btn-danger" disabled={busy}>
                  Gửi báo cáo
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}