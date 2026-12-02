export interface AdminUser {
  id: number;
  name: string;
  email: string;
  role: string;
  createdAt: string;
}

export interface AuditLog {
  id: number;
  userId: number | null;
  name: string | null;
  email: string;
  action: string;
  ipAddress: string;
  eventTime: string;
}