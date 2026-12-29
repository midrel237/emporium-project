import { IsOptional, IsString, MaxLength, IsIn, IsUrl } from 'class-validator';
import { ApiProperty } from '@nestjs/swagger';

export class UpdateUserProfileDto {
  @ApiProperty({ required: false, example: 'Alexandre Kamga' })
  @IsOptional()
  @IsString()
  @MaxLength(120)
  fullName?: string;

  @ApiProperty({ required: false, example: 'Mobile architect and creator.' })
  @IsOptional()
  @IsString()
  @MaxLength(600)
  bio?: string;

  @ApiProperty({ required: false, example: 'Cameroon' })
  @IsOptional()
  @IsString()
  @MaxLength(80)
  country?: string;

  @ApiProperty({ required: false, example: '🇨🇲' })
  @IsOptional()
  @IsString()
  @MaxLength(16)
  countryFlag?: string;

  @ApiProperty({ required: false, enum: ['EN', 'FR'] })
  @IsOptional()
  @IsIn(['EN', 'FR'])
  preferredLanguage?: string;

  @ApiProperty({ required: false, enum: ['USD', 'EUR', 'XAF', 'XOF', 'GBP', 'CAD'] })
  @IsOptional()
  @IsIn(['USD', 'EUR', 'XAF', 'XOF', 'GBP', 'CAD'])
  preferredCurrency?: string;

  @ApiProperty({ required: false, example: 'https://cdn.emporium.io/avatars/u1.png' })
  @IsOptional()
  @IsUrl({ protocols: ['https'], require_protocol: true })
  @MaxLength(500)
  avatarUrl?: string;
}
