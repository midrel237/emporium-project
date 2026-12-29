import {
  Controller,
  Get,
  Post,
  Patch,
  Delete,
  Param,
  Body,
  Query,
  UseGuards,
  Req,
} from '@nestjs/common';
import { ApiTags, ApiOperation, ApiBearerAuth, ApiResponse } from '@nestjs/swagger';
import { Request } from 'express';
import { ProductsService } from './products.service';
import {
  ListProductsQueryDto,
  CreateProductDto,
  UpdateProductDto,
} from './dto/products.dto';
import { JwtAuthGuard } from '../../common/guards/jwt-auth.guard';
import { OptionalJwtAuthGuard } from '../../common/guards/optional-jwt-auth.guard';
import { RolesGuard } from '../../common/guards/roles.guard';
import { Roles } from '../../common/decorators/roles.decorator';
import { CurrentUser, AuthenticatedUser } from '../../common/decorators/current-user.decorator';

@ApiTags('Products')
@Controller('products')
export class ProductsController {
  constructor(private readonly productsService: ProductsService) {}

  @Get()
  @ApiOperation({ summary: 'List approved marketplace products with filters and pagination' })
  @ApiResponse({ status: 200, description: 'Paginated catalog returned' })
  listPublic(@Query() query: ListProductsQueryDto) {
    return this.productsService.listPublic(query);
  }

  @Get(':id')
  @UseGuards(OptionalJwtAuthGuard)
  @ApiOperation({ summary: 'Get product detail (unpublished products hidden from buyers/visitors)' })
  @ApiResponse({ status: 200, description: 'Product returned' })
  @ApiResponse({ status: 404, description: 'Product not found or unpublished' })
  getById(@Param('id') id: string, @Req() req: Request) {
    return this.productsService.getById(id, (req as any).user as AuthenticatedUser | undefined);
  }

  @Post()
  @UseGuards(JwtAuthGuard, RolesGuard)
  @Roles('SELLER', 'PROFESSIONAL_SELLER', 'PREMIUM_SELLER', 'SUPER_ADMIN')
  @ApiBearerAuth()
  @ApiOperation({ summary: 'Create a new digital product (starts as DRAFT or PENDING_REVIEW)' })
  @ApiResponse({ status: 201, description: 'Product created' })
  create(
    @CurrentUser() user: AuthenticatedUser,
    @Body() dto: CreateProductDto,
  ) {
    return this.productsService.create(user, dto);
  }

  @Patch(':id')
  @UseGuards(JwtAuthGuard, RolesGuard)
  @Roles('SELLER', 'PROFESSIONAL_SELLER', 'PREMIUM_SELLER', 'MODERATOR', 'SUPER_ADMIN')
  @ApiBearerAuth()
  @ApiOperation({ summary: 'Update a product (only moderators/admins may approve or suspend)' })
  @ApiResponse({ status: 200, description: 'Product updated' })
  update(
    @CurrentUser() user: AuthenticatedUser,
    @Param('id') id: string,
    @Body() dto: UpdateProductDto,
  ) {
    return this.productsService.update(user, id, dto);
  }

  @Delete(':id')
  @UseGuards(JwtAuthGuard, RolesGuard)
  @Roles('SELLER', 'PROFESSIONAL_SELLER', 'PREMIUM_SELLER', 'SUPER_ADMIN')
  @ApiBearerAuth()
  @ApiOperation({ summary: 'Soft-delete (archive) a product preserving order history' })
  @ApiResponse({ status: 200, description: 'Product archived' })
  remove(
    @CurrentUser() user: AuthenticatedUser,
    @Param('id') id: string,
  ) {
    return this.productsService.softDelete(user, id);
  }
}
