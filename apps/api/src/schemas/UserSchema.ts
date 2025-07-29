// apps/api/src/schemas/user.schemas.ts

import { z } from 'zod';
import { 
  PASSWORD_REGEX, 
  NAME_REGEX, 
  PHONE_REGEX,
  URL_REGEX,
  PASSWORD_MIN_LENGTH, 
  PASSWORD_MAX_LENGTH,
  NAME_MAX_LENGTH,
  NAME_MIN_LENGTH,
  EMAIL_MAX_LENGTH,
  MAX_PAGE_SIZE,
  DEFAULT_PAGE_SIZE,
  USER_ROLES,
  USER_STATUSES,
  USER_SORT_FIELDS,
  SORT_ORDERS,
  DEFAULT_TIMEZONE,
  DEFAULT_LOCALE,
  SUPPORTED_LOCALES,
  SUPPORTED_TIMEZONES
} from '../constants/validation.constants';

// Base user validation schemas
export const EmailSchema = z.string()
  .email('Invalid email format')
  .toLowerCase()
  .max(EMAIL_MAX_LENGTH, `Email must be less than ${EMAIL_MAX_LENGTH} characters`);

export const PasswordSchema = z.string()
  .min(PASSWORD_MIN_LENGTH, `Password must be at least ${PASSWORD_MIN_LENGTH} characters`)
  .max(PASSWORD_MAX_LENGTH, `Password must be less than ${PASSWORD_MAX_LENGTH} characters`)
  .regex(
    PASSWORD_REGEX, 
    'Password must contain at least one uppercase letter, one lowercase letter, one number and one special character'
  );

export const NameSchema = z.string()
  .min(NAME_MIN_LENGTH, 'Name is required')
  .max(NAME_MAX_LENGTH, `Name must be less than ${NAME_MAX_LENGTH} characters`)
  .regex(NAME_REGEX, 'Name can only contain letters, spaces, apostrophes and hyphens')
  .transform(val => val.trim());

export const PhoneSchema = z.string()
  .regex(PHONE_REGEX, 'Invalid phone number format')
  .optional()
  .or(z.literal(''));

export const AvatarSchema = z.string()
  .regex(URL_REGEX, 'Invalid avatar URL')
  .optional()
  .or(z.literal(''));

export const TimezoneSchema = z.string()
  .refine(
    (val) => SUPPORTED_TIMEZONES.includes(val as any) || val === DEFAULT_TIMEZONE,
    'Invalid timezone'
  )
  .default(DEFAULT_TIMEZONE);

export const LocaleSchema = z.string()
  .refine(
    (val) => SUPPORTED_LOCALES.includes(val as any) || val === DEFAULT_LOCALE,
    'Invalid locale'
  )
  .default(DEFAULT_LOCALE);

export const RoleSchema = z.enum(USER_ROLES).default('user');

export const StatusSchema = z.enum(USER_STATUSES);

// Main CRUD schemas
export const CreateUserSchema = z.object({
  email: EmailSchema,
  password: PasswordSchema,
  firstName: NameSchema,
  lastName: NameSchema,
  role: RoleSchema,
  phone: PhoneSchema,
  avatar: AvatarSchema,
  timezone: TimezoneSchema,
  locale: LocaleSchema,
  metadata: z.record(z.string(), z.any()).optional()
}).strict();

export const UpdateUserSchema = z.object({
  email: EmailSchema.optional(),
  firstName: NameSchema.optional(),
  lastName: NameSchema.optional(),
  role: RoleSchema.optional(),
  phone: PhoneSchema,
  avatar: AvatarSchema,
  timezone: TimezoneSchema.optional(),
  locale: LocaleSchema.optional(),
  status: StatusSchema.optional(),
  metadata: z.record(z.string(), z.any()).optional()
}).strict();

// Profile-specific schema (users can't change their own role)
export const UpdateProfileSchema = UpdateUserSchema.omit({ 
  role: true, 
  status: true 
});

// Password change schema
export const ChangePasswordSchema = z.object({
  currentPassword: z.string().min(1, 'Current password is required'),
  newPassword: PasswordSchema,
  confirmPassword: z.string()
}).refine(
  data => data.newPassword === data.confirmPassword, 
  {
    message: "Passwords don't match",
    path: ["confirmPassword"]
  }
).strict();

// Login schema
export const LoginSchema = z.object({
  email: EmailSchema,
  password: z.string().min(1, 'Password is required')
}).strict();

// Query parameters schema
export const GetUsersQuerySchema = z.object({
  limit: z.coerce.number()
    .int('Limit must be an integer')
    .min(1, 'Limit must be at least 1')
    .max(MAX_PAGE_SIZE, `Limit must be less than ${MAX_PAGE_SIZE}`)
    .default(DEFAULT_PAGE_SIZE),
  
  offset: z.coerce.number()
    .int('Offset must be an integer')
    .min(0, 'Offset must be non-negative')
    .default(0),
  
  search: z.string()
    .min(1, 'Search term must not be empty')
    .max(100, 'Search term too long')
    .optional()
    .transform(val => val?.trim()),
  
  role: z.enum(USER_ROLES).optional(),
  
  status: z.enum(USER_STATUSES).optional(),
  
  sortBy: z.enum(USER_SORT_FIELDS).default('createdAt'),
  
  sortOrder: z.enum(SORT_ORDERS).default('desc')
}).strict();

// Password reset schemas
export const ForgotPasswordSchema = z.object({
  email: EmailSchema
}).strict();

export const ResetPasswordSchema = z.object({
  token: z.string().min(1, 'Reset token is required'),
  newPassword: PasswordSchema,
  confirmPassword: z.string()
}).refine(
  data => data.newPassword === data.confirmPassword,
  {
    message: "Passwords don't match",
    path: ["confirmPassword"]
  }
).strict();

// Email verification schema
export const VerifyEmailSchema = z.object({
  token: z.string().min(1, 'Verification token is required')
}).strict();

// Resend verification email schema
export const ResendVerificationSchema = z.object({
  email: EmailSchema
}).strict();

// Bulk operations schema
export const BulkUpdateUsersSchema = z.object({
  userIds: z.array(z.string().uuid('Invalid user ID format')).min(1, 'At least one user ID is required'),
  operation: z.enum(['activate', 'deactivate', 'suspend', 'delete']),
  reason: z.string().max(500, 'Reason too long').optional()
}).strict();

// User invitation schema
export const InviteUserSchema = z.object({
  email: EmailSchema,
  role: RoleSchema,
  firstName: NameSchema.optional(),
  lastName: NameSchema.optional(),
  message: z.string().max(1000, 'Message too long').optional()
}).strict();

// User search/filter schema (more advanced)
export const UserFilterSchema = z.object({
  roles: z.array(z.enum(USER_ROLES)).optional(),
  statuses: z.array(z.enum(USER_STATUSES)).optional(),
  createdAfter: z.coerce.date().optional(),
  createdBefore: z.coerce.date().optional(),
  lastLoginAfter: z.coerce.date().optional(),
  lastLoginBefore: z.coerce.date().optional(),
  emailVerified: z.coerce.boolean().optional(),
  hasPhone: z.coerce.boolean().optional()
}).strict();

// Export types inferred from schemas
export type CreateUserInput = z.infer<typeof CreateUserSchema>;
export type UpdateUserInput = z.infer<typeof UpdateUserSchema>;
export type UpdateProfileInput = z.infer<typeof UpdateProfileSchema>;
export type ChangePasswordInput = z.infer<typeof ChangePasswordSchema>;
export type LoginInput = z.infer<typeof LoginSchema>;
export type GetUsersQueryInput = z.infer<typeof GetUsersQuerySchema>;
export type BulkUpdateUsersInput = z.infer<typeof BulkUpdateUsersSchema>;
export type InviteUserInput = z.infer<typeof InviteUserSchema>;
export type UserFilterInput = z.infer<typeof UserFilterSchema>;