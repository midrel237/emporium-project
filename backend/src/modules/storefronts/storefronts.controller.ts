import { Controller, Get, Post, Patch, Param, Body, UseGuards } from '@nestjs/common';
import { ApiTags, ApiOperation, ApiBearerAuth, ApiResponse } from '@nestjs/swagger';
import { StorefrontsService } from './storefronts.service';
import { CreateStorefrontDto, UpdateStorefrontDto } from './dto/storefronts.dto';
import { JwtAuthGuard } from '../../common/guards/jwt-auth.guard';
import { RolesGuard } from '../../common/guards/roles.guard';
import { Roles } from '../../common/decorators/roles.decorator';
import { CurrentUser, AuthenticatedUser } from '../../common/decorators/current-user.decorator';

@ApiTags('Storefronts')
@Controller('stores')
export class StorefrontsController {
  constructor(private readonly storefrontsService: StorefrontsService) {}

  @Get(':slug')
  @ApiOperation({ summary: 'Get a published creator storefront and its approved products' })
  @ApiResponse({ status: 200, description: 'Storefront returned' })
  @ApiResponse({ status: 404, description: 'Storefront not found or unpublished' })
  getBySlug(@Param('slug') slug: string) {
    return this.storefrontsService.getBySlug(slug);
  }

  @Post()
  @UseGuards(JwtAuthGuard, RolesGuard)
  @Roles('SELLER', 'PROFESSIONAL_SELLER', 'PREMIUM_SELLER', 'SUPER_ADMIN')
  @ApiBearerAuth()
  @ApiOperation({ summary: 'Create a unique seller storefront' })
  @ApiResponse({ status: 201, description: 'Storefront created' })
  @ApiResponse({ status: 409, description: 'Slug already taken or seller already has a store' })
  create(
    @CurrentUser() user: AuthenticatedUser,
    @Body() dto: CreateStorefrontDto,
  ) {
    return this.storefrontsService.create(user, dto);
  }

  @Patch(':id')
  @UseGuards(JwtAuthGuard, RolesGuard)
  @Roles('SELLER', 'PROFESSIONAL_SELLER', 'PREMIUM_SELLER', 'SUPER_ADMIN')
  @ApiBearerAuth()
  @ApiOperation({ summary: 'Update a storefront owned by the authenticated seller' })
  @ApiResponse({ status: 200, description: 'Storefront updated' })
  @ApiResponse({ status: 403, description: 'Caller does not own this storefront' })
  update(
    @CurrentUser() user: AuthenticatedUser,
    @Param('id') id: string,
    @Body() dto: UpdateStorefrontDto,
  ) {
    return this.storefrontsService.update(user, id, dto);
  }
}
