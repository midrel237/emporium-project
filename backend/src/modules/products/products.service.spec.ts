import { BadRequestException, ForbiddenException, NotFoundException } from '@nestjs/common';
import { ProductsService } from './products.service';
import { PrismaService } from '../../prisma/prisma.service';
import { AuditService } from '../audit/audit.service';
import { AuthenticatedUser } from '../../common/decorators/current-user.decorator';

describe('ProductsService (visibility, ownership & moderation)', () => {
  let prisma: any;
  let auditService: { log: jest.Mock };
  let service: ProductsService;

  const owner: AuthenticatedUser = {
    userId: 'seller-user-1',
    email: 'owner@example.com',
    roles: ['BUYER', 'SELLER'],
    permissions: [],
  };
  const stranger: AuthenticatedUser = {
    userId: 'other-user',
    email: 'stranger@example.com',
    roles: ['BUYER', 'SELLER'],
    permissions: [],
  };
  const moderator: AuthenticatedUser = {
    userId: 'mod-1',
    email: 'mod@example.com',
    roles: ['MODERATOR'],
    permissions: [],
  };

  beforeEach(() => {
    prisma = {
      product: {
        findUnique: jest.fn(),
        findMany: jest.fn(),
        count: jest.fn(),
        create: jest.fn(),
        update: jest.fn(),
      },
      sellerProfile: { findUnique: jest.fn() },
      category: { findUnique: jest.fn() },
      subcategory: { findUnique: jest.fn() },
      $transaction: jest.fn((ops: any[]) => Promise.all(ops)),
    };
    auditService = { log: jest.fn().mockResolvedValue(undefined) };
    service = new ProductsService(
      prisma as unknown as PrismaService,
      auditService as unknown as AuditService,
    );
  });

  it('hides unpublished products from anonymous visitors and buyers', async () => {
    prisma.product.findUnique.mockResolvedValue({
      id: 'prod-1',
      status: 'DRAFT',
      deletedAt: null,
      sellerProfile: { userId: owner.userId },
    });

    await expect(service.getById('prod-1', undefined)).rejects.toThrow(NotFoundException);
    await expect(service.getById('prod-1', stranger)).rejects.toThrow(NotFoundException);
  });

  it('allows owning seller and moderator to inspect unpublished products', async () => {
    const draft = {
      id: 'prod-1',
      status: 'PENDING_REVIEW',
      deletedAt: null,
      sellerProfile: { userId: owner.userId },
    };
    prisma.product.findUnique.mockResolvedValue(draft);

    await expect(service.getById('prod-1', owner)).resolves.toBe(draft);
    await expect(service.getById('prod-1', moderator)).resolves.toBe(draft);
  });

  it('rejects discountPrice exceeding basePrice on creation', async () => {
    prisma.sellerProfile.findUnique.mockResolvedValue({ id: 'sp-1' });
    await expect(
      service.create(owner, {
        title: 'Kit',
        shortDescription: 'Short',
        fullDescription: 'Full',
        categoryId: 'cat-1',
        subcategoryId: 'sub-1',
        basePrice: '20.0000',
        discountPrice: '25.0000',
        fileFormat: 'ZIP',
      }),
    ).rejects.toThrow(BadRequestException);
  });

  it('blocks sellers from self-approving, rejecting, or suspending products', async () => {
    prisma.product.findUnique.mockResolvedValue({
      id: 'prod-1',
      status: 'PENDING_REVIEW',
      deletedAt: null,
      basePrice: '50.0000',
      discountPrice: null,
      sellerProfile: { userId: owner.userId },
    });

    for (const status of ['APPROVED', 'REJECTED', 'SUSPENDED'] as const) {
      await expect(service.update(owner, 'prod-1', { status })).rejects.toThrow(ForbiddenException);
    }
    expect(auditService.log).toHaveBeenCalledWith(
      expect.objectContaining({ action: 'PRODUCT_SELF_APPROVAL_BLOCKED' }),
    );
  });

  it('blocks non-owners from updating or soft-deleting another seller product', async () => {
    prisma.product.findUnique.mockResolvedValue({
      id: 'prod-1',
      status: 'APPROVED',
      deletedAt: null,
      basePrice: '50.0000',
      discountPrice: null,
      sellerProfile: { userId: owner.userId },
    });

    await expect(service.update(stranger, 'prod-1', { title: 'Hijack' })).rejects.toThrow(
      ForbiddenException,
    );
    await expect(service.softDelete(stranger, 'prod-1')).rejects.toThrow(ForbiddenException);
  });

  it('soft-deletes by marking ARCHIVED and setting deletedAt', async () => {
    prisma.product.findUnique.mockResolvedValue({
      id: 'prod-1',
      status: 'APPROVED',
      deletedAt: null,
      sellerProfile: { userId: owner.userId },
    });
    prisma.product.update.mockResolvedValue({
      id: 'prod-1',
      status: 'ARCHIVED',
      deletedAt: new Date(),
    });

    const result = await service.softDelete(owner, 'prod-1');
    expect(result.product.status).toBe('ARCHIVED');
    expect(prisma.product.update).toHaveBeenCalledWith(
      expect.objectContaining({
        where: { id: 'prod-1' },
        data: expect.objectContaining({ status: 'ARCHIVED', deletedAt: expect.any(Date) }),
      }),
    );
  });
});
