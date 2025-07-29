// apps/api/src/types/user.types.ts

export type UserRole = 'admin' | 'manager' | 'user' | 'vendor';
export type UserStatus = 'active' | 'inactive' | 'suspended' | 'pending';

export interface User {
  id: string;
  tenantId: string;
  email: string;
  firstName: string;
  lastName: string;
  role: UserRole;
  phone?: string;
  avatar?: string;
  timezone: string;
  locale: string;
  status: UserStatus;
  emailVerified: boolean;
  lastLogin?: Date;
  metadata?: Record<string, any>;
  createdAt: Date;
  updatedAt: Date;
}

export interface UserWithPassword extends User {
  password: string;
  deletedAt?: Date;
}

export interface UserResponse extends Omit<User, 'password'> {
  fullName: string;
}

export interface CreateUserData {
  email: string;
  password: string;
  firstName: string;
  lastName: string;
  role?: UserRole;
  phone?: string;
  avatar?: string;
  timezone?: string;
  locale?: string;
  metadata?: Record<string, any>;
}

export interface UpdateUserData {
  email?: string;
  firstName?: string;
  lastName?: string;
  role?: UserRole;
  phone?: string;
  avatar?: string;
  timezone?: string;
  locale?: string;
  status?: UserStatus;
  metadata?: Record<string, any>;
}

export interface UserQueryParams {
  limit: number;
  offset: number;
  search?: string;
  role?: UserRole;
  status?: UserStatus;
  sortBy: 'firstName' | 'lastName' | 'email' | 'createdAt' | 'lastLogin';
  sortOrder: 'asc' | 'desc';
}

export interface UserCountParams {
  tenantId: string;
  search?: string;
  role?: UserRole;
  status?: UserStatus;
}

export interface LoginResponse {
  user: UserResponse;
  token: string;
  refreshToken: string;
  expiresIn: number;
}

export interface ChangePasswordData {
  currentPassword: string;
  newPassword: string;
  confirmPassword: string;
}