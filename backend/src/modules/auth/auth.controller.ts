import {
  Controller,
  Post,
  Body,
  Get,
  UseGuards,
  Req,
  Res,
  HttpCode,
  HttpStatus,
} from '@nestjs/common';
import { ApiTags, ApiOperation, ApiResponse, ApiBearerAuth } from '@nestjs/swagger';
import { Request, Response } from 'express';
import { AuthService } from './auth.service';
import { RegisterDto, LoginDto, RefreshTokenDto } from './dto/auth.dto';
import { JwtAuthGuard } from '../../common/guards/jwt-auth.guard';
import { RateLimitGuard } from '../../common/guards/rate-limit.guard';
import { RateLimit } from '../../common/decorators/rate-limit.decorator';
import { CurrentUser } from '../../common/decorators/current-user.decorator';

@ApiTags('Authentication')
@Controller('auth')
export class AuthController {
  constructor(private readonly authService: AuthService) {}

  private extractMeta(req: Request) {
    return {
      userAgent: req.headers['user-agent'] as string | undefined,
      ipAddress:
        (req.headers['x-forwarded-for'] as string)?.split(',')[0]?.trim() ||
        req.socket?.remoteAddress,
    };
  }

  private setRefreshCookie(res: Response, refreshToken: string) {
    res.cookie('emporium_refresh', refreshToken, {
      httpOnly: true,
      secure: process.env.NODE_ENV === 'production',
      sameSite: 'none',
      partitioned: true,
      path: '/api/v1/auth',
      maxAge: 7 * 24 * 60 * 60 * 1000,
    } as any);
  }

  @Post('register')
  @UseGuards(RateLimitGuard)
  @RateLimit(10, 60_000)
  @ApiOperation({ summary: 'Register a new buyer or seller account' })
  @ApiResponse({ status: 201, description: 'Account registered successfully with access and refresh tokens' })
  @ApiResponse({ status: 403, description: 'Disallowed role requested during registration' })
  @ApiResponse({ status: 409, description: 'Email address already in use' })
  async register(
    @Body() dto: RegisterDto,
    @Req() req: Request,
    @Res({ passthrough: true }) res: Response,
  ) {
    const result = await this.authService.register(dto, this.extractMeta(req));
    if (req.headers['x-client-platform'] === 'web') {
      this.setRefreshCookie(res, result.refreshToken);
    }
    return result;
  }

  @Post('login')
  @UseGuards(RateLimitGuard)
  @RateLimit(15, 60_000)
  @HttpCode(HttpStatus.OK)
  @ApiOperation({ summary: 'Authenticate user and issue rotating tokens' })
  @ApiResponse({ status: 200, description: 'Login successful' })
  @ApiResponse({ status: 401, description: 'Invalid credentials or inactive account' })
  async login(
    @Body() dto: LoginDto,
    @Req() req: Request,
    @Res({ passthrough: true }) res: Response,
  ) {
    const result = await this.authService.login(dto, this.extractMeta(req));
    if (req.headers['x-client-platform'] === 'web') {
      this.setRefreshCookie(res, result.refreshToken);
    }
    return result;
  }

  @Post('refresh')
  @UseGuards(RateLimitGuard)
  @RateLimit(30, 60_000)
  @HttpCode(HttpStatus.OK)
  @ApiOperation({ summary: 'Rotate refresh token and issue new access token' })
  @ApiResponse({ status: 200, description: 'New token pair generated' })
  @ApiResponse({ status: 401, description: 'Expired or revoked session' })
  async refresh(
    @Body() dto: RefreshTokenDto,
    @Req() req: Request,
    @Res({ passthrough: true }) res: Response,
  ) {
    const result = await this.authService.refresh(dto, this.extractMeta(req));
    if (req.headers['x-client-platform'] === 'web') {
      this.setRefreshCookie(res, result.refreshToken);
    }
    return result;
  }

  @Post('logout')
  @UseGuards(JwtAuthGuard)
  @ApiBearerAuth()
  @HttpCode(HttpStatus.OK)
  @ApiOperation({ summary: 'Revoke active sessions and logout' })
  @ApiResponse({ status: 200, description: 'Session terminated' })
  async logout(
    @CurrentUser('userId') userId: string,
    @Req() req: Request,
    @Res({ passthrough: true }) res: Response,
  ) {
    res.clearCookie('emporium_refresh', { path: '/api/v1/auth' });
    return this.authService.logout(userId, this.extractMeta(req));
  }

  @Get('me')
  @UseGuards(JwtAuthGuard)
  @ApiBearerAuth()
  @ApiOperation({ summary: 'Get profile and permissions of authenticated user' })
  @ApiResponse({ status: 200, description: 'Profile details returned' })
  async getMe(@CurrentUser('userId') userId: string) {
    return this.authService.getMe(userId);
  }
}
