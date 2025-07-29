// apps/api/src/repositories/UserRepository.ts

import { 
  User, 
  UserWithPassword, 
  CreateUserData, 
  UpdateUserData, 
  UserQueryParams, 
  UserCountParams 
} from '../types/user.types';

export interface IUserRepository {
  // Read operations
  findMany(params: UserQueryParams & { tenantId: string }): Promise<User[]>;
  count(params: UserCountParams): Promise<number>;
  findById(id: string, tenantId: string): Promise<User | null>;
  findByIdWithPassword(id: string, tenantId: string): Promise<UserWithPassword | null>;
  findByEmail(email: string, tenantId?: string): Promise<User | null>;
  findByEmailWithPassword(email: string, tenantId?: string): Promise<UserWithPassword | null>;
  
  // Write operations
  create(data: CreateUserData & { tenantId: string; password: string }): Promise<User>;
  update(id: string, data: UpdateUserData, tenantId: string): Promise<User>;
  updatePassword(id: string, hashedPassword: string, tenantId: string): Promise<void>;
  updateLastLogin(id: string, tenantId: string): Promise<void>;
  softDelete(id: string, tenantId: string): Promise<void>;
  
  // Additional operations
  updateEmailVerification(id: string, verified: boolean, tenantId: string): Promise<void>;
  bulkUpdateStatus(userIds: string[], status: string, tenantId: string): Promise<void>;
  getStats(tenantId: string): Promise<UserStats>;
}

export interface UserStats {
  total: number;
  active: number;
  inactive: number;
  suspended: number;
  pending: number;
  byRole: Record<string, number>;
  recentLogins: number; // last 30 days
}

export class UserRepository implements IUserRepository {
  // Mock data storage - replace with real database (Prisma, TypeORM, etc)
  private users: UserWithPassword[] = [
    {
      id: '1',
      tenantId: 'tenant-1',
      email: 'admin@example.com',
      password: '$2b$10$hashedpassword123',
      firstName: 'Admin',
      lastName: 'User',
      role: 'admin',
      phone: '+1234567890',
      avatar: 'https://example.com/avatar.jpg',
      timezone: 'UTC',
      locale: 'en-US',
      status: 'active',
      emailVerified: true,
      lastLogin: new Date('2024-01-15'),
      metadata: { source: 'seed' },
      createdAt: new Date('2024-01-01'),
      updatedAt: new Date('2024-01-15'),
      deletedAt: undefined
    },
    {
      id: '2',
      tenantId: 'tenant-1',
      email: 'user@example.com',
      password: '$2b$10$hashedpassword456',
      firstName: 'Regular',
      lastName: 'User',
      role: 'user',
      timezone: 'America/Sao_Paulo',
      locale: 'pt-BR',
      status: 'active',
      emailVerified: false,
      metadata: {},
      createdAt: new Date('2024-01-02'),
      updatedAt: new Date('2024-01-10'),
      deletedAt: undefined
    },
    {
      id: '3',
      tenantId: 'tenant-2',
      email: 'manager@company.com',
      password: '$2b$10$hashedpassword789',
      firstName: 'Manager',
      lastName: 'Example',
      role: 'manager',
      phone: '+5511999999999',
      timezone: 'America/Sao_Paulo',
      locale: 'pt-BR',
      status: 'active',
      emailVerified: true,
      lastLogin: new Date('2024-01-20'),
      metadata: { department: 'sales' },
      createdAt: new Date('2024-01-05'),
      updatedAt: new Date('2024-01-20'),
      deletedAt: undefined
    }
  ];

  async findMany(params: UserQueryParams & { tenantId: string }): Promise<User[]> {
    let filteredUsers = this.users.filter(user => 
      user.tenantId === params.tenantId && 
      !user.deletedAt
    );

    // Apply search filter
    if (params.search) {
      const searchTerm = params.search.toLowerCase();
      filteredUsers = filteredUsers.filter(user =>
        user.email.toLowerCase().includes(searchTerm) ||
        user.firstName.toLowerCase().includes(searchTerm) ||
        user.lastName.toLowerCase().includes(searchTerm)
      );
    }

    // Apply role filter
    if (params.role) {
      filteredUsers = filteredUsers.filter(user => user.role === params.role);
    }

    // Apply status filter
    if (params.status) {
      filteredUsers = filteredUsers.filter(user => user.status === params.status);
    }

    // Apply sorting
    filteredUsers.sort((a, b) => {
      let aValue: any;
      let bValue: any;

      switch (params.sortBy) {
        case 'firstName':
          aValue = a.firstName;
          bValue = b.firstName;
          break;
        case 'lastName':
          aValue = a.lastName;
          bValue = b.lastName;
          break;
        case 'email':
          aValue = a.email;
          bValue = b.email;
          break;
        case 'lastLogin':
          aValue = a.lastLogin || new Date(0);
          bValue = b.lastLogin || new Date(0);
          break;
        case 'createdAt':
        default:
          aValue = a.createdAt;
          bValue = b.createdAt;
          break;
      }

      if (aValue < bValue) return params.sortOrder === 'asc' ? -1 : 1;
      if (aValue > bValue) return params.sortOrder === 'asc' ? 1 : -1;
      return 0;
    });

    // Apply pagination
    const startIndex = params.offset;
    const endIndex = startIndex + params.limit;
    
    return filteredUsers.slice(startIndex, endIndex).map(this.sanitizeUser);
  }

  async count(params: UserCountParams): Promise<number> {
    let filteredUsers = this.users.filter(user => 
      user.tenantId === params.tenantId && 
      !user.deletedAt
    );

    if (params.search) {
      const searchTerm = params.search.toLowerCase();
      filteredUsers = filteredUsers.filter(user =>
        user.email.toLowerCase().includes(searchTerm) ||
        user.firstName.toLowerCase().includes(searchTerm) ||
        user.lastName.toLowerCase().includes(searchTerm)
      );
    }

    if (params.role) {
      filteredUsers = filteredUsers.filter(user => user.role === params.role);
    }

    if (params.status) {
      filteredUsers = filteredUsers.filter(user => user.status === params.status);
    }

    return filteredUsers.length;
  }

  async findById(id: string, tenantId: string): Promise<User | null> {
    const user = this.users.find(u => 
      u.id === id && 
      u.tenantId === tenantId && 
      !u.deletedAt
    );

    return user ? this.sanitizeUser(user) : null;
  }

  async findByIdWithPassword(id: string, tenantId: string): Promise<UserWithPassword | null> {
    const user = this.users.find(u => 
      u.id === id && 
      u.tenantId === tenantId && 
      !u.deletedAt
    );

    return user || null;
  }

  async findByEmail(email: string, tenantId?: string): Promise<User | null> {
    const user = this.users.find(u => {
      const emailMatch = u.email.toLowerCase() === email.toLowerCase();
      const tenantMatch = !tenantId || u.tenantId === tenantId;
      const notDeleted = !u.deletedAt;
      
      return emailMatch && tenantMatch && notDeleted;
    });

    return user ? this.sanitizeUser(user) : null;
  }

  async findByEmailWithPassword(email: string, tenantId?: string): Promise<UserWithPassword | null> {
    const user = this.users.find(u => {
      const emailMatch = u.email.toLowerCase() === email.toLowerCase();
      const tenantMatch = !tenantId || u.tenantId === tenantId;
      const notDeleted = !u.deletedAt;
      
      return emailMatch && tenantMatch && notDeleted;
    });

    return user || null;
  }

  async create(data: CreateUserData & { tenantId: string; password: string }): Promise<User> {
    const newUser: UserWithPassword = {
      id: this.generateId(),
      tenantId: data.tenantId,
      email: data.email.toLowerCase(),
      password: data.password,
      firstName: data.firstName,
      lastName: data.lastName,
      role: data.role || 'user',
      phone: data.phone,
      avatar: data.avatar,
      timezone: data.timezone || 'UTC',
      locale: data.locale || 'en-US',
      status: 'active',
      emailVerified: false,
      metadata: data.metadata || {},
      createdAt: new Date(),
      updatedAt: new Date(),
      deletedAt: undefined
    };

    this.users.push(newUser);
    return this.sanitizeUser(newUser);
  }

  async update(id: string, data: UpdateUserData, tenantId: string): Promise<User> {
    const userIndex = this.users.findIndex(u => 
      u.id === id && 
      u.tenantId === tenantId && 
      !u.deletedAt
    );

    if (userIndex === -1) {
      throw new Error('User not found');
    }

    const user = this.users[userIndex];
    
    // Update only provided fields
    if (data.email !== undefined) user.email = data.email.toLowerCase();
    if (data.firstName !== undefined) user.firstName = data.firstName;
    if (data.lastName !== undefined) user.lastName = data.lastName;
    if (data.role !== undefined) user.role = data.role;
    if (data.phone !== undefined) user.phone = data.phone;
    if (data.avatar !== undefined) user.avatar = data.avatar;
    if (data.timezone !== undefined) user.timezone = data.timezone;
    if (data.locale !== undefined) user.locale = data.locale;
    if (data.status !== undefined) user.status = data.status;
    if (data.metadata !== undefined) {
      user.metadata = { ...user.metadata, ...data.metadata };
    }
    
    user.updatedAt = new Date();

    return this.sanitizeUser(user);
  }

  async updatePassword(id: string, hashedPassword: string, tenantId: string): Promise<void> {
    const user = this.users.find(u => 
      u.id === id && 
      u.tenantId === tenantId && 
      !u.deletedAt
    );

    if (!user) {
      throw new Error('User not found');
    }

    user.password = hashedPassword;
    user.updatedAt = new Date();
  }

  async updateLastLogin(id: string, tenantId: string): Promise<void> {
    const user = this.users.find(u => 
      u.id === id && 
      u.tenantId === tenantId && 
      !u.deletedAt
    );

    if (user) {
      user.lastLogin = new Date();
      user.updatedAt = new Date();
    }
  }

  async updateEmailVerification(id: string, verified: boolean, tenantId: string): Promise<void> {
    const user = this.users.find(u => 
      u.id === id && 
      u.tenantId === tenantId && 
      !u.deletedAt
    );

    if (user) {
      user.emailVerified = verified;
      user.updatedAt = new Date();
    }
  }

  async softDelete(id: string, tenantId: string): Promise<void> {
    const user = this.users.find(u => 
      u.id === id && 
      u.tenantId === tenantId && 
      !u.deletedAt
    );

    if (user) {
      user.deletedAt = new Date();
      user.status = 'inactive';
      user.updatedAt = new Date();
    }
  }

  async bulkUpdateStatus(userIds: string[], status: string, tenantId: string): Promise<void> {
    this.users.forEach(user => {
      if (
        userIds.includes(user.id) && 
        user.tenantId === tenantId && 
        !user.deletedAt
      ) {
        user.status = status as any;
        user.updatedAt = new Date();
      }
    });
  }

  async getStats(tenantId: string): Promise<UserStats> {
    const tenantUsers = this.users.filter(u => 
      u.tenantId === tenantId && 
      !u.deletedAt
    );

    const stats: UserStats = {
      total: tenantUsers.length,
      active: tenantUsers.filter(u => u.status === 'active').length,
      inactive: tenantUsers.filter(u => u.status === 'inactive').length,
      suspended: tenantUsers.filter(u => u.status === 'suspended').length,
      pending: tenantUsers.filter(u => u.status === 'pending').length,
      byRole: {},
      recentLogins: 0
    };

    // Count by role
    tenantUsers.forEach(user => {
      stats.byRole[user.role] = (stats.byRole[user.role] || 0) + 1;
    });

    // Count recent logins (last 30 days)
    const thirtyDaysAgo = new Date();
    thirtyDaysAgo.setDate(thirtyDaysAgo.getDate() - 30);
    
    stats.recentLogins = tenantUsers.filter(user => 
      user.lastLogin && user.lastLogin > thirtyDaysAgo
    ).length;

    return stats;
  }

  // Helper methods
  private sanitizeUser(user: UserWithPassword): User {
    const { password, deletedAt, ...sanitizedUser } = user;
    return sanitizedUser;
  }

  private generateId(): string {
    return `user_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`;
  }

  // === METHODS FOR DATABASE INTEGRATION ===
  // Uncomment and implement when connecting to real database

  /*
  // Prisma example methods
  async findManyWithPrisma(params: UserQueryParams & { tenantId: string }): Promise<User[]> {
    const where: Prisma.UserWhereInput = {
      tenantId: params.tenantId,
      deletedAt: null
    };

    if (params.search) {
      where.OR = [
        { email: { contains: params.search, mode: 'insensitive' } },
        { firstName: { contains: params.search, mode: 'insensitive' } },
        { lastName: { contains: params.search, mode: 'insensitive' } }
      ];
    }

    if (params.role) where.role = params.role;
    if (params.status) where.status = params.status;

    return this.prisma.user.findMany({
      where,
      take: params.limit,
      skip: params.offset,
      orderBy: { [params.sortBy]: params.sortOrder },
      select: {
        id: true,
        tenantId: true,
        email: true,
        firstName: true,
        lastName: true,
        role: true,
        phone: true,
        avatar: true,
        timezone: true,
        locale: true,
        status: true,
        emailVerified: true,
        lastLogin: true,
        metadata: true,
        createdAt: true,
        updatedAt: true
      }
    });
  }

  async createWithPrisma(data: CreateUserData & { tenantId: string; password: string }): Promise<User> {
    return this.prisma.user.create({
      data,
      select: {
        id: true,
        tenantId: true,
        email: true,
        firstName: true,
        lastName: true,
        role: true,
        phone: true,
        avatar: true,
        timezone: true,
        locale: true,
        status: true,
        emailVerified: true,
        lastLogin: true,
        metadata: true,
        createdAt: true,
        updatedAt: true
      }
    });
  }
  */

  // === UTILITY METHODS ===

  // Method to add mock users for testing
  addMockUser(user: Partial<UserWithPassword>): void {
    const mockUser: UserWithPassword = {
      id: this.generateId(),
      tenantId: user.tenantId || 'default',
      email: user.email || 'test@example.com',
      password: user.password || '$2b$10$mockpassword',
      firstName: user.firstName || 'Test',
      lastName: user.lastName || 'User',
      role: user.role || 'user',
      timezone: user.timezone || 'UTC',
      locale: user.locale || 'en-US',
      status: user.status || 'active',
      emailVerified: user.emailVerified || false,
      metadata: user.metadata || {},
      createdAt: user.createdAt || new Date(),
      updatedAt: user.updatedAt || new Date(),
      deletedAt: user.deletedAt
    };

    this.users.push(mockUser);
  }

  // Method to clear all mock data (useful for testing)
  clearMockData(): void {
    this.users = [];
  }

  // Method to get all users (for debugging)
  getAllUsers(): UserWithPassword[] {
    return [...this.users];
  }

  // Method to reset to initial mock data
  resetToDefaultData(): void {
    this.users = [
      {
        id: '1',
        tenantId: 'tenant-1',
        email: 'admin@example.com',
        password: '$2b$10$hashedpassword123',
        firstName: 'Admin',
        lastName: 'User',
        role: 'admin',
        phone: '+1234567890',
        avatar: 'https://example.com/avatar.jpg',
        timezone: 'UTC',
        locale: 'en-US',
        status: 'active',
        emailVerified: true,
        lastLogin: new Date('2024-01-15'),
        metadata: { source: 'seed' },
        createdAt: new Date('2024-01-01'),
        updatedAt: new Date('2024-01-15'),
        deletedAt: undefined
      },
      {
        id: '2',
        tenantId: 'tenant-1',
        email: 'user@example.com',
        password: '$2b$10$hashedpassword456',
        firstName: 'Regular',
        lastName: 'User',
        role: 'user',
        timezone: 'America/Sao_Paulo',
        locale: 'pt-BR',
        status: 'active',
        emailVerified: false,
        metadata: {},
        createdAt: new Date('2024-01-02'),
        updatedAt: new Date('2024-01-10'),
        deletedAt: undefined
      }
    ];
  }
}