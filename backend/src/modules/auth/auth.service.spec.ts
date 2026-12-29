import { ConflictException, ForbiddenException, UnauthorizedException } from '@nestjs/common';
import { JwtService } from '@nestjs/jwt';
import { ConfigService } from '@nestjs/config';
import * as bcrypt from 'bcryptjs';
import { createHash, randomBytes } from 'crypto';
import { AuthService } from './auth.service';
import { PrismaService } from '../../prisma/prisma.service';
import { AuditService } from '../audit/audit.service';

describe('AuthService (security & session lifecycle)', () => {
  const testSigningKey = randomBytes(32).toString('hex');

  let prisma: any;
  let jwtService: JwtService;
  let configService: ConfigService;
  let auditService: { log: jest.Mock };
  let service: AuthService;

  beforeEach(() => {
    prisma = {
      user: {
        findUnique: jest.fn(),
        create: jest.fn(),
      },
      role: {
        upsert: jest.fn(),
      },
      sellerProfile: {
        create: jest.fn(),
      },
      userSession: {
        create: jest.fn(),
        findFirst: jest.fn(),
        updateMany: jest.fn(),
      },
      $transaction: jest.fn(async (cb: (tx: any) => Promise<any>) => cb(prisma)),
    };

    jwtService = new JwtService({ secret: testSigningKey });
    configService = {
      get: jest.fn((key: string) => {
        if (key === 'JWT_ACCESS_SECRET') return testSigningKey;
        if (key === 'NODE_ENV') return 'test';
        if (key === 'JWT_ACCESS_EXPIRES_IN') return '900';
        if (key === 'REFRESH_TOKEN_EXPIRES_DAYS') return '30';
        return undefined;
      }),
    } as unknown as ConfigService;

    auditService = { log: jest.fn().mockResolvedValue(undefined) };

    service = new AuthService(
      prisma as unknown as PrismaService,
      jwtService,
      configService,
      auditService as unknown as AuditService,
    );
  });

  it('blocks self-registration privilege escalation and writes audit log', async () => {
    await expect(
      service.register({
        email: 'attacker@example.com',
        password: 'StrongPassword123!',
        fullName: 'Bad Actor',
        accountType: 'SUPER_ADMIN' as any,
      }),
    ).rejects.toThrow(ForbiddenException);

    expect(prisma.user.create).not.toHaveBeenCalled();
    expect(auditService.log).toHaveBeenCalledWith(
      expect.objectContaining({ action: 'AUTH_PRIVILEGE_ESCALATION_BLOCKED' }),
    );
  });

  it('rejects duplicate email registration with ConflictException', async () => {
    prisma.user.findUnique.mockResolvedValue({ id: 'existing-user' });
    await expect(
      service.register({
        email: 'DUP@Example.com',
        password: 'StrongPassword123!',
        fullName: 'Existing User',
        accountType: 'BUYER',
      }),
    ).rejects.toThrow(ConflictException);
  });

  it('registers a SELLER with hashed password, BUYER+SELLER roles, storefront, and session', async () => {
    prisma.user.findUnique.mockResolvedValue(null);
    prisma.role.upsert
      .mockResolvedValueOnce({ id: 'role-buyer', name: 'BUYER' })
      .mockResolvedValueOnce({ id: 'role-seller', name: 'SELLER' });
    prisma.user.create.mockImplementation(async ({ data }: any) => {
      // Confirm plaintext password is never persisted
      expect(data.passwordHash).not.toBe('StrongPassword123!');
      expect(await bcrypt.compare('StrongPassword123!', data.passwordHash)).toBe(true);
      return {
        id: 'user-1',
        email: data.email,
        profile: { fullName: data.profile.create.fullName, country: 'Cameroon', countryFlag: 'CM' },
        userRoles: [{ role: { name: 'BUYER' } }, { role: { name: 'SELLER' } }],
      };
    });
    prisma.sellerProfile.create.mockResolvedValue({ id: 'seller-1' });
    prisma.userSession.create.mockResolvedValue({ id: 'session-1' });

    const res = await service.register({
      email: 'Creator@Example.com',
      password: 'StrongPassword123!',
      fullName: 'Ada Creator',
      accountType: 'SELLER',
    });

    expect(res.user.email).toBe('creator@example.com');
    expect(res.user.roles).toEqual(['BUYER', 'SELLER']);
    expect(res.accessToken).toBeDefined();
    expect(res.refreshToken).toBeDefined();
    expect(prisma.sellerProfile.create).toHaveBeenCalledTimes(1);
    expect(prisma.userSession.create).toHaveBeenCalledTimes(1);
  });

  it('rejects login with invalid password, suspended status, or soft-deleted account', async () => {
    const hash = await bcrypt.hash('CorrectHorseBattery9!', 4);

    // Bad password
    prisma.user.findUnique.mockResolvedValueOnce({
      id: 'u1',
      email: 'u1@example.com',
      status: 'ACTIVE',
      deletedAt: null,
      passwordHash: hash,
      userRoles: [],
    });
    await expect(
      service.login({ email: 'u1@example.com', password: 'WrongPassword1!' }),
    ).rejects.toThrow(UnauthorizedException);

    // Suspended
    prisma.user.findUnique.mockResolvedValueOnce({
      id: 'u1',
      email: 'u1@example.com',
      status: 'SUSPENDED',
      deletedAt: null,
      passwordHash: hash,
      userRoles: [],
    });
    await expect(
      service.login({ email: 'u1@example.com', password: 'CorrectHorseBattery9!' }),
    ).rejects.toThrow(UnauthorizedException);

    // Soft-deleted
    prisma.user.findUnique.mockResolvedValueOnce({
      id: 'u1',
      email: 'u1@example.com',
      status: 'ACTIVE',
      deletedAt: new Date(),
      passwordHash: hash,
      userRoles: [],
    });
    await expect(
      service.login({ email: 'u1@example.com', password: 'CorrectHorseBattery9!' }),
    ).rejects.toThrow(UnauthorizedException);
  });

  it('performs atomic refresh token rotation and rejects concurrent replay', async () => {
    const rawOld = 'old-refresh-token-value-for-unit-test';
    const oldHash = createHash('sha256').update(rawOld).digest('hex');

    prisma.userSession.findFirst.mockResolvedValue({
      id: 'sess-1',
      userAgent: 'jest',
      ipAddress: '127.0.0.1',
      user: {
        id: 'u1',
        email: 'u1@example.com',
        status: 'ACTIVE',
        deletedAt: null,
        userRoles: [{ role: { name: 'BUYER' } }],
      },
    });
    prisma.userSession.updateMany.mockResolvedValueOnce({ count: 1 });
    prisma.userSession.create.mockResolvedValueOnce({ id: 'sess-2' });

    const rotated = await service.refresh({ refreshToken: rawOld });
    expect(rotated.accessToken).toBeDefined();
    expect(rotated.refreshToken).not.toBe(rawOld);
    expect(prisma.userSession.findFirst).toHaveBeenCalledWith(
      expect.objectContaining({
        where: expect.objectContaining({ refreshTokenHash: oldHash, isRevoked: false }),
      }),
    );

    // Simulate concurrent replay losing conditional updateMany race (count = 0)
    prisma.userSession.updateMany.mockResolvedValueOnce({ count: 0 });
    await expect(service.refresh({ refreshToken: rawOld })).rejects.toThrow(UnauthorizedException);
    expect(auditService.log).toHaveBeenCalledWith(
      expect.objectContaining({ action: 'AUTH_REFRESH_REJECTED' }),
    );
  });

  it('revokes all active sessions on logout', async () => {
    prisma.userSession.updateMany.mockResolvedValue({ count: 2 });
    const res = await service.logout('user-42', { ipAddress: '127.0.0.1' });
    expect(res.message).toBe('Successfully logged out.');
    expect(prisma.userSession.updateMany).toHaveBeenCalledWith({
      where: { userId: 'user-42', isRevoked: false },
      data: { isRevoked: true },
    });
  });

  it('returns sellerProfile and deduplicated permissions from getMe', async () => {
    prisma.user.findUnique.mockResolvedValue({
      id: 'u1',
      email: 'seller@example.com',
      status: 'ACTIVE',
      deletedAt: null,
      profile: { fullName: 'Ada' },
      userRoles: [
        { role: { name: 'BUYER', permissions: [{ permission: { slug: 'catalog.read' } }] } },
        {
          role: {
            name: 'SELLER',
            permissions: [
              { permission: { slug: 'catalog.read' } },
              { permission: { slug: 'products.create' } },
            ],
          },
        },
      ],
      sellerProfile: { id: 'sp-1', tier: 'FREE', storefront: { slug: 'ada-studio' } },
    });

    const me = await service.getMe('u1');
    expect(me.roles).toEqual(['BUYER', 'SELLER']);
    expect(me.permissions).toEqual(['catalog.read', 'products.create']);
    expect(me.sellerProfile).toEqual({ id: 'sp-1', tier: 'FREE', storefront: { slug: 'ada-studio' } });
  });
});
