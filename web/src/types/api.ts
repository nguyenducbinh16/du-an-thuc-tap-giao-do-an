export interface ApiResponse<T> {
  success: boolean;
  code?: string;
  message?: string;
  data: T;
  timestamp?: string;
}

export interface AuthUser {
  id: number;
  email: string;
  fullName?: string;
  role: string;
}

export interface RestaurantProfile {
  id: number;
  ownerId: number;
  name: string;
  description?: string;
  phone?: string;
  address?: string;
  isOpen: boolean;
  ratingAvg?: number;
  ratingCount?: number;
}

export interface Category {
  id: number;
  name: string;
  description?: string;
}

export interface Product {
  id: number;
  categoryId: number;
  name: string;
  description?: string;
  basePrice: number;
  isAvailable: boolean;
}

export interface InventoryItem {
  productId: number;
  productName: string;
  stockQuantity: number;
}