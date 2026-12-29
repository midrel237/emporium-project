import {
  IsNotEmpty,
  IsOptional,
  IsString,
  MaxLength,
  IsUUID,
  IsIn,
  IsArray,
  IsInt,
  Min,
  Max,
  Matches,
} from 'class-validator';
import { Type } from 'class-transformer';
import { ApiProperty } from '@nestjs/swagger';

export const PRODUCT_STATUSES = [
  'DRAFT',
  'PENDING_REVIEW',
  'APPROVED',
  'REJECTED',
  'SUSPENDED',
  'ARCHIVED',
] as const;
export type ProductStatusValue = (typeof PRODUCT_STATUSES)[number];

export class ListProductsQueryDto {
  @ApiProperty({ required: false, default: 1 })
  @IsOptional()
  @Type(() => Number)
  @IsInt()
  @Min(1)
  page?: number = 1;

  @ApiProperty({ required: false, default: 20 })
  @IsOptional()
  @Type(() => Number)
  @IsInt()
  @Min(1)
  @Max(100)
  limit?: number = 20;

  @ApiProperty({ required: false })
  @IsOptional()
  @IsString()
  @MaxLength(120)
  q?: string;

  @ApiProperty({ required: false })
  @IsOptional()
  @IsUUID()
  categoryId?: string;

  @ApiProperty({ required: false })
  @IsOptional()
  @IsUUID()
  subcategoryId?: string;

  @ApiProperty({ required: false, enum: ['popular', 'newest', 'price_asc', 'price_desc', 'rating'] })
  @IsOptional()
  @IsIn(['popular', 'newest', 'price_asc', 'price_desc', 'rating'])
  sort?: string = 'popular';
}

export class CreateProductDto {
  @ApiProperty({ example: 'OmniCommerce Pro Multi-Vendor Kit' })
  @IsString()
  @IsNotEmpty()
  @MaxLength(160)
  title: string;

  @ApiProperty({ example: 'Full-stack marketplace template with PostgreSQL and Compose.' })
  @IsString()
  @IsNotEmpty()
  @MaxLength(280)
  shortDescription: string;

  @ApiProperty({ example: 'Complete multi-vendor commerce architecture with documentation.' })
  @IsString()
  @IsNotEmpty()
  @MaxLength(5000)
  fullDescription: string;

  @ApiProperty()
  @IsUUID()
  categoryId: string;

  @ApiProperty()
  @IsUUID()
  subcategoryId: string;

  @ApiProperty({ example: '89.0000', description: 'Exact decimal price string (max 4 fraction digits)' })
  @IsString()
  @Matches(/^\d+(\.\d{1,4})?$/, { message: 'basePrice must be a valid non-negative decimal string.' })
  basePrice: string;

  @ApiProperty({ required: false, example: '69.0000' })
  @IsOptional()
  @IsString()
  @Matches(/^\d+(\.\d{1,4})?$/, { message: 'discountPrice must be a valid non-negative decimal string.' })
  discountPrice?: string;

  @ApiProperty({ required: false, default: 'USD', enum: ['USD', 'EUR', 'XAF', 'XOF', 'GBP', 'CAD'] })
  @IsOptional()
  @IsIn(['USD', 'EUR', 'XAF', 'XOF', 'GBP', 'CAD'])
  currency?: string = 'USD';

  @ApiProperty({ example: 'ZIP' })
  @IsString()
  @IsNotEmpty()
  @MaxLength(60)
  fileFormat: string;

  @ApiProperty({ required: false, example: 'v1.0.0' })
  @IsOptional()
  @IsString()
  @MaxLength(30)
  version?: string;

  @ApiProperty({ required: false, enum: ['DRAFT', 'PENDING_REVIEW'] })
  @IsOptional()
  @IsIn(['DRAFT', 'PENDING_REVIEW'])
  initialStatus?: 'DRAFT' | 'PENDING_REVIEW' = 'DRAFT';

  @ApiProperty({ required: false, type: [String] })
  @IsOptional()
  @IsArray()
  @IsString({ each: true })
  tags?: string[];
}

export class UpdateProductDto {
  @ApiProperty({ required: false })
  @IsOptional()
  @IsString()
  @MaxLength(160)
  title?: string;

  @ApiProperty({ required: false })
  @IsOptional()
  @IsString()
  @MaxLength(280)
  shortDescription?: string;

  @ApiProperty({ required: false })
  @IsOptional()
  @IsString()
  @MaxLength(5000)
  fullDescription?: string;

  @ApiProperty({ required: false })
  @IsOptional()
  @IsString()
  @Matches(/^\d+(\.\d{1,4})?$/, { message: 'basePrice must be a valid non-negative decimal string.' })
  basePrice?: string;

  @ApiProperty({ required: false })
  @IsOptional()
  @IsString()
  @Matches(/^\d+(\.\d{1,4})?$/, { message: 'discountPrice must be a valid non-negative decimal string.' })
  discountPrice?: string;

  @ApiProperty({ required: false })
  @IsOptional()
  @IsString()
  @MaxLength(30)
  version?: string;

  @ApiProperty({ required: false })
  @IsOptional()
  @IsString()
  @MaxLength(60)
  fileFormat?: string;

  @ApiProperty({ required: false })
  @IsOptional()
  @IsString()
  @MaxLength(2000)
  changelog?: string;

  @ApiProperty({ required: false, enum: PRODUCT_STATUSES })
  @IsOptional()
  @IsIn(PRODUCT_STATUSES)
  status?: ProductStatusValue;
}
