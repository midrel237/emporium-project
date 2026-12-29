import { ConfigService } from '@nestjs/config';
import { randomBytes } from 'crypto';

// Single process-wide ephemeral secret for non-production environments when env var is unset.
// Never hardcode literal signing secrets in source code.
let ephemeralDevSecret: string | null = null;

export function getJwtAccessSecret(configService?: ConfigService): string {
  const configured = configService?.get<string>('JWT_ACCESS_SECRET') ?? process.env.JWT_ACCESS_SECRET;
  if (configured && configured.trim().length >= 32) {
    return configured.trim();
  }

  const env = configService?.get<string>('NODE_ENV') ?? process.env.NODE_ENV;
  if (env === 'production') {
    throw new Error('JWT_ACCESS_SECRET must be set to a value of at least 32 characters in production.');
  }

  if (!ephemeralDevSecret) {
    ephemeralDevSecret = randomBytes(32).toString('hex');
  }
  return ephemeralDevSecret;
}

export function getJwtAccessExpirySeconds(configService?: ConfigService): number {
  const raw = configService?.get<string>('JWT_ACCESS_EXPIRATION') ?? process.env.JWT_ACCESS_EXPIRATION ?? '900s';
  const match = /^(\d+)([smhd]?)$/.exec(raw.trim());
  if (!match) return 900;
  const value = Number(match[1]);
  const unit = match[2] || 's';
  switch (unit) {
    case 'm':
      return value * 60;
    case 'h':
      return value * 3600;
    case 'd':
      return value * 86400;
    default:
      return value;
  }
}

export function getRefreshTokenExpiryDays(configService?: ConfigService): number {
  const raw = configService?.get<string>('JWT_REFRESH_EXPIRATION') ?? process.env.JWT_REFRESH_EXPIRATION ?? '7d';
  const match = /^(\d+)d$/.exec(raw.trim());
  return match ? Number(match[1]) : 7;
}
