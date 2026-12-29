import {
  Injectable,
  ConflictException,
  UnauthorizedException,
  ForbiddenException,
} from '@nestjs/common';
import { JwtService } from '@nestjs/jwt';
import { ConfigService } from '@nestjs/config';
import * as bcrypt from 'bcryptjs';
import { createHash, randomBytes } from 'crypto';
import { PrismaService } from '../../prisma/prisma.service';
import { AuditService } from '../audit/audit.service';
import {
  RegisterDto,
  LoginDto,
  RefreshTokenDto,
  ALLOWED_SELF_REGISTRATION_ROLES,
} from './dto/auth.dto';
import {
  getJwtAccessSecret,
  getJwtAccessExpirySeconds,
  getRefreshTokenExpiryDays,
} from './jwt.config';

export interface RequestMeta {
  userAgent?: string;
  ipAddress?: string;
}

@Injectable()
export class AuthService {
  constructor(
    private readonly prisma: PrismaService,
    private readonly jwtService: JwtService,
    private readonly configService: ConfigService,
    private readonly auditService: AuditService,
  ) {}

  async register(dto: RegisterDto, meta: RequestMeta = {}) {
    const normalizedEmail = dto.email.trim().toLowerCase();

    // Defense-in-depth: strictly restrict self-registration to BUYER or SELLER
    const requestedType = (dto.accountType || 'BUYER').toUpperCase();
    if (!(ALLOWED_SELF_REGISTRATION_ROLES as readonly string[]).includes(requestedType)) {
      await this.auditService.log({
        action: 'AUTH_PRIVILEGE_ESCALATION_BLOCKED',
        entityType: 'USER',
        details: { email: normalizedEmail, requestedRole: requestedType },
        ipAddress: meta.ipAddress,
        userAgent: meta.userAgent,
      });
      throw new ForbiddenException('Self-registration role must be either BUYER or SELLER.');
    }

    const existing = await this.prisma.user.findUnique({
      where: { email: normalizedEmail },
    });

    if (existing) {
      throw new ConflictException('An account with this email address already exists.');
    }

    const passwordHash = await bcrypt.hash(dto.password, 12);

    const created = await this.prisma.$transaction(async (tx) => {
      const buyerRole = await tx.role.upsert({
        where: { name: 'BUYER' },
        update: {},
        create: {
          name: 'BUYER',
          description: 'Customer buying digital products and managing downloads.',
        },
      });

      const roleIds: string[] = [buyerRole.id];

      if (requestedType === 'SELLER') {
        const sellerRole = await tx.role.upsert({
          where: { name: 'SELLER' },
          update: {},
          create: {
            name: 'SELLER',
            description: 'Standard creator selling digital products at default commission tier.',
          },
        });
        roleIds.push(sellerRole.id);
      }

      const user = await tx.user.create({
        data: {
          email: normalizedEmail,
          passwordHash,
          profile: {
            create: {
              fullName: dto.fullName.trim(),
              country: dto.country?.trim() || 'Cameroon',
              countryFlag: dto.countryFlag?.trim() || '🇨🇲',
            },
          },
          userRoles: {
            create: roleIds.map((roleId) => ({ roleId })),
          },
          cart: {
            create: {},
          },
        },
        include: {
          profile: true,
          userRoles: {
            include: {
              role: true,
            },
          },
        },
      });

      if (requestedType === 'SELLER') {
        const baseSlug = dto.fullName
          .toLowerCase()
          .replace(/[^a-z0-9]+/g, '-')
          .replace(/^-|-$/g, '')
          .slice(0, 40) || 'creator';
        const suffix = randomBytes(3).toString('hex');

        await tx.sellerProfile.create({
          data: {
            userId: user.id,
            tier: 'FREE',
            commissionRate: '0.1500',
            storefront: {
              create: {
                storeName: `${dto.fullName.trim()}'s Studio`,
                slug: `${baseSlug}-${suffix}`,
                headline: 'Digital products, software and creative assets',
                bio: `Official EMPORIUM storefront for ${dto.fullName.trim()}.`,
                country: dto.country?.trim() || 'Cameroon',
                countryFlag: dto.countryFlag?.trim() || '🇨🇲',
              },
            },
            balance: {
              create: {},
            },
          },
        });
      }

      return user;
    });

    const roles = created.userRoles.map((ur) => ur.role.name);
    const tokens = await this.issueSessionTokens(created.id, created.email, roles, meta);

    await this.auditService.log({
      userId: created.id,
      action: 'AUTH_REGISTER',
      entityType: 'USER',
      entityId: created.id,
      details: { accountType: requestedType },
      ipAddress: meta.ipAddress,
      userAgent: meta.userAgent,
    });

    return {
      message: 'Account registered successfully.',
      user: {
        id: created.id,
        email: created.email,
        fullName: created.profile?.fullName,
        country: created.profile?.country,
        countryFlag: created.profile?.countryFlag,
        roles,
      },
      ...tokens,
    };
  }

  async login(dto: LoginDto, meta: RequestMeta = {}) {
    const normalizedEmail = dto.email.trim().toLowerCase();

    const user = await this.prisma.user.findUnique({
      where: { email: normalizedEmail },
      include: {
        profile: true,
        userRoles: {
          include: {
            role: true,
          },
        },
      },
    });

    if (!user || user.deletedAt !== null) {
      await this.auditService.log({
        action: 'AUTH_LOGIN_FAILED',
        entityType: 'USER',
        details: { email: normalizedEmail, reason: 'not_found' },
        ipAddress: meta.ipAddress,
        userAgent: meta.userAgent,
      });
      throw new UnauthorizedException('Invalid email or password.');
    }

    if (user.status !== 'ACTIVE') {
      await this.auditService.log({
        userId: user.id,
        action: 'AUTH_LOGIN_BLOCKED',
        entityType: 'USER',
        entityId: user.id,
        details: { status: user.status },
        ipAddress: meta.ipAddress,
        userAgent: meta.userAgent,
      });
      throw new UnauthorizedException('Account is suspended or deactivated. Contact support.');
    }

    const passwordValid = await bcrypt.compare(dto.password, user.passwordHash);
    if (!passwordValid) {
      await this.auditService.log({
        userId: user.id,
        action: 'AUTH_LOGIN_FAILED',
        entityType: 'USER',
        entityId: user.id,
        details: { reason: 'bad_password' },
        ipAddress: meta.ipAddress,
        userAgent: meta.userAgent,
      });
      throw new UnauthorizedException('Invalid email or password.');
    }

    const roles = user.userRoles.map((ur) => ur.role.name);
    const tokens = await this.issueSessionTokens(user.id, user.email, roles, meta);

    await this.auditService.log({
      userId: user.id,
      action: 'AUTH_LOGIN_SUCCESS',
      entityType: 'USER',
      entityId: user.id,
      ipAddress: meta.ipAddress,
      userAgent: meta.userAgent,
    });

    return {
      message: 'Login successful.',
      user: {
        id: user.id,
        email: user.email,
        fullName: user.profile?.fullName,
        country: user.profile?.country,
        countryFlag: user.profile?.countryFlag,
        roles,
      },
      ...tokens,
    };
  }

  async refresh(dto: RefreshTokenDto, meta: RequestMeta = {}) {
    const refreshTokenHash = createHash('sha256').update(dto.refreshToken).digest('hex');

    const result = await this.prisma.$transaction(async (tx) => {
      const session = await tx.userSession.findFirst({
        where: {
          refreshTokenHash,
          isRevoked: false,
          expiresAt: { gt: new Date() },
        },
        include: {
          user: {
            include: {
              userRoles: {
                include: {
                  role: true,
                },
              },
            },
          },
        },
      });

      if (!session || !session.user || session.user.status !== 'ACTIVE' || session.user.deletedAt !== null) {
        return null;
      }

      // Atomic conditional revoke prevents concurrent replay of the same refresh token
      const revoked = await tx.userSession.updateMany({
        where: {
          id: session.id,
          isRevoked: false,
        },
        data: { isRevoked: true },
      });

      if (revoked.count !== 1) {
        return null;
      }

      const roles = session.user.userRoles.map((ur) => ur.role.name);
      const rawRefreshToken = randomBytes(40).toString('hex');
      const newHash = createHash('sha256').update(rawRefreshToken).digest('hex');
      const expiresAt = new Date();
      expiresAt.setDate(expiresAt.getDate() + getRefreshTokenExpiryDays(this.configService));

      await tx.userSession.create({
        data: {
          userId: session.user.id,
          refreshTokenHash: newHash,
          userAgent: meta.userAgent ?? session.userAgent,
          ipAddress: meta.ipAddress ?? session.ipAddress,
          expiresAt,
        },
      });

      const expiresIn = getJwtAccessExpirySeconds(this.configService);
      const accessToken = this.jwtService.sign(
        { sub: session.user.id, email: session.user.email, roles },
        {
          secret: getJwtAccessSecret(this.configService),
          expiresIn,
        },
      );

      return {
        userId: session.user.id,
        accessToken,
        refreshToken: rawRefreshToken,
        tokenType: 'Bearer',
        expiresIn,
      };
    });

    if (!result) {
      await this.auditService.log({
        action: 'AUTH_REFRESH_REJECTED',
        entityType: 'USER_SESSION',
        ipAddress: meta.ipAddress,
        userAgent: meta.userAgent,
      });
      throw new UnauthorizedException('Session expired or refresh token revoked.');
    }

    const { userId: _userId, ...tokens } = result;
    return tokens;
  }

  async logout(userId: string, meta: RequestMeta = {}) {
    await this.prisma.userSession.updateMany({
      where: { userId, isRevoked: false },
      data: { isRevoked: true },
    });

    await this.auditService.log({
      userId,
      action: 'AUTH_LOGOUT',
      entityType: 'USER',
      entityId: userId,
      ipAddress: meta.ipAddress,
      userAgent: meta.userAgent,
    });

    return { message: 'Successfully logged out.' };
  }

  async getMe(userId: string) {
    const user = await this.prisma.user.findUnique({
      where: { id: userId },
      include: {
        profile: true,
        userRoles: {
          include: {
            role: {
              include: {
                permissions: {
                  include: {
                    permission: true,
                  },
                },
              },
            },
          },
        },
        sellerProfile: {
          include: {
            storefront: true,
            balance: true,
          },
        },
      },
    });

    if (!user || user.deletedAt !== null) {
      throw new UnauthorizedException('User profile not found.');
    }

    const roles = user.userRoles.map((ur) => ur.role.name);
    const permissions = Array.from(
      new Set(
        user.userRoles.flatMap((ur) =>
          ur.role.permissions.map((rp) => rp.permission.slug),
        ),
      ),
    );

    return {
      id: user.id,
      email: user.email,
      status: user.status,
      profile: user.profile,
      roles,
      permissions,
      sellerProfile: user.sellerProfile,
    };
  }

  private async issueSessionTokens(
    userId: string,
    email: string,
    roles: string[],
    meta: RequestMeta = {},
  ) {
    const expiresIn = getJwtAccessExpirySeconds(this.configService);
    const accessToken = this.jwtService.sign(
      { sub: userId, email, roles },
      {
        secret: getJwtAccessSecret(this.configService),
        expiresIn,
      },
    );

    const rawRefreshToken = randomBytes(40).toString('hex');
    const refreshTokenHash = createHash('sha256').update(rawRefreshToken).digest('hex');

    const expiresAt = new Date();
    expiresAt.setDate(expiresAt.getDate() + getRefreshTokenExpiryDays(this.configService));

    await this.prisma.userSession.create({
      data: {
        userId,
        refreshTokenHash,
        userAgent: meta.userAgent,
        ipAddress: meta.ipAddress,
        expiresAt,
      },
    });

    return {
      accessToken,
      refreshToken: rawRefreshToken,
      tokenType: 'Bearer',
      expiresIn,
    };
  }
}
