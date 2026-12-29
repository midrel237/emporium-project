import { Injectable, Logger } from '@nestjs/common';
import { PrismaService } from '../../prisma/prisma.service';

export interface AuditLogInput {
  userId?: string | null;
  action: string;
  entityType: string;
  entityId?: string | null;
  details?: Record<string, unknown>;
  ipAddress?: string;
  userAgent?: string;
}

const REDACTED_KEYS = new Set([
  'password',
  'passwordHash',
  'accessToken',
  'refreshToken',
  'refreshTokenHash',
  'authorization',
  'cookie',
  'secret',
  'apiKey',
]);

@Injectable()
export class AuditService {
  private readonly logger = new Logger(AuditService.name);

  constructor(private readonly prisma: PrismaService) {}

  sanitize(details?: Record<string, unknown>): string | null {
    if (!details) return null;
    const clean: Record<string, unknown> = {};
    for (const [key, value] of Object.entries(details)) {
      if (REDACTED_KEYS.has(key) || /password|token|secret|authorization/i.test(key)) {
        clean[key] = '[REDACTED]';
      } else {
        clean[key] = value;
      }
    }
    return JSON.stringify(clean);
  }

  async log(input: AuditLogInput): Promise<void> {
    try {
      await this.prisma.auditLog.create({
        data: {
          userId: input.userId ?? null,
          action: input.action,
          entityType: input.entityType,
          entityId: input.entityId ?? null,
          details: this.sanitize(input.details),
          ipAddress: input.ipAddress ?? null,
          userAgent: input.userAgent ?? null,
        },
      });
    } catch (err) {
      // Never leak secrets or fail critical user logout flows on audit write error, but log clearly
      this.logger.warn(`Audit log write skipped (${input.action}): ${(err as Error).message}`);
    }
  }
}
