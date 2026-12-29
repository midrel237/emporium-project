import { AuditService } from './audit.service';
import { PrismaService } from '../../prisma/prisma.service';

describe('AuditService', () => {
  it('redacts sensitive keys before persisting audit details', () => {
    const service = new AuditService({} as PrismaService);
    const sanitized = service.sanitize({
      email: 'ada@example.com',
      password: 'plaintext-input',
      refreshToken: 'rt-value',
      accessToken: 'at-value',
      authorization: 'Bearer xyz',
      apiSecret: 's-value',
      accountType: 'SELLER',
    });

    const parsed = JSON.parse(sanitized!);
    expect(parsed.email).toBe('ada@example.com');
    expect(parsed.accountType).toBe('SELLER');
    expect(parsed.password).toBe('[REDACTED]');
    expect(parsed.refreshToken).toBe('[REDACTED]');
    expect(parsed.accessToken).toBe('[REDACTED]');
    expect(parsed.authorization).toBe('[REDACTED]');
    expect(parsed.apiSecret).toBe('[REDACTED]');
  });

  it('never throws if audit log persistence fails', async () => {
    const prisma = {
      auditLog: {
        create: jest.fn().mockRejectedValue(new Error('DB temporarily unavailable')),
      },
    };
    const service = new AuditService(prisma as unknown as PrismaService);
    await expect(
      service.log({ action: 'TEST_ACTION', entityType: 'USER' }),
    ).resolves.toBeUndefined();
  });
});
