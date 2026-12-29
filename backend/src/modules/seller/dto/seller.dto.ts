import { IsOptional, IsString, MaxLength, Matches, IsBoolean, IsEmail } from 'class-validator';
import { ApiProperty } from '@nestjs/swagger';

// Note: tier, commissionRate, isKycVerified, totalSalesCount, and balances are strictly SERVER-AUTHORITATIVE
// and intentionally excluded from client-editable DTOs.
export class UpdateSellerProfileDto {
  @ApiProperty({ required: false, example: 'Kemet Digital Studio' })
  @IsOptional()
  @IsString()
  @MaxLength(100)
  storeName?: string;

  @ApiProperty({ required: false, example: 'kemet-digital' })
  @IsOptional()
  @IsString()
  @Matches(/^[a-z0-9]+(?:-[a-z0-9]+)*$/, {
    message: 'Slug must contain only lowercase letters, numbers, and single hyphens.',
  })
  @MaxLength(60)
  slug?: string;

  @ApiProperty({ required: false, example: 'Enterprise SaaS kits and Android architecture.' })
  @IsOptional()
  @IsString()
  @MaxLength(160)
  headline?: string;

  @ApiProperty({ required: false, example: 'Engineering team delivering production digital products.' })
  @IsOptional()
  @IsString()
  @MaxLength(1500)
  bio?: string;

  @ApiProperty({ required: false })
  @IsOptional()
  @IsEmail()
  supportEmail?: string;

  @ApiProperty({ required: false })
  @IsOptional()
  @IsBoolean()
  allowDirectMessages?: boolean;
}
