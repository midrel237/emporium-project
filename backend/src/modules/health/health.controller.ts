import { Controller, Get, HttpStatus, Res } from '@nestjs/common';
import { ApiTags, ApiOperation, ApiResponse } from '@nestjs/swagger';
import { Response } from 'express';
import { PrismaService } from '../../prisma/prisma.service';

@ApiTags('Health')
@Controller('health')
export class HealthController {
  constructor(private readonly prisma: PrismaService) {}

  @Get()
  @ApiOperation({ summary: 'Liveness health check' })
  @ApiResponse({ status: 200, description: 'Service is alive' })
  getLiveness() {
    return {
      status: 'ok',
      service: 'EMPORIUM Authoritative API',
      version: '1.0.0',
      uptime: process.uptime(),
      timestamp: new Date().toISOString(),
    };
  }

  @Get('ready')
  @ApiOperation({ summary: 'Readiness check verifying PostgreSQL connectivity' })
  @ApiResponse({ status: 200, description: 'Service and database are ready' })
  @ApiResponse({ status: 503, description: 'PostgreSQL database connectivity failed' })
  async getReadiness(@Res() res: Response) {
    const isDbConnected = await this.prisma.isHealthy();
    if (!isDbConnected) {
      return res.status(HttpStatus.SERVICE_UNAVAILABLE).json({
        status: 'error',
        service: 'EMPORIUM Authoritative API',
        database: 'DISCONNECTED',
        message: 'PostgreSQL database is currently unreachable. Requests requiring persistence cannot be fulfilled.',
        timestamp: new Date().toISOString(),
      });
    }

    return res.status(HttpStatus.OK).json({
      status: 'ok',
      service: 'EMPORIUM Authoritative API',
      database: 'CONNECTED',
      timestamp: new Date().toISOString(),
    });
  }
}
