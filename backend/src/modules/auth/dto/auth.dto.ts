import {
  IsEmail,
  IsNotEmpty,
  IsString,
  MinLength,
  MaxLength,
  IsOptional,
  IsIn,
} from 'class-validator';
import { ApiProperty } from '@nestjs/swagger';

export const ALLOWED_SELF_REGISTRATION_ROLES = ['BUYER', 'SELLER'] as const;
export type SelfRegistrationRole = (typeof ALLOWED_SELF_REGISTRATION_ROLES)[number];

export class RegisterDto {
  @ApiProperty({ example: 'creator@emporium.io' })
  @IsEmail({}, { message: 'A valid email address is required.' })
  @IsNotEmpty()
  @MaxLength(254)
  email: string;

  @ApiProperty({ example: 'P@ssw0rdSecure2026', minLength: 8 })
  @IsString()
  @MinLength(8, { message: 'Password must contain at least 8 characters.' })
  @MaxLength(128, { message: 'Password must not exceed 128 characters.' })
  password: string;

  @ApiProperty({ example: 'Kwame Mensah' })
  @IsString()
  @IsNotEmpty({ message: 'Full name is required.' })
  @MaxLength(120)
  fullName: string;

  @ApiProperty({ example: 'Ghana', required: false })
  @IsOptional()
  @IsString()
  @MaxLength(80)
  country?: string;

  @ApiProperty({ example: '🇬🇭', required: false })
  @IsOptional()
  @IsString()
  @MaxLength(16)
  countryFlag?: string;

  @ApiProperty({
    example: 'BUYER',
    enum: ALLOWED_SELF_REGISTRATION_ROLES,
    required: false,
    description: 'Only BUYER or SELLER may be requested during self-registration.',
  })
  @IsOptional()
  @IsString()
  @IsIn(ALLOWED_SELF_REGISTRATION_ROLES, {
    message: 'Self-registration role must be either BUYER or SELLER.',
  })
  accountType?: SelfRegistrationRole;
}

export class LoginDto {
  @ApiProperty({ example: 'creator@emporium.io' })
  @IsEmail({}, { message: 'A valid email address is required.' })
  @IsNotEmpty()
  @MaxLength(254)
  email: string;

  @ApiProperty({ example: 'P@ssw0rdSecure2026' })
  @IsString()
  @IsNotEmpty({ message: 'Password is required.' })
  @MaxLength(128)
  password: string;
}

export class RefreshTokenDto {
  @ApiProperty({ description: 'The rotating refresh token' })
  @IsString()
  @IsNotEmpty({ message: 'Refresh token is required.' })
  refreshToken: string;
}
