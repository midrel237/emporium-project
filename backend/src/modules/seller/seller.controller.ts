import { Controller, Get, Patch, Body, UseGuards } from '@nestjs/common';
import { ApiTags, ApiBearerAuth, ApiOperation, ApiResponse } from '@nestjs/swagger';
import { JwtAuthGuard } from '../../common/guards/jwt-auth.guard';
import { RolesGuard } from '../../common/guards/roles.guard';
import { Roles } from '../../common/decorators/roles.decorator';
import { CurrentUser } from '../../common/decorators/current-user.decorator';
import { SellerService } from './seller.service';
import { UpdateSellerProfileDto } from './dto/seller.dto';

@ApiTags('Seller')
@ApiBearerAuth()
@UseGuards(JwtAuthGuard, RolesGuard)
@Roles('SELLER', 'PROFESSIONAL_SELLER', 'PREMIUM_SELLER', 'SUPER_ADMIN')
@Controller('seller')
export class SellerController {
  constructor(private readonly sellerService: SellerService) {}

  @Get('profile')
  @ApiOperation({ summary: 'Get authenticated seller profile, balance, and storefront summary' })
  @ApiResponse({ status: 200, description: 'Seller profile returned' })
  getProfile(@CurrentUser('userId') userId: string) {
    return this.sellerService.getSellerProfile(userId);
  }

  @Patch('profile')
  @ApiOperation({ summary: 'Update seller storefront details (tier and commission remain server-controlled)' })
  @ApiResponse({ status: 200, description: 'Seller profile updated' })
  updateProfile(
    @CurrentUser('userId') userId: string,
    @Body() dto: UpdateSellerProfileDto,
  ) {
    return this.sellerService.updateSellerProfile(userId, dto);
  }
}
