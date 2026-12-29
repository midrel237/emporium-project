import { ConflictException, ForbiddenException, NotFoundException } from '@nestjs/common';
import { StorefrontsService } from './storefronts.service';
import { PrismaService } from '../../prisma/prisma.service';
import { AuditService } from '../audit/audit.service';
import { AuthenticatedUser } from '../../common/decorators/current-user.decorator';

describe('StorefrontsService', () => {
  let prisma: any;
  let auditService: { log: jest.Mock };
  let service: StorefrontsService;

  const owner: AuthenticatedUser = {
    userId: 'u-owner',
    email: 'owner@example.com',
    roles: ['SELLER'],
    permissions: [],
  };
  const stranger: AuthenticatedUser = {
    userId: 'u-other',
    email: 'other@example.com',
    roles: ['SELLER'],
    permissions: [],
  };

  beforeEach(() => {
    prisma = {
      storefront: { findUnique: jest.fn(), create: jest.fn(), update: jest.fn() },
      sellerProfile: { findUnique: jest.fn() },
    };
    auditService = { log: jest.fn().mockResolvedValue(undefined) };
    service = new StorefrontsService(
      prisma as unknown as PrismaService,
      auditService as unknown as AuditService,
    );
  });

  it('returns 404 for unpublished or soft-deleted storefronts', async () => {
    prisma.storefront.findUnique.mockResolvedValueOnce({
      id: 'st-1',
      isPublished: false,
      deletedAt: null,
    });
    await expect(service.getBySlug('hidden-store')).rejects.toThrow(NotFoundException);

    prisma.storefront.findUnique.mockResolvedValueOnce({
      id: 'st-1',
      isPublished: true,
      deletedAt: new Date(),
    });
    await expect(service.getBySlug('deleted-store')).rejects.toThrow(NotFoundException);
  });

  it('rejects duplicate slug on creation', async () => {
    prisma.sellerProfile.findUnique.mockResolvedValue({ id: 'sp-1', storefront: null });
    prisma.storefront.findUnique.mockResolvedValue({ id: 'existing' });

    await expect(
      service.create(owner, {
        storeName: 'Studio',
        slug: 'taken-slug',
        headline: 'H',
        bio: 'B',
        country: 'Cameroon',
        countryFlag: 'CM',
      }),
    ).rejects.toThrow(ConflictException);
  });

  it('blocks non-owners from modifying a storefront', async () => {
    prisma.storefront.findUnique.mockResolvedValue({
      id: 'st-1',
      slug: 'owner-store',
      deletedAt: null,
      sellerProfile: { userId: owner.userId },
    });

    await expect(
      service.update(stranger, 'st-1', { storeName: 'Hijacked' }),
    ).rejects.toThrow(ForbiddenException);
  });
});
