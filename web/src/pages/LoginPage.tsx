
import React, { useState } from 'react';
import { useAuth } from '../context/AuthContext';

export const LoginPage: React.FC = () => {
  const { login, loading } = useAuth();

  const [email, setEmail] = useState('owner.burger@fastfood.vn');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [showPassword, setShowPassword] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');

    try {
      await login(email.trim(), password);
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'Đăng nhập thất bại. Vui lòng thử lại.'
      );
    }
  };

  return (
    <div className="login-page">

      <section className="login-visual">
        <div className="login-brand">
          <div className="login-brand-icon">🍔</div>
          <div>
            FASTFOOD
            <span className="login-brand-subtitle">
              RESTAURANT MANAGEMENT
            </span>
          </div>
        </div>

        <div className="login-visual-content">
          <h1>
            Quản lý nhà hàng
            <br />
            dễ dàng hơn.
          </h1>

          <p>
            Chào mừng bạn đến với hệ thống quản lý nhà hàng FastFood.
            Quản lý thông tin cửa hàng, thực đơn và hoạt động kinh doanh
            trong cùng một nền tảng.
          </p>
        </div>

        <div className="login-feature-list">
          <div className="login-feature">
            <span className="login-feature-icon">✓</span>
            Quản lý thông tin nhà hàng
          </div>

          <div className="login-feature">
            <span className="login-feature-icon">✓</span>
            Quản lý danh mục và thực đơn
          </div>

          <div className="login-feature">
            <span className="login-feature-icon">✓</span>
            Theo dõi và cập nhật tồn kho
          </div>
        </div>
      </section>

      <section className="login-form-area">
        <div className="login-card">

          <div className="login-card-heading">
            <h2>Chào mừng trở lại!</h2>
            <p>
              Đăng nhập vào tài khoản chủ nhà hàng để tiếp tục quản lý cửa hàng.
            </p>
          </div>

          {error && (
            <div className="login-error">
              ⚠ {error}
            </div>
          )}

          <form className="login-form" onSubmit={handleSubmit}>

            <div className="login-field">
              <label htmlFor="login-email">
                Địa chỉ email
              </label>

              <input
                id="login-email"
                className="login-input"
                type="email"
                placeholder="example@fastfood.vn"
                value={email}
                onChange={e => setEmail(e.target.value)}
                autoComplete="username"
                required
              />
            </div>

            <div className="login-field">
              <label htmlFor="login-password">
                Mật khẩu
              </label>

              <div className="login-input-wrap">
                <input
                  id="login-password"
                  className="login-input login-password-input"
                  type={showPassword ? 'text' : 'password'}
                  placeholder="Nhập mật khẩu của bạn"
                  value={password}
                  onChange={e => setPassword(e.target.value)}
                  autoComplete="current-password"
                  required
                />

                <button
                  type="button"
                  className="login-show-password"
                  onClick={() => setShowPassword(prev => !prev)}
                >
                  {showPassword ? 'Ẩn' : 'Hiện'}
                </button>
              </div>
            </div>

            <button
              className="login-submit"
              type="submit"
              disabled={loading}
            >
              {loading ? 'Đang đăng nhập...' : 'Đăng nhập →'}
            </button>

          </form>

          <div className="login-footer">
            <p>FastFood Restaurant Portal</p>
            <p>Hệ thống quản lý nhà hàng trực tuyến</p>
          </div>

        </div>
      </section>

    </div>
  );
};
