import React, { useCallback, useEffect, useMemo, useState } from 'react';
import type { Category, InventoryItem, Product, RestaurantProfile } from '../types/api';
import { apiRequest, restaurantBaseUrl } from '../services/http';

interface Props {
  restaurant: RestaurantProfile | null;
}

const colors = {
  primary: '#16a34a',
  primaryDark: '#15803d',
  background: '#f8fafc',
  border: '#e2e8f0',
  text: '#1e293b',
  muted: '#64748b',
  danger: '#dc2626',
};

const cardStyle: React.CSSProperties = {
  background: '#ffffff',
  border: `1px solid ${colors.border}`,
  borderRadius: 14,
  padding: 24,
  boxShadow: '0 2px 8px rgba(15,23,42,0.03)',
  minWidth: 0,
};

const inputStyle: React.CSSProperties = {
  width: '100%',
  boxSizing: 'border-box',
  padding: '12px 14px',
  border: `1px solid ${colors.border}`,
  borderRadius: 8,
  fontSize: 14,
  outline: 'none',
  background: '#ffffff',
  color: colors.text,
};

const buttonStyle: React.CSSProperties = {
  background: colors.primary,
  color: '#ffffff',
  border: 'none',
  borderRadius: 8,
  padding: '12px 18px',
  fontSize: 14,
  fontWeight: 600,
  cursor: 'pointer',
};

const secondaryBtnStyle: React.CSSProperties = {
  border: `1px solid ${colors.border}`,
  borderRadius: 7,
  padding: '8px 12px',
  background: '#ffffff',
  color: colors.text,
  fontSize: 13,
  fontWeight: 600,
  cursor: 'pointer',
  whiteSpace: 'nowrap',
};

const dangerBtnStyle: React.CSSProperties = {
  border: '1px solid #fecaca',
  borderRadius: 7,
  padding: '8px 12px',
  background: '#fef2f2',
  color: colors.danger,
  fontSize: 13,
  fontWeight: 600,
  cursor: 'pointer',
  whiteSpace: 'nowrap',
};

const tableStyle: React.CSSProperties = {
  width: '100%',
  borderCollapse: 'collapse',
  textAlign: 'left',
  fontSize: 14,
  minWidth: 640,
};

export const MenuInventoryPage: React.FC<Props> = ({ restaurant }) => {
  const [categories, setCategories] = useState<Category[]>([]);
  const [products, setProducts] = useState<Product[]>([]);
  const [inventory, setInventory] = useState<InventoryItem[]>([]);

  // Form tạo mới
  const [catName, setCatName] = useState('');
  const [catDesc, setCatDesc] = useState('');
  const [prodName, setProdName] = useState('');
  const [prodPrice, setProdPrice] = useState('89000');
  const [prodCategoryId, setProdCategoryId] = useState<number>(0);

  // Sửa danh mục
  const [editingCatId, setEditingCatId] = useState<number | null>(null);
  const [editCatName, setEditCatName] = useState('');
  const [editCatDesc, setEditCatDesc] = useState('');

  // Sửa món ăn
  const [editingProdId, setEditingProdId] = useState<number | null>(null);
  const [editProdName, setEditProdName] = useState('');
  const [editProdPrice, setEditProdPrice] = useState('');
  const [editProdCategoryId, setEditProdCategoryId] = useState<number>(0);

  // Tồn kho & trạng thái xử lý
  const [stockDraft, setStockDraft] = useState<Record<number, string>>({});
  const [statusMsg, setStatusMsg] = useState('');
  const [errorMsg, setErrorMsg] = useState('');
  const [loading, setLoading] = useState(false);
  const [busyKey, setBusyKey] = useState<string | null>(null);

  const categoryNameMap = useMemo(() => {
    const map = new Map<number, string>();
    categories.forEach(c => map.set(c.id, c.name));
    return map;
  }, [categories]);

  const productNameMap = useMemo(() => {
    const map = new Map<number, string>();
    products.forEach(p => map.set(p.id, p.name));
    return map;
  }, [products]);

  const fetchAll = useCallback(
    async (preferredCategoryId?: number) => {
      if (!restaurant) return;

      const [cats, prods, inv] = await Promise.all([
        apiRequest<Category[]>(
          `${restaurantBaseUrl}/api/v1/restaurants/${restaurant.id}/categories`
        ),
        apiRequest<Product[]>(
          `${restaurantBaseUrl}/api/v1/restaurants/${restaurant.id}/products`
        ),
        apiRequest<InventoryItem[]>(
          `${restaurantBaseUrl}/api/v1/restaurants/me/inventory`
        ),
      ]);

      setCategories(cats);
      setProducts(prods);
      setInventory(inv);

      setProdCategoryId(prev => {
        if (preferredCategoryId && cats.some(c => c.id === preferredCategoryId)) {
          return preferredCategoryId;
        }
        if (prev && cats.some(c => c.id === prev)) {
          return prev;
        }
        return cats[0]?.id ?? 0;
      });

      const map: Record<number, string> = {};
      inv.forEach(item => {
        map[item.productId] = String(item.stockQuantity);
      });
      setStockDraft(map);
    },
    [restaurant]
  );

  useEffect(() => {
    if (!restaurant) return;
    let active = true;

    fetchAll()
      .then(() => {
        if (active) setErrorMsg('');
      })
      .catch(e => {
        if (active) setErrorMsg(e instanceof Error ? e.message : 'Tải dữ liệu thất bại');
      });

    return () => {
      active = false;
    };
  }, [restaurant?.id, fetchAll]);

  // --- DANH MỤC ---
  const createCategory = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setErrorMsg('');
    setStatusMsg('');

    try {
      const created = await apiRequest<Category>(
        `${restaurantBaseUrl}/api/v1/restaurants/me/categories`,
        {
          method: 'POST',
          body: JSON.stringify({
            name: catName.trim(),
            description: catDesc.trim(),
          }),
        }
      );

      setCatName('');
      setCatDesc('');
      await fetchAll(created.id);
      setStatusMsg(`Đã tạo danh mục "${created.name}" thành công.`);
    } catch (e) {
      setErrorMsg(e instanceof Error ? e.message : 'Tạo danh mục thất bại');
    } finally {
      setLoading(false);
    }
  };

  const startEditCategory = (cat: Category) => {
    setEditingCatId(cat.id);
    setEditCatName(cat.name);
    setEditCatDesc(cat.description || '');
  };

  const cancelEditCategory = () => {
    setEditingCatId(null);
    setEditCatName('');
    setEditCatDesc('');
  };

  const saveCategoryEdit = async (categoryId: number) => {
    if (!editCatName.trim()) {
      setErrorMsg('Tên danh mục không được để trống.');
      return;
    }

    const key = `cat-edit-${categoryId}`;
    setBusyKey(key);
    setErrorMsg('');
    setStatusMsg('');

    try {
      await apiRequest<Category>(
        `${restaurantBaseUrl}/api/v1/restaurants/me/categories/${categoryId}`,
        {
          method: 'PUT',
          body: JSON.stringify({
            name: editCatName.trim(),
            description: editCatDesc.trim(),
          }),
        }
      );

      setEditingCatId(null);
      await fetchAll();
      setStatusMsg(`Đã cập nhật danh mục #${categoryId}.`);
    } catch (e) {
      setErrorMsg(e instanceof Error ? e.message : 'Cập nhật danh mục thất bại');
    } finally {
      setBusyKey(null);
    }
  };

  const deleteCategory = async (cat: Category) => {
    if (!window.confirm(`Xoá danh mục "${cat.name}"?`)) return;

    const key = `cat-del-${cat.id}`;
    setBusyKey(key);
    setErrorMsg('');
    setStatusMsg('');

    try {
      await apiRequest<void>(
        `${restaurantBaseUrl}/api/v1/restaurants/me/categories/${cat.id}`,
        { method: 'DELETE' }
      );

      if (editingCatId === cat.id) cancelEditCategory();
      await fetchAll();
      setStatusMsg(`Đã xoá danh mục "${cat.name}".`);
    } catch (e) {
      setErrorMsg(e instanceof Error ? e.message : 'Xoá danh mục thất bại');
    } finally {
      setBusyKey(null);
    }
  };

  // --- MÓN ĂN ---
  const createProduct = async (e: React.FormEvent) => {
    e.preventDefault();

    if (!prodCategoryId) {
      setErrorMsg('Vui lòng tạo hoặc chọn danh mục trước.');
      return;
    }

    const price = Number(prodPrice);
    if (Number.isNaN(price) || price < 0) {
      setErrorMsg('Giá bán phải là số không âm.');
      return;
    }

    setLoading(true);
    setErrorMsg('');
    setStatusMsg('');

    try {
      await apiRequest<Product>(
        `${restaurantBaseUrl}/api/v1/restaurants/me/products`,
        {
          method: 'POST',
          body: JSON.stringify({
            categoryId: prodCategoryId,
            name: prodName.trim(),
            basePrice: price,
            available: true,
          }),
        }
      );

      setProdName('');
      await fetchAll(prodCategoryId);
      setStatusMsg('Đã thêm món ăn thành công.');
    } catch (e) {
      setErrorMsg(e instanceof Error ? e.message : 'Thêm món thất bại');
    } finally {
      setLoading(false);
    }
  };

  const startEditProduct = (prod: Product) => {
    setEditingProdId(prod.id);
    setEditProdName(prod.name);
    setEditProdPrice(String(prod.basePrice));
    setEditProdCategoryId(prod.categoryId ?? (categories[0]?.id ?? 0));
  };

  const cancelEditProduct = () => {
    setEditingProdId(null);
    setEditProdName('');
    setEditProdPrice('');
    setEditProdCategoryId(0);
  };

  const saveProductEdit = async (productId: number) => {
    const price = Number(editProdPrice);
    if (!editProdName.trim() || Number.isNaN(price) || price < 0) {
      setErrorMsg('Tên món hoặc giá bán không hợp lệ.');
      return;
    }

    const key = `prod-edit-${productId}`;
    setBusyKey(key);
    setErrorMsg('');
    setStatusMsg('');

    try {
      await apiRequest<Product>(
        `${restaurantBaseUrl}/api/v1/restaurants/me/products/${productId}`,
        {
          method: 'PUT',
          body: JSON.stringify({
            categoryId: editProdCategoryId || undefined,
            name: editProdName.trim(),
            basePrice: price,
          }),
        }
      );

      setEditingProdId(null);
      await fetchAll();
      setStatusMsg(`Đã cập nhật món #${productId}.`);
    } catch (e) {
      setErrorMsg(e instanceof Error ? e.message : 'Cập nhật món thất bại');
    } finally {
      setBusyKey(null);
    }
  };

  const deleteProduct = async (prod: Product) => {
    if (!window.confirm(`Xoá món "${prod.name}"?`)) return;

    const key = `prod-del-${prod.id}`;
    setBusyKey(key);
    setErrorMsg('');
    setStatusMsg('');

    try {
      await apiRequest<void>(
        `${restaurantBaseUrl}/api/v1/restaurants/me/products/${prod.id}`,
        { method: 'DELETE' }
      );

      if (editingProdId === prod.id) cancelEditProduct();
      await fetchAll();
      setStatusMsg(`Đã xoá món "${prod.name}".`);
    } catch (e) {
      setErrorMsg(e instanceof Error ? e.message : 'Xoá món thất bại');
    } finally {
      setBusyKey(null);
    }
  };

  const toggleAvailability = async (product: Product) => {
    const key = `prod-avail-${product.id}`;
    setBusyKey(key);
    setErrorMsg('');
    setStatusMsg('');

    try {
      await apiRequest<void>(
        `${restaurantBaseUrl}/api/v1/products/${product.id}/availability`,
        {
          method: 'PATCH',
          body: JSON.stringify({
            isAvailable: !product.isAvailable,
          }),
        }
      );

      await fetchAll();
      setStatusMsg(`Đã cập nhật trạng thái món "${product.name}".`);
    } catch (e) {
      setErrorMsg(e instanceof Error ? e.message : 'Cập nhật thất bại');
    } finally {
      setBusyKey(null);
    }
  };

  const updateStock = async (productId: number) => {
    const qty = Number(stockDraft[productId] ?? 0);

    if (!Number.isInteger(qty) || qty < 0) {
      setErrorMsg('Số lượng tồn kho phải là số nguyên không âm.');
      return;
    }

    const key = `inv-${productId}`;
    setBusyKey(key);
    setErrorMsg('');
    setStatusMsg('');

    try {
      await apiRequest<void>(
        `${restaurantBaseUrl}/api/v1/inventory/${productId}`,
        {
          method: 'PATCH',
          body: JSON.stringify({
            stockQuantity: qty,
          }),
        }
      );

      await fetchAll();
      setStatusMsg(`Đã cập nhật tồn kho món #${productId}.`);
    } catch (e) {
      setErrorMsg(e instanceof Error ? e.message : 'Cập nhật tồn kho thất bại');
    } finally {
      setBusyKey(null);
    }
  };

  const formatPrice = (price: number) => price.toLocaleString('vi-VN') + ' đ';

  if (!restaurant) {
    return (
      <div style={{ ...cardStyle, color: colors.muted }}>
        Vui lòng mở tab Hồ sơ quán trước để tải thông tin nhà hàng.
      </div>
    );
  }

  return (
    <div style={{
      display: 'flex',
      flexDirection: 'column',
      gap: 24,
      color: colors.text,
      width: '100%',
    }}>
      {/* Tiêu đề */}
      <div>
        <h2 style={{ fontSize: 24, margin: '0 0 8px', fontWeight: 700 }}>
          Quản lý thực đơn
        </h2>
        <p style={{ color: colors.muted, margin: 0, fontSize: 14 }}>
          Quản lý danh mục, món ăn và số lượng tồn kho của cửa hàng.
        </p>
      </div>

      {/* Thông báo */}
      {statusMsg && (
        <div style={{
          background: '#f0fdf4',
          color: '#15803d',
          padding: 14,
          borderRadius: 10,
          border: '1px solid #bbf7d0',
          fontSize: 14,
        }}>
          ✓ {statusMsg}
        </div>
      )}

      {errorMsg && (
        <div style={{
          background: '#fef2f2',
          color: '#b91c1c',
          padding: 14,
          borderRadius: 10,
          border: '1px solid #fecaca',
          fontSize: 14,
        }}>
          {errorMsg}
        </div>
      )}

      {/* Thống kê */}
      <div style={{
        display: 'grid',
        gridTemplateColumns: 'repeat(auto-fit, minmax(160px, 1fr))',
        gap: 16,
      }}>
        <div style={cardStyle}>
          <div style={{ color: colors.muted, fontSize: 13 }}>Danh mục</div>
          <div style={{ fontSize: 28, fontWeight: 700, marginTop: 8 }}>{categories.length}</div>
        </div>

        <div style={cardStyle}>
          <div style={{ color: colors.muted, fontSize: 13 }}>Tổng món ăn</div>
          <div style={{ fontSize: 28, fontWeight: 700, marginTop: 8 }}>{products.length}</div>
        </div>

        <div style={cardStyle}>
          <div style={{ color: colors.muted, fontSize: 13 }}>Đang mở bán</div>
          <div style={{ fontSize: 28, fontWeight: 700, color: colors.primary, marginTop: 8 }}>
            {products.filter(p => p.isAvailable).length}
          </div>
        </div>

        <div style={cardStyle}>
          <div style={{ color: colors.muted, fontSize: 13 }}>Tạm ngưng</div>
          <div style={{ fontSize: 28, fontWeight: 700, color: colors.danger, marginTop: 8 }}>
            {products.filter(p => !p.isAvailable).length}
          </div>
        </div>
      </div>

      {/* Form tạo danh mục và món ăn */}
      <div style={{
        display: 'grid',
        gridTemplateColumns: 'repeat(auto-fit, minmax(min(100%, 300px), 1fr))',
        gap: 20,
      }}>
        {/* Tạo danh mục */}
        <form onSubmit={createCategory} style={cardStyle}>
          <div style={{ marginBottom: 20 }}>
            <h3 style={{ margin: '0 0 6px', fontSize: 18 }}>+ Tạo danh mục</h3>
            <p style={{ color: colors.muted, fontSize: 13, margin: 0 }}>
              Phân loại các món ăn trong cửa hàng.
            </p>
          </div>

          <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
            <label style={{ fontSize: 13, fontWeight: 600 }}>
              Tên danh mục
              <input
                style={{ ...inputStyle, marginTop: 7 }}
                placeholder="Ví dụ: Burger, Đồ uống..."
                value={catName}
                onChange={e => setCatName(e.target.value)}
                required
              />
            </label>

            <label style={{ fontSize: 13, fontWeight: 600 }}>
              Mô tả
              <input
                style={{ ...inputStyle, marginTop: 7 }}
                placeholder="Mô tả danh mục"
                value={catDesc}
                onChange={e => setCatDesc(e.target.value)}
              />
            </label>

            <button
              type="submit"
              disabled={loading || busyKey !== null}
              style={{ ...buttonStyle, marginTop: 4, opacity: loading ? 0.6 : 1 }}
            >
              + Thêm danh mục
            </button>
          </div>
        </form>

        {/* Tạo món */}
        <form onSubmit={createProduct} style={cardStyle}>
          <div style={{ marginBottom: 20 }}>
            <h3 style={{ margin: '0 0 6px', fontSize: 18 }}>+ Thêm món ăn</h3>
            <p style={{ color: colors.muted, fontSize: 13, margin: 0 }}>
              Thêm món mới vào thực đơn của cửa hàng.
            </p>
          </div>

          <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
            <label style={{ fontSize: 13, fontWeight: 600 }}>
              Danh mục
              <select
                style={{ ...inputStyle, marginTop: 7 }}
                value={prodCategoryId}
                onChange={e => setProdCategoryId(Number(e.target.value))}
                required
              >
                <option value={0}>-- Chọn danh mục --</option>
                {categories.map(c => (
                  <option key={c.id} value={c.id}>
                    {c.name}
                  </option>
                ))}
              </select>
            </label>

            <label style={{ fontSize: 13, fontWeight: 600 }}>
              Tên món ăn
              <input
                style={{ ...inputStyle, marginTop: 7 }}
                placeholder="Ví dụ: Burger Bò Nướng"
                value={prodName}
                onChange={e => setProdName(e.target.value)}
                required
              />
            </label>

            <label style={{ fontSize: 13, fontWeight: 600 }}>
              Giá bán (VNĐ)
              <input
                style={{ ...inputStyle, marginTop: 7 }}
                type="number"
                min="0"
                placeholder="89000"
                value={prodPrice}
                onChange={e => setProdPrice(e.target.value)}
                required
              />
            </label>

            <button
              type="submit"
              disabled={loading || busyKey !== null || categories.length === 0}
              style={{
                ...buttonStyle,
                marginTop: 4,
                opacity: loading || categories.length === 0 ? 0.6 : 1,
              }}
            >
              + Thêm món ăn
            </button>
          </div>
        </form>
      </div>

      {/* Danh mục (Sửa / Xoá) */}
      <div style={cardStyle}>
        <div style={{
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
          flexWrap: 'wrap',
          gap: 10,
          marginBottom: 20,
        }}>
          <div>
            <h3 style={{ margin: '0 0 5px', fontSize: 19 }}>Danh mục thực đơn</h3>
            <p style={{ color: colors.muted, fontSize: 13, margin: 0 }}>
              Chỉnh sửa tên, mô tả hoặc xoá danh mục không còn sử dụng.
            </p>
          </div>
          <span style={{
            background: '#f1f5f9',
            color: colors.text,
            borderRadius: 20,
            padding: '6px 14px',
            fontSize: 13,
            fontWeight: 600,
          }}>
            {categories.length} danh mục
          </span>
        </div>

        <div style={{ overflowX: 'auto' }}>
          <table style={tableStyle}>
            <thead>
              <tr style={{ background: '#f8fafc' }}>
                {['ID', 'Tên danh mục', 'Mô tả', 'Thao tác'].map(h => (
                  <th key={h} style={{
                    padding: 14,
                    borderBottom: `1px solid ${colors.border}`,
                    color: colors.muted,
                    fontWeight: 600,
                    whiteSpace: 'nowrap',
                  }}>
                    {h}
                  </th>
                ))}
              </tr>
            </thead>
            <tbody>
              {categories.map(cat => {
                const isEditing = editingCatId === cat.id;
                const isBusy = busyKey === `cat-edit-${cat.id}` || busyKey === `cat-del-${cat.id}`;

                return (
                  <tr key={cat.id}>
                    <td style={{ padding: 14, borderBottom: `1px solid ${colors.border}` }}>
                      #{cat.id}
                    </td>
                    <td style={{ padding: 14, borderBottom: `1px solid ${colors.border}`, fontWeight: 600 }}>
                      {isEditing ? (
                        <input
                          style={{ ...inputStyle, padding: '8px 10px' }}
                          value={editCatName}
                          onChange={e => setEditCatName(e.target.value)}
                        />
                      ) : (
                        cat.name
                      )}
                    </td>
                    <td style={{ padding: 14, borderBottom: `1px solid ${colors.border}`, color: colors.muted }}>
                      {isEditing ? (
                        <input
                          style={{ ...inputStyle, padding: '8px 10px' }}
                          value={editCatDesc}
                          onChange={e => setEditCatDesc(e.target.value)}
                        />
                      ) : (
                        cat.description || '—'
                      )}
                    </td>
                    <td style={{ padding: 14, borderBottom: `1px solid ${colors.border}` }}>
                      <div style={{ display: 'flex', gap: 8, flexWrap: 'nowrap' }}>
                        {isEditing ? (
                          <>
                            <button
                              type="button"
                              disabled={isBusy}
                              onClick={() => saveCategoryEdit(cat.id)}
                              style={{ ...buttonStyle, padding: '8px 12px', fontSize: 13 }}
                            >
                              Lưu
                            </button>
                            <button
                              type="button"
                              disabled={isBusy}
                              onClick={cancelEditCategory}
                              style={secondaryBtnStyle}
                            >
                              Huỷ
                            </button>
                          </>
                        ) : (
                          <>
                            <button
                              type="button"
                              disabled={isBusy || busyKey !== null}
                              onClick={() => startEditCategory(cat)}
                              style={secondaryBtnStyle}
                            >
                              Sửa
                            </button>
                            <button
                              type="button"
                              disabled={isBusy || busyKey !== null}
                              onClick={() => deleteCategory(cat)}
                              style={dangerBtnStyle}
                            >
                              Xoá
                            </button>
                          </>
                        )}
                      </div>
                    </td>
                  </tr>
                );
              })}

              {categories.length === 0 && (
                <tr>
                  <td colSpan={4} style={{ padding: 30, textAlign: 'center', color: colors.muted }}>
                    Chưa có danh mục nào.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* Thực đơn (Sửa / Xoá / Bật tắt mở bán) */}
      <div style={cardStyle}>
        <div style={{
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
          flexWrap: 'wrap',
          gap: 10,
          marginBottom: 20,
        }}>
          <div>
            <h3 style={{ margin: '0 0 5px', fontSize: 19 }}>Thực đơn</h3>
            <p style={{ color: colors.muted, fontSize: 13, margin: 0 }}>
              Danh sách các món ăn đang được quản lý.
            </p>
          </div>
          <span style={{
            background: '#dcfce7',
            color: '#15803d',
            borderRadius: 20,
            padding: '6px 14px',
            fontSize: 13,
            fontWeight: 600,
          }}>
            {products.length} món
          </span>
        </div>

        <div style={{ overflowX: 'auto' }}>
          <table style={tableStyle}>
            <thead>
              <tr style={{ background: '#f8fafc' }}>
                {['ID', 'Danh mục', 'Tên món', 'Giá bán', 'Trạng thái', 'Thao tác'].map(h => (
                  <th key={h} style={{
                    padding: 14,
                    borderBottom: `1px solid ${colors.border}`,
                    color: colors.muted,
                    fontWeight: 600,
                    whiteSpace: 'nowrap',
                  }}>
                    {h}
                  </th>
                ))}
              </tr>
            </thead>

            <tbody>
              {products.map(p => {
                const isEditing = editingProdId === p.id;
                const isBusy =
                  busyKey === `prod-edit-${p.id}` ||
                  busyKey === `prod-del-${p.id}` ||
                  busyKey === `prod-avail-${p.id}`;

                return (
                  <tr key={p.id}>
                    <td style={{ padding: 14, borderBottom: `1px solid ${colors.border}` }}>
                      #{p.id}
                    </td>

                    <td style={{ padding: 14, borderBottom: `1px solid ${colors.border}`, color: colors.muted }}>
                      {isEditing ? (
                        <select
                          style={{ ...inputStyle, padding: '8px 10px', minWidth: 140 }}
                          value={editProdCategoryId}
                          onChange={e => setEditProdCategoryId(Number(e.target.value))}
                        >
                          {categories.map(c => (
                            <option key={c.id} value={c.id}>
                              {c.name}
                            </option>
                          ))}
                        </select>
                      ) : (
                        p.categoryId ? (categoryNameMap.get(p.categoryId) ?? `#${p.categoryId}`) : '—'
                      )}
                    </td>

                    <td style={{ padding: 14, borderBottom: `1px solid ${colors.border}`, fontWeight: 600 }}>
                      {isEditing ? (
                        <input
                          style={{ ...inputStyle, padding: '8px 10px', minWidth: 160 }}
                          value={editProdName}
                          onChange={e => setEditProdName(e.target.value)}
                        />
                      ) : (
                        p.name
                      )}
                    </td>

                    <td style={{ padding: 14, borderBottom: `1px solid ${colors.border}`, whiteSpace: 'nowrap' }}>
                      {isEditing ? (
                        <input
                          type="number"
                          min="0"
                          style={{ ...inputStyle, padding: '8px 10px', width: 120 }}
                          value={editProdPrice}
                          onChange={e => setEditProdPrice(e.target.value)}
                        />
                      ) : (
                        formatPrice(p.basePrice)
                      )}
                    </td>

                    <td style={{ padding: 14, borderBottom: `1px solid ${colors.border}` }}>
                      <span style={{
                        background: p.isAvailable ? '#dcfce7' : '#fee2e2',
                        color: p.isAvailable ? '#15803d' : '#b91c1c',
                        padding: '6px 10px',
                        borderRadius: 20,
                        fontSize: 12,
                        fontWeight: 600,
                        whiteSpace: 'nowrap',
                      }}>
                        {p.isAvailable ? '● Đang bán' : '● Tạm ngưng'}
                      </span>
                    </td>

                    <td style={{ padding: 14, borderBottom: `1px solid ${colors.border}` }}>
                      <div style={{ display: 'flex', gap: 8, flexWrap: 'nowrap' }}>
                        {isEditing ? (
                          <>
                            <button
                              type="button"
                              disabled={isBusy}
                              onClick={() => saveProductEdit(p.id)}
                              style={{ ...buttonStyle, padding: '8px 12px', fontSize: 13 }}
                            >
                              Lưu
                            </button>
                            <button
                              type="button"
                              disabled={isBusy}
                              onClick={cancelEditProduct}
                              style={secondaryBtnStyle}
                            >
                              Huỷ
                            </button>
                          </>
                        ) : (
                          <>
                            <button
                              type="button"
                              disabled={isBusy || busyKey !== null}
                              onClick={() => toggleAvailability(p)}
                              style={{ ...secondaryBtnStyle, color: colors.primaryDark }}
                            >
                              {p.isAvailable ? 'Tạm ngưng' : 'Mở bán'}
                            </button>
                            <button
                              type="button"
                              disabled={isBusy || busyKey !== null}
                              onClick={() => startEditProduct(p)}
                              style={secondaryBtnStyle}
                            >
                              Sửa
                            </button>
                            <button
                              type="button"
                              disabled={isBusy || busyKey !== null}
                              onClick={() => deleteProduct(p)}
                              style={dangerBtnStyle}
                            >
                              Xoá
                            </button>
                          </>
                        )}
                      </div>
                    </td>
                  </tr>
                );
              })}

              {products.length === 0 && (
                <tr>
                  <td colSpan={6} style={{ padding: 35, textAlign: 'center', color: colors.muted }}>
                    Chưa có món ăn nào. Hãy tạo món mới để bắt đầu.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* Tồn kho */}
      <div style={cardStyle}>
        <div style={{ marginBottom: 20 }}>
          <h3 style={{ margin: '0 0 5px', fontSize: 19 }}>Quản lý tồn kho</h3>
          <p style={{ color: colors.muted, fontSize: 13, margin: 0 }}>
            Theo dõi và cập nhật số lượng món ăn hiện có.
          </p>
        </div>

        <div style={{ overflowX: 'auto' }}>
          <table style={tableStyle}>
            <thead>
              <tr style={{ background: '#f8fafc' }}>
                {['Product ID', 'Tên món', 'Số lượng tồn', 'Cập nhật'].map(h => (
                  <th key={h} style={{
                    padding: 14,
                    borderBottom: `1px solid ${colors.border}`,
                    color: colors.muted,
                    fontWeight: 600,
                    whiteSpace: 'nowrap',
                  }}>
                    {h}
                  </th>
                ))}
              </tr>
            </thead>

            <tbody>
              {inventory.map(item => {
                const isBusy = busyKey === `inv-${item.productId}`;
                const resolvedName =
                  item.productName || productNameMap.get(item.productId) || '—';

                return (
                  <tr key={item.productId}>
                    <td style={{ padding: 14, borderBottom: `1px solid ${colors.border}` }}>
                      #{item.productId}
                    </td>

                    <td style={{ padding: 14, borderBottom: `1px solid ${colors.border}`, fontWeight: 600 }}>
                      {resolvedName}
                    </td>

                    <td style={{ padding: 14, borderBottom: `1px solid ${colors.border}` }}>
                      <input
                        type="number"
                        min="0"
                        value={stockDraft[item.productId] ?? String(item.stockQuantity)}
                        onChange={e => setStockDraft(prev => ({
                          ...prev,
                          [item.productId]: e.target.value,
                        }))}
                        style={{ ...inputStyle, width: 110 }}
                      />
                    </td>

                    <td style={{ padding: 14, borderBottom: `1px solid ${colors.border}` }}>
                      <button
                        type="button"
                        disabled={isBusy || busyKey !== null}
                        onClick={() => updateStock(item.productId)}
                        style={{ ...buttonStyle, padding: '9px 14px', opacity: isBusy ? 0.6 : 1 }}
                      >
                        Lưu tồn kho
                      </button>
                    </td>
                  </tr>
                );
              })}

              {inventory.length === 0 && (
                <tr>
                  <td colSpan={4} style={{ padding: 35, textAlign: 'center', color: colors.muted }}>
                    Chưa có dữ liệu tồn kho.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};
