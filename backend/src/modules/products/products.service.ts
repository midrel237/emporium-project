import {
  Injectable,
  NotFoundException,
  ForbiddenException,
  BadRequestException,
} from '@nestjs/common';
import { randomBytes } from 'crypto';
import { PrismaService } from '../../prisma/prisma.service';
import { AuditService } from '../audit/audit.service';
import { parseDecimalToMinor } from '../financial/commission.rules';
import {
  ListProductsQueryDto,
  CreateProductDto,
  UpdateProductDto,
  ProductStatusValue,
} from './dto/products.dto';
import { AuthenticatedUser } from '../../common/decorators/current-user.decorator';

const MODERATION_ONLY_STATUSES = new Set<ProductStatusValue>([
  'APPROVED',
  'REJECTED',
  'SUSPENDED',
]);

@Injectable()
export class ProductsService {
  constructor(
    private readonly prisma: PrismaService,
    private readonly auditService: AuditService,
  ) {}

  async listPublic(query: ListProductsQueryDto) {
    const page = query.page ?? 1;
    const limit = query.limit ?? 20;
    const skip = (page - 1) * limit;

    const where: Record<string, unknown> = {
      status: 'APPROVED',
      deletedAt: null,
    };

    if (query.categoryId) where.categoryId = query.categoryId;
    if (query.subcategoryId) where.subcategoryId = query.subcategoryId;
    if (query.q && query.q.trim().length > 0) {
      const term = query.q.trim();
      where.OR = [
        { title: { contains: term, mode: 'insensitive' } },
        { shortDescription: { contains: term, mode: 'insensitive' } },
        { tags: { some: { tag: { contains: term, mode: 'insensitive' } } } },
      ];
    }

    let orderBy: Record<string, 'asc' | 'desc'> = { salesCount: 'desc' };
    switch (query.sort) {
      case 'newest':
        orderBy = { createdAt: 'desc' };
        break;
      case 'price_asc':
        orderBy = { basePrice: 'asc' };
        break;
      case 'price_desc':
        orderBy = { basePrice: 'desc' };
        break;
      case 'rating':
        orderBy = { rating: 'desc' };
        break;
      default:
        orderBy = { salesCount: 'desc' };
    }

    const [items, total] = await this.prisma.$transaction([
      this.prisma.product.findMany({
        where,
        orderBy,
        skip,
        take: limit,
        include: {
          category: { select: { id: true, name: true, slug: true } },
          subcategory: { select: { id: true, name: true, slug: true } },
          sellerProfile: {
            select: {
              id: true,
              tier: true,
              isKycVerified: true,
              storefront: {
                select: { storeName: true, slug: true, country: true, countryFlag: true },
              },
            },
          },
          licenses: true,
          tags: true,
          images: { orderBy: { displayOrder: 'asc' } },
        },
      }),
      this.prisma.product.count({ where }),
    ]);

    return {
      data: items,
      meta: {
        page,
        limit,
        total,
        totalPages: Math.max(1, Math.ceil(total / limit)),
      },
    };
  }

  async getById(productId: string, caller?: AuthenticatedUser) {
    const product = await this.prisma.product.findUnique({
      where: { id: productId },
      include: {
        category: true,
        subcategory: true,
        sellerProfile: {
          select: {
            id: true,
            userId: true,
            tier: true,
            isKycVerified: true,
            storefront: {
              select: { storeName: true, slug: true, country: true, countryFlag: true },
            },
          },
        },
        licenses: true,
        versions: { orderBy: { createdAt: 'desc' } },
        tags: true,
        images: { orderBy: { displayOrder: 'asc' } },
        reviews: {
          orderBy: { createdAt: 'desc' },
          take: 25,
          select: {
            id: true,
            rating: true,
            comment: true,
            isVerifiedPurchase: true,
            helpfulCount: true,
            createdAt: true,
            user: {
              select: {
                profile: { select: { fullName: true, country: true, countryFlag: true } },
              },
            },
          },
        },
      },
    });

    if (!product || product.deletedAt !== null) {
      throw new NotFoundException('Product not found.');
    }

    // Buyers and unauthenticated visitors can NEVER inspect unpublished products
    if (product.status !== 'APPROVED') {
      const isOwner = caller && product.sellerProfile.userId === caller.userId;
      const isPrivileged =
        caller &&
        (caller.roles.includes('SUPER_ADMIN') || caller.roles.includes('MODERATOR'));
      if (!isOwner && !isPrivileged) {
        throw new NotFoundException('Product not found.');
      }
    }

    return product;
  }

  async create(user: AuthenticatedUser, dto: CreateProductDto) {
    const seller = await this.prisma.sellerProfile.findUnique({
      where: { userId: user.userId },
      select: { id: true },
    });

    if (!seller) {
      throw new ForbiddenException('Active seller profile required to publish products.');
    }

    const baseMinor = parseDecimalToMinor(dto.basePrice);
    if (dto.discountPrice !== undefined) {
      const discountMinor = parseDecimalToMinor(dto.discountPrice);
      if (discountMinor > baseMinor) {
        throw new BadRequestException('discountPrice cannot exceed basePrice.');
      }
    }

    const [category, subcategory] = await Promise.all([
      this.prisma.category.findUnique({ where: { id: dto.categoryId }, select: { id: true } }),
      this.prisma.subcategory.findUnique({
        where: { id: dto.subcategoryId },
        select: { id: true, categoryId: true },
      }),
    ]);

    if (!category || !subcategory || subcategory.categoryId !== category.id) {
      throw new BadRequestException('Invalid category or subcategory selection.');
    }

    const slugBase = dto.title
      .toLowerCase()
      .replace(/[^a-z0-9]+/g, '-')
      .replace(/^-|-$/g, '')
      .slice(0, 50) || 'product';
    const slug = `${slugBase}-${randomBytes(3).toString('hex')}`;

    // Sellers may only create DRAFT or PENDING_REVIEW products — never self-approve
    const safeStatus: ProductStatusValue =
      dto.initialStatus === 'PENDING_REVIEW' ? 'PENDING_REVIEW' : 'DRAFT';

    const uniqueTags = Array.from(
      new Set((dto.tags ?? []).map((t) => t.trim()).filter((t) => t.length > 0)),
    ).slice(0, 15);

    const product = await this.prisma.product.create({
      data: {
        sellerProfileId: seller.id,
        categoryId: dto.categoryId,
        subcategoryId: dto.subcategoryId,
        title: dto.title.trim(),
        slug,
        shortDescription: dto.shortDescription.trim(),
        fullDescription: dto.fullDescription.trim(),
        basePrice: dto.basePrice,
        discountPrice: dto.discountPrice ?? null,
        currency: dto.currency ?? 'USD',
        status: safeStatus,
        version: dto.version?.trim() || 'v1.0.0',
        fileFormat: dto.fileFormat.trim(),
        tags: uniqueTags.length
          ? { create: uniqueTags.map((tag) => ({ tag })) }
          : undefined,
      },
      include: { tags: true, category: true, subcategory: true },
    });

    await this.auditService.log({
      userId: user.userId,
      action: 'PRODUCT_CREATED',
      entityType: 'PRODUCT',
      entityId: product.id,
      details: { status: safeStatus, currency: product.currency },
    });

    return product;
  }

  async update(user: AuthenticatedUser, productId: string, dto: UpdateProductDto) {
    const product = await this.prisma.product.findUnique({
      where: { id: productId },
      include: { sellerProfile: { select: { userId: true } } },
    });

    if (!product || product.deletedAt !== null) {
      throw new NotFoundException('Product not found.');
    }

    const isOwner = product.sellerProfile.userId === user.userId;
    const isModeratorOrAdmin =
      user.roles.includes('SUPER_ADMIN') || user.roles.includes('MODERATOR');

    if (!isOwner && !isModeratorOrAdmin) {
      throw new ForbiddenException('You do not have permission to update this product.');
    }

    if (dto.status && MODERATION_ONLY_STATUSES.has(dto.status) && !isModeratorOrAdmin) {
      await this.auditService.log({
        userId: user.userId,
        action: 'PRODUCT_SELF_APPROVAL_BLOCKED',
        entityType: 'PRODUCT',
        entityId: productId,
        details: { attemptedStatus: dto.status },
      });
      throw new ForbiddenException(
        'Only moderators or administrators can approve, reject, or suspend products.',
      );
    }

    const effectiveBase = dto.basePrice ?? product.basePrice.toString();
    const effectiveDiscount = dto.discountPrice ?? product.discountPrice?.toString();
    if (effectiveDiscount !== undefined) {
      if (parseDecimalToMinor(effectiveDiscount) > parseDecimalToMinor(effectiveBase)) {
        throw new BadRequestException('discountPrice cannot exceed basePrice.');
      }
    }

    const data: Record<string, unknown> = {};
    if (dto.title !== undefined) data.title = dto.title.trim();
    if (dto.shortDescription !== undefined) data.shortDescription = dto.shortDescription.trim();
    if (dto.fullDescription !== undefined) data.fullDescription = dto.fullDescription.trim();
    if (dto.basePrice !== undefined) data.basePrice = dto.basePrice;
    if (dto.discountPrice !== undefined) data.discountPrice = dto.discountPrice;
    if (dto.version !== undefined) data.version = dto.version.trim();
    if (dto.fileFormat !== undefined) data.fileFormat = dto.fileFormat.trim();
    if (dto.changelog !== undefined) data.changelog = dto.changelog.trim();
    if (dto.status !== undefined) data.status = dto.status;

    const updated = await this.prisma.product.update({
      where: { id: productId },
      data,
    });

    await this.auditService.log({
      userId: user.userId,
      action: 'PRODUCT_UPDATED',
      entityType: 'PRODUCT',
      entityId: productId,
      details: { updatedFields: Object.keys(data), newStatus: updated.status },
    });

    return updated;
  }

  async softDelete(user: AuthenticatedUser, productId: string) {
    const product = await this.prisma.product.findUnique({
      where: { id: productId },
      include: { sellerProfile: { select: { userId: true } } },
    });

    if (!product || product.deletedAt !== null) {
      throw new NotFoundException('Product not found.');
    }

    const isOwner = product.sellerProfile.userId === user.userId;
    const isAdmin = user.roles.includes('SUPER_ADMIN');
    if (!isOwner && !isAdmin) {
      throw new ForbiddenException('You do not have permission to delete this product.');
    }

    // Soft-delete preserves historical order records and audit obligations
    const archived = await this.prisma.product.update({
      where: { id: productId },
      data: {
        deletedAt: new Date(),
        status: 'ARCHIVED',
      },
      select: { id: true, status: true, deletedAt: true },
    });

    await this.auditService.log({
      userId: user.userId,
      action: 'PRODUCT_ARCHIVED',
      entityType: 'PRODUCT',
      entityId: productId,
    });

    return { message: 'Product archived successfully.', product: archived };
  }
}
