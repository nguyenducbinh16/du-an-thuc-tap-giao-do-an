import { useState, type ReactNode } from 'react';
import { AuthProvider, useAuth } from './context/AuthContext';
import type { RestaurantProfile } from './types/api';

import { LoginPage } from './pages/LoginPage';
import { RestaurantProfilePage } from './pages/RestaurantProfilePage';
import { MenuInventoryPage } from './pages/MenuInventoryPage';
import { OrdersPage } from './pages/OrdersPage';
import { NotificationsReviewsPage } from './pages/NotificationsReviewsPage';
import './styles/portal-shell.css';

type Tab = 'profile' | 'menu' | 'orders' | 'notifications';

interface MenuItem {
  id: Tab;
  label: string;
  icon: ReactNode;
}

const MENU_ITEMS: MenuItem[] = [
  {
    id: 'profile',
    label: 'Hồ sơ & Trạng thái quán',
    icon: (
      <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
        <path d="M3 9l1.5-5h15L21 9" />
        <path d="M3 9a3 3 0 0 0 6 0 3 3 0 0 0 6 0 3 3 0 0 0 6 0" />
        <path d="M5 12v8h14v-8" />
        <path d="M10 20v-5h4v5" />
      </svg>
    ),
  },
  {
    id: 'menu',
    label: 'Danh mục, Món & Tồn kho',
    icon: (
      <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
        <path d="M3 2v7c0 1.1.9 2 2 2h4a2 2 0 0 0 2-2V2" />
        <path d="M7 2v20" />
        <path d="M21 15V2a5 5 0 0 0-5 5v6c0 1.1.9 2 2 2h3Zm0 0v7" />
      </svg>
    ),
  },
  {
    id: 'orders',
    label: 'Đơn hàng',
    icon: (
      <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
        <path d="M21 8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16Z" />
        <path d="m3.3 7 8.7 5 8.7-5" />
        <path d="M12 22V12" />
      </svg>
    ),
  },
  {
    id: 'notifications',
    label: 'Thông báo & Đánh giá',
    icon: (
      <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
        <path d="M6 8a6 6 0 0 1 12 0c0 7 3 9 3 9H3s3-2 3-9" />
        <path d="M10.3 21a1.94 1.94 0 0 0 3.4 0" />
      </svg>
    ),
  },
];

const TAB_TITLES: Record<Tab, string> = {
  profile: 'Hồ sơ nhà hàng',
  menu: 'Quản lý thực đơn',
  orders: 'Quản lý đơn hàng',
  notifications: 'Thông báo & Đánh giá',
};

function PortalShell() {
  const { token, user, logout } = useAuth();
  const [tab, setTab] = useState<Tab>('profile');
  const [restaurant, setRestaurant] = useState<RestaurantProfile | null>(null);

  if (!token) {
    return <LoginPage />;
  }

  const isOpen = Boolean(restaurant?.isOpen);
  const statusClass = !restaurant ? 'loading' : isOpen ? 'open' : 'closed';
  const statusLabel = !restaurant
    ? 'Đang tải trạng thái...'
    : isOpen
      ? 'Quán đang mở cửa'
      : 'Quán đang đóng cửa';

  return (
    <div className="portal-layout">
      <aside className="portal-sidebar">
        <div className="portal-brand">
          <div className="portal-brand-icon">
            <svg width="21" height="21" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.2" strokeLinecap="round" strokeLinejoin="round">
              <path d="M3 9l1.5-5h15L21 9" />
              <path d="M3 9a3 3 0 0 0 6 0 3 3 0 0 0 6 0 3 3 0 0 0 6 0" />
              <path d="M5 12v8h14v-8" />
            </svg>
          </div>
          <div>
            <div className="portal-brand-name">Restaurant Portal</div>
            <span className="portal-brand-subtitle">Fastfood Management</span>
          </div>
        </div>

        <div className="portal-user">
          <div className="portal-user-label">TÀI KHOẢN ĐANG ĐĂNG NHẬP</div>
          <div className="portal-user-email" title={user?.email || 'Chủ nhà hàng'}>
            {user?.email || 'Chủ nhà hàng'}
          </div>
          <span className="portal-user-role">{user?.role || 'RESTAURANT'}</span>
        </div>

        <nav className="portal-nav" aria-label="Điều hướng nhà hàng">
          {MENU_ITEMS.map((item) => (
            <button
              key={item.id}
              type="button"
              onClick={() => setTab(item.id)}
              className={`portal-nav-button ${tab === item.id ? 'active' : ''}`}
            >
              <span className="portal-nav-icon">{item.icon}</span>
              <span>{item.label}</span>
            </button>
          ))}
        </nav>

        <div className="portal-sidebar-bottom">
          <button type="button" className="portal-logout" onClick={logout}>
            <span className="portal-nav-icon">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" />
                <polyline points="16 17 21 12 16 7" />
                <line x1="21" y1="12" x2="9" y2="12" />
              </svg>
            </span>
            <span>Đăng xuất</span>
          </button>
        </div>
      </aside>

      <main className="portal-main">
        <div className="portal-content">
          <header className="portal-topbar">
            <div>
              <div className="portal-breadcrumb">
                <span>Restaurant Portal</span>
                <span>/</span>
                <strong>{TAB_TITLES[tab]}</strong>
              </div>
              <p className="portal-greeting">
                Xin chào, {user?.email || 'Chủ nhà hàng'}
              </p>
            </div>

            <div className={`portal-status-pill ${statusClass}`}>
              <span className="portal-status-dot" />
              {statusLabel}
            </div>
          </header>

          {tab === 'profile' && (
            <RestaurantProfilePage onLoaded={setRestaurant} />
          )}

          {tab === 'menu' && (
            <MenuInventoryPage restaurant={restaurant} />
          )}

          {tab === 'orders' && (
            <OrdersPage
              restaurantId={restaurant?.id}
              token={token}
            />
          )}

          {tab === 'notifications' && (
            <NotificationsReviewsPage
              restaurantId={restaurant?.id}
              token={token}
            />
          )}
        </div>
      </main>
    </div>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <PortalShell />
    </AuthProvider>
  );
}