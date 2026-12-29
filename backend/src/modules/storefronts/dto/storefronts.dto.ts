import { IsNotEmpty, IsOptional, IsString, MaxLength, Matches, IsBoolean } from 'class-validator';
import { ApiProperty } from '@nestjs/swagger';

export class CreateStorefrontDto {
  @ApiProperty({ example: 'Kemet Digital Studio' })
  @IsString()
  @IsNotEmpty()
  @MaxLength(100)
  storeName: string;

  @ApiProperty({ example: 'kemet-digital' })
  @IsString()
  @IsNotEmpty()
  @Matches(/^[a-z0-9]+(?:-[a-z0-9]+)*$/, {
    message: 'Slug must contain only lowercase letters, numbers, and single hyphens.',
  })
  @MaxLength(60)
  slug: string;

  @ApiProperty({ example: 'Enterprise SaaS kits & Jetpack Compose templates' })
  @IsString()
  @IsNotEmpty()
  @MaxLength(160)
  headline: string;

  @ApiProperty({ example: 'Building scalable multi-vendor tools across Africa and globally.' })
  @IsString()
  @IsNotEmpty()
  @MaxLength(1500)
  bio: string;

  @ApiProperty({ example: 'Cameroon' })
  @IsString()
  @IsNotEmpty()
  @MaxLength(80)
  country: string;

  @ApiProperty({ example: '🇨🇲' })
  @IsString()
  @IsNotEmpty()
  @MaxLength(16)
  countryFlag: string;

  @ApiProperty({ required: false })
  @IsOptional()
  @IsString()
  @MaxLength(280)
  announcement?: string;
}

export class UpdateStorefrontDto {
  @ApiProperty({ required: false })
  @IsOptional()
  @IsString()
  @MaxLength(100)
  storeName?: string;

  @ApiProperty({ required: false })
  @IsOptional()
  @IsString()
  @Matches(/^[a-z0-9]+(?:-[a-z0-9]+)*$/, {
    message: 'Slug must contain only lowercase letters, numbers, and single hyphens.',
  })
  @MaxLength(60)
  slug?: string;

  @ApiProperty({ required: false })
  @IsOptional()
  @IsString()
  @MaxLength(160)
  headline?: string;

  @ApiProperty({ required: false })
  @IsOptional()
  @IsString()
  @MaxLength(1500)
  bio?: string;

  @ApiProperty({ required: false })
  @IsOptional()
  @IsString()
  @MaxLength(280)
  announcement?: string;

  @ApiProperty({ required: false })
  @IsOptional()
  @IsBoolean()
  isPublished?: boolean;
}
