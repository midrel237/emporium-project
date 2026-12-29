import { Injectable, NotFoundException } from '@nestjs/common';
import { PrismaService } from '../../prisma/prisma.service';
import { AuditService } from '../audit/audit.service';
import { UpdateUserProfileDto } from './dto/users.dto';

@Injectable()
export class UsersService {
  constructor(
    private readonly prisma: PrismaService,
    private readonly auditService: AuditService,
  ) {}

  async getMe(userId: string) {
    const user = await this.prisma.user.findUnique({
      where: { id: userId },
      select: {
        id: true,
        email: true,
        status: true,
        createdAt: true,
        updatedAt: true,
        deletedAt: true,
        profile: true,
        userRoles: {
          include: {
            role: {
              include: {
                permissions: {
                  include: { permission: true },
                },
              },
            },
          },
        },
        sellerProfile: {
          select: {
            id: true,
            tier: true,
            commissionRate: true,
            isKycVerified: true,
            totalSalesCount: true,
            storefront: {
              select: { id: true, storeName: true, slug: true, isPublished: true },
            },
          },
        },
      },
    });

    if (!user || user.deletedAt !== null) {
      throw new NotFoundException('User account not found.');
    }

    const roles = user.userRoles.map((ur) => ur.role.name);
    const permissions = Array.from(
      new Set(user.userRoles.flatMap((ur) => ur.role.permissions.map((rp) => rp.permission.slug))),
    );

    return {
      id: user.id,
      email: user.email,
      status: user.status,
      profile: user.profile,
      roles,
      permissions,
      sellerProfile: user.sellerProfile,
      createdAt: user.createdAt,
      updatedAt: user.updatedAt,
    };
  }

  async updateMe(userId: string, dto: UpdateUserProfileDto) {
    const existing = await this.prisma.user.findUnique({
      where: { id: userId },
      select: { id: true, deletedAt: true },
    });

    if (!existing || existing.deletedAt !== null) {
      throw new NotFoundException('User account not found.');
    }

    // Explicit allowlist of editable profile fields (zero mass-assignment risk)
    const updateData: Record<string, unknown> = {};
    if (dto.fullName !== undefined) updateData.fullName = dto.fullName.trim();
    if (dto.bio !== undefined) updateData.bio = dto.bio.trim();
    if (dto.country !== undefined) updateData.country = dto.country.trim();
    if (dto.countryFlag !== undefined) updateData.countryFlag = dto.countryFlag.trim();
    if (dto.preferredLanguage !== undefined) updateData.preferredLanguage = dto.preferredLanguage;
    if (dto.preferredCurrency !== undefined) updateData.preferredCurrency = dto.preferredCurrency;
    if (dto.avatarUrl !== undefined) updateData.avatarUrl = dto.avatarUrl;

    const profile = await this.prisma.userProfile.upsert({
      where: { userId },
      update: updateData,
      create: {
        userId,
        fullName: (updateData.fullName as string) || 'EMPORIUM User',
        ...updateData,
      },
    });

    await this.auditService.log({
      userId,
      action: 'USER_PROFILE_UPDATED',
      entityType: 'USER_PROFILE',
      entityId: profile.id,
      details: { updatedFields: Object.keys(updateData) },
    });

    return profile;
  }
}
