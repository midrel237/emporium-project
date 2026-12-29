import {
  Injectable,
  NotFoundException,
  ConflictException,
  ForbiddenException,
} from '@nestjs/common';
import { PrismaService } from '../../prisma/prisma.service';
import { AuditService } from '../audit/audit.service';
import { CreateStorefrontDto, UpdateStorefrontDto } from './dto/storefronts.dto';
import { AuthenticatedUser } from '../../common/decorators/current-user.decorator';

@Injectable()
export class StorefrontsService {
  constructor(
    private readonly prisma: PrismaService,
    private readonly auditService: AuditService,
  ) {}

  async getBySlug(slug: string) {
    const store = await this.prisma.storefront.findUnique({
      where: { slug: slug.toLowerCase() },
      include: {
        settings: {
          select: { primaryColor: true, allowDirectMessages: true },
        },
        sellerProfile: {
          select: {
            id: true,
            tier: true,
            isKycVerified: true,
            totalSalesCount: true,
            products: {
              where: { status: 'APPROVED', deletedAt: null },
              orderBy: { salesCount: 'desc' },
              include: {
                category: { select: { id: true, name: true, slug: true } },
                subcategory: { select: { id: true, name: true, slug: true } },
                licenses: true,
              },
            },
          },
        },
      },
    });

    if (!store || !store.isPublished || store.deletedAt !== null) {
      throw new NotFoundException('Storefront not found.');
    }

    return store;
  }

  async create(user: AuthenticatedUser, dto: CreateStorefrontDto) {
    const slug = dto.slug.trim().toLowerCase();

    const seller = await this.prisma.sellerProfile.findUnique({
      where: { userId: user.userId },
      include: { storefront: true },
    });

    if (!seller) {
      throw new ForbiddenException('Seller profile is required before creating a storefront.');
    }

    if (seller.storefront) {
      throw new ConflictException('Seller already owns a storefront.');
    }

    const existingSlug = await this.prisma.storefront.findUnique({
      where: { slug },
      select: { id: true },
    });

    if (existingSlug) {
      throw new ConflictException('A storefront with this slug already exists.');
    }

    const storefront = await this.prisma.storefront.create({
      data: {
        sellerProfileId: seller.id,
        storeName: dto.storeName.trim(),
        slug,
        headline: dto.headline.trim(),
        bio: dto.bio.trim(),
        country: dto.country.trim(),
        countryFlag: dto.countryFlag.trim(),
        announcement: dto.announcement?.trim() ?? null,
        settings: { create: {} },
      },
      include: { settings: true },
    });

    await this.auditService.log({
      userId: user.userId,
      action: 'STOREFRONT_CREATED',
      entityType: 'STOREFRONT',
      entityId: storefront.id,
      details: { slug },
    });

    return storefront;
  }

  async update(user: AuthenticatedUser, storefrontId: string, dto: UpdateStorefrontDto) {
    const store = await this.prisma.storefront.findUnique({
      where: { id: storefrontId },
      include: { sellerProfile: true },
    });

    if (!store || store.deletedAt !== null) {
      throw new NotFoundException('Storefront not found.');
    }

    const isAdmin = user.roles.includes('SUPER_ADMIN');
    if (store.sellerProfile.userId !== user.userId && !isAdmin) {
      throw new ForbiddenException('You do not have permission to modify this storefront.');
    }

    const nextSlug = dto.slug?.trim().toLowerCase();
    if (nextSlug && nextSlug !== store.slug) {
      const taken = await this.prisma.storefront.findUnique({
        where: { slug: nextSlug },
        select: { id: true },
      });
      if (taken) {
        throw new ConflictException('A storefront with this slug already exists.');
      }
    }

    const data: Record<string, unknown> = {};
    if (dto.storeName !== undefined) data.storeName = dto.storeName.trim();
    if (nextSlug !== undefined) data.slug = nextSlug;
    if (dto.headline !== undefined) data.headline = dto.headline.trim();
    if (dto.bio !== undefined) data.bio = dto.bio.trim();
    if (dto.announcement !== undefined) data.announcement = dto.announcement.trim();
    if (dto.isPublished !== undefined) data.isPublished = dto.isPublished;

    const updated = await this.prisma.storefront.update({
      where: { id: storefrontId },
      data,
    });

    await this.auditService.log({
      userId: user.userId,
      action: 'STOREFRONT_UPDATED',
      entityType: 'STOREFRONT',
      entityId: storefrontId,
      details: { updatedFields: Object.keys(data) },
    });

    return updated;
  }
}
