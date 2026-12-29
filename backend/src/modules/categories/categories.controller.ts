import { Controller, Get } from '@nestjs/common';
import { ApiTags, ApiOperation, ApiResponse } from '@nestjs/swagger';
import { CategoriesService } from './categories.service';

@ApiTags('Categories')
@Controller('categories')
export class CategoriesController {
  constructor(private readonly categoriesService: CategoriesService) {}

  @Get()
  @ApiOperation({ summary: 'List all digital product categories and subcategories' })
  @ApiResponse({ status: 200, description: 'Product categories returned with subcategories' })
  async getCategories() {
    return this.categoriesService.getAllCategories();
  }
}
