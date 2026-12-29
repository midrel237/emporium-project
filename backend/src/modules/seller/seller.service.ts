import { Injectable, NotFoundException, ConflictException } from '@nestjs/common';
import { PrismaService } from '../../prisma/prisma.service';
import { AuditService } from '../audit/audit.service';
import { UpdateSellerProfileDto } from './dto/seller.dto';

@Injectable()
export class SellerService {
  constructor(
    private readonly prisma: PrismaService,
    private readonly auditService: AuditService,
  ) {}

  async getSellerProfile(userId: string) {
    const seller = await this.prisma.sellerProfile.findUnique({
      where: { userId },
      include: {
        storefront: {
          include: { settings: true },
        },
        balance: true,
        verifications: {
          select: {
            id: true,
            documentType: true,
            status: true,
            verifiedAt: true,
            createdAt: true,
          },
        },
        _count: {
          select: { products: true, withdrawals: true },
        },
      },
    });

    if (!seller) {
      throw new NotFoundException('Seller profile not found for this account.');
    }

    return seller;
  }

  async updateSellerProfile(userId: string, dto: UpdateSellerProfileDto) {
    const seller = await this.prisma.sellerProfile.findUnique({
      where: { userId },
      include: { storefront: true },
    });

    if (!seller) {
      throw new NotFoundException('Seller profile not found for this account.');
    }

    if (dto.slug && seller.storefront && dto.slug !== seller.storefront.slug) {
      const taken = await this.prisma.storefront.findUnique({
        where: { slug: dto.slug },
        select: { id: true },
      });
      if (taken) {
        throw new ConflictException('Storefront slug is already taken.');
      }
    }

    if (seller.storefront) {
      const storefrontData: Record<string, unknown> = {};
      if (dto.storeName !== undefined) storefrontData.storeName = dto.storeName.trim();
      if (dto.slug !== undefined) storefrontData.slug = dto.slug.trim();
      if (dto.headline !== undefined) storefrontData.headline = dto.headline.trim();
      if (dto.bio !== undefined) storefrontData.bio = dto.bio.trim();

      if (Object.keys(storefrontData).length > 0) {
        await this.prisma.storefront.update({
          where: { id: seller.storefront.id },
          data: storefrontData,
        });
      }

      if (dto.supportEmail !== undefined || dto.allowDirectMessages !== undefined) {
        await this.prisma.storefrontSettings.upsert({
          where: { storefrontId: seller.storefront.id },
          update: {
            ...(dto.supportEmail !== undefined ? { supportEmail: dto.supportEmail } : {}),
            ...(dto.allowDirectMessages !== undefined
              ? { allowDirectMessages: dto.allowDirectMessages }
              : {}),
          },
          create: {
            storefrontId: seller.storefront.id,
            supportEmail: dto.supportEmail ?? null,
            allowDirectMessages: dto.allowDirectMessages ?? true,
          },
        });
      }
    }

    await this.auditService.log({
      userId,
      action: 'SELLER_PROFILE_UPDATED',
      entityType: 'SELLER_PROFILE',
      entityId: seller.id,
      details: { updatedFields: Object.keys(dto) },
    });

    return this.getSellerProfile(userId);
  }
}
