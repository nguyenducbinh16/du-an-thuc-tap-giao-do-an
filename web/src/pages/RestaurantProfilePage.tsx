
import React, { useEffect, useState } from 'react';
import type { RestaurantProfile } from '../types/api';
import { apiRequest, restaurantBaseUrl } from '../services/http';

interface Props {
  onLoaded: (restaurant: RestaurantProfile) => void;
}

const inputStyle: React.CSSProperties = {
  width: '100%',
  boxSizing: 'border-box',
  padding: '13px 15px',
  border: '1px solid #e2e8f0',
  borderRadius: 9,
  fontSize: 14,
  color: '#1e293b',
  background: '#ffffff',
  outline: 'none',
};

const cardStyle: React.CSSProperties = {
  background: '#ffffff',
  border: '1px solid #e2e8f0',
  borderRadius: 14,
  padding: 24,
  boxShadow: '0 2px 8px rgba(15,23,42,0.03)',
};

const primaryButton: React.CSSProperties = {
  background: '#16a34a',
  color: '#ffffff',
  border: 'none',
  borderRadius: 9,
  padding: '13px 20px',
  fontSize: 14,
  fontWeight: 600,
  cursor: 'pointer',
};

export const RestaurantProfilePage: React.FC<Props> = ({ onLoaded }) => {
  const [profile, setProfile] = useState<RestaurantProfile | null>(null);
  const [description, setDescription] = useState('');
  const [phone, setPhone] = useState('');
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);

  const loadProfile = async () => {
    setError('');

    try {
      const data = await apiRequest<RestaurantProfile>(
        `${restaurantBaseUrl}/api/v1/restaurants/me`
      );

      setProfile(data);
      setDescription(data.description || '');
      setPhone(data.phone || '');
      onLoaded(data);
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'Không tải được hồ sơ quán'
      );
    }
  };

  useEffect(() => {
    loadProfile();
  }, []);

  const saveProfile = async (e: React.FormEvent) => {
    e.preventDefault();

    setMessage('');
    setError('');
    setSaving(true);

    try {
      const updated = await apiRequest<RestaurantProfile>(
        `${restaurantBaseUrl}/api/v1/restaurants/me`,
        {
          method: 'PUT',
          body: JSON.stringify({
            description,
            phone,
          }),
        }
      );

      setProfile(updated);
      onLoaded(updated);
      setMessage('Đã cập nhật hồ sơ quán thành công.');
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'Cập nhật thất bại'
      );
    } finally {
      setSaving(false);
    }
  };

    const toggleOpenStatus = async () => {
    if (!profile) return;

    setMessage('');
    setError('');

    try {
      const nextStatus = profile.isOpen ? 'CLOSED' : 'OPEN';

      const updated = await apiRequest<RestaurantProfile>(
        `${restaurantBaseUrl}/api/v1/restaurants/me/status`,
        {
          method: 'PATCH',
          body: JSON.stringify({
            status: nextStatus,
            reason: nextStatus === 'CLOSED'
              ? 'Đóng quán từ Restaurant Portal'
              : 'Mở cửa lại từ Restaurant Portal',
          }),
        }
      );

      setProfile(updated);
      onLoaded(updated);

      setMessage(
        updated.isOpen
          ? 'Quán đã mở cửa.'
          : 'Quán đã tạm đóng.'
      );
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'Đổi trạng thái thất bại'
      );
    }
  };


  if (error && !profile) {
    return (
      <div style={{
        padding: 20,
        borderRadius: 10,
        background: '#fef2f2',
        color: '#b91c1c',
      }}>
        {error}
      </div>
    );
  }

  if (!profile) {
    return (
      <div style={{
        padding: 30,
        textAlign: 'center',
        color: '#64748b',
        background: '#ffffff',
        borderRadius: 12,
      }}>
        Đang tải hồ sơ quán...
      </div>
    );
  }

  return (
    <div style={{
      display: 'flex',
      flexDirection: 'column',
      gap: 22,
      color: '#1e293b',
      width: '100%',
    }}>

      {/* Tiêu đề trang */}
      <div>
        <h2 style={{
          fontSize: 24,
          fontWeight: 700,
          margin: '0 0 8px',
        }}>
          Hồ sơ nhà hàng
        </h2>

        <p style={{
          fontSize: 14,
          color: '#64748b',
          margin: 0,
        }}>
          Quản lý thông tin và trạng thái hoạt động của cửa hàng.
        </p>
      </div>

      {/* Thông tin nhà hàng */}
      <div style={{
        ...cardStyle,
        display: 'flex',
        justifyContent: 'space-between',
        alignItems: 'center',
        flexWrap: 'wrap',
        gap: 20,
      }}>
        <div>
          <div style={{
            display: 'flex',
            alignItems: 'center',
            gap: 10,
            marginBottom: 10,
          }}>
            <div style={{
              width: 46,
              height: 46,
              background: '#dcfce7',
              color: '#15803d',
              borderRadius: 12,
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              fontSize: 23,
            }}>
              ♡
            </div>

            <div>
              <h3 style={{
                fontSize: 20,
                fontWeight: 700,
                margin: 0,
              }}>
                {profile.name}
              </h3>

              <span style={{
                fontSize: 13,
                color: '#64748b',
              }}>
                Nhà hàng #{profile.id}
              </span>
            </div>
          </div>

          <p style={{
            fontSize: 14,
            color: '#64748b',
            margin: 0,
          }}>
            ♧ {profile.address || 'Chưa có địa chỉ'}
          </p>
        </div>

        <button
          type="button"
          onClick={toggleOpenStatus}
          style={{
            background: profile.isOpen ? '#dcfce7' : '#fee2e2',
            color: profile.isOpen ? '#15803d' : '#b91c1c',
            border: 'none',
            padding: '12px 18px',
            borderRadius: 9,
            fontWeight: 600,
            fontSize: 14,
            cursor: 'pointer',
          }}
        >
          ● {profile.isOpen ? 'Đang mở cửa · Đóng quán' : 'Đang đóng · Mở quán'}
        </button>
      </div>

      {/* Thông báo */}
      {message && (
        <div style={{
          background: '#f0fdf4',
          border: '1px solid #bbf7d0',
          color: '#15803d',
          padding: 14,
          borderRadius: 10,
          fontSize: 14,
        }}>
          ✓ {message}
        </div>
      )}

      {error && (
        <div style={{
          background: '#fef2f2',
          border: '1px solid #fecaca',
          color: '#b91c1c',
          padding: 14,
          borderRadius: 10,
          fontSize: 14,
        }}>
          {error}
        </div>
      )}

      {/* Form hồ sơ */}
      <form onSubmit={saveProfile} style={cardStyle}>
        <div style={{ marginBottom: 24 }}>
          <h3 style={{
            fontSize: 19,
            fontWeight: 700,
            margin: '0 0 6px',
          }}>
            Thông tin cửa hàng
          </h3>

          <p style={{
            fontSize: 13,
            color: '#64748b',
            margin: 0,
          }}>
            Cập nhật thông tin liên hệ và giới thiệu nhà hàng.
          </p>
        </div>

        <div style={{
          display: 'flex',
          flexDirection: 'column',
          gap: 20,
          maxWidth: 650,
        }}>

          <label style={{
            fontSize: 14,
            fontWeight: 600,
          }}>
            Số điện thoại

            <input
              type="tel"
              value={phone}
              onChange={e => setPhone(e.target.value)}
              placeholder="Nhập số điện thoại nhà hàng"
              style={{
                ...inputStyle,
                marginTop: 8,
              }}
            />
          </label>

          <label style={{
            fontSize: 14,
            fontWeight: 600,
          }}>
            Mô tả nhà hàng

            <textarea
              rows={5}
              value={description}
              onChange={e => setDescription(e.target.value)}
              placeholder="Giới thiệu về nhà hàng của bạn..."
              style={{
                ...inputStyle,
                marginTop: 8,
                resize: 'vertical',
                fontFamily: 'inherit',
                lineHeight: 1.6,
              }}
            />
          </label>

          <div>
            <button
              type="submit"
              disabled={saving}
              style={{
                ...primaryButton,
                opacity: saving ? 0.6 : 1,
              }}
            >
              {saving ? 'Đang lưu...' : '✓ Lưu thông tin'}
            </button>
          </div>
        </div>
      </form>

    </div>
  );
};
