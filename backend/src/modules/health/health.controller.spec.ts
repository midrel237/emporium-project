import { HttpStatus } from '@nestjs/common';
import { Response } from 'express';
import { HealthController } from './health.controller';
import { PrismaService } from '../../prisma/prisma.service';

describe('HealthController', () => {
  const makeMockRes = () => {
    const res: any = {
      status: jest.fn().mockReturnThis(),
      json: jest.fn().mockReturnThis(),
    };
    return res as Response & { status: jest.Mock; json: jest.Mock };
  };

  it('returns liveness ok payload', () => {
    const controller = new HealthController({ isHealthy: jest.fn() } as unknown as PrismaService);
    const body = controller.getLiveness();
    expect(body.status).toBe('ok');
    expect(body.service).toBe('EMPORIUM Authoritative API');
  });

  it('returns 200 CONNECTED when database health check passes', async () => {
    const prisma = { isHealthy: jest.fn().mockResolvedValue(true) };
    const controller = new HealthController(prisma as unknown as PrismaService);
    const res = makeMockRes();

    await controller.getReadiness(res);
    expect(res.status).toHaveBeenCalledWith(HttpStatus.OK);
    expect(res.json).toHaveBeenCalledWith(
      expect.objectContaining({ status: 'ok', database: 'CONNECTED' }),
    );
  });

  it('returns 503 DISCONNECTED when database is unreachable', async () => {
    const prisma = { isHealthy: jest.fn().mockResolvedValue(false) };
    const controller = new HealthController(prisma as unknown as PrismaService);
    const res = makeMockRes();

    await controller.getReadiness(res);
    expect(res.status).toHaveBeenCalledWith(HttpStatus.SERVICE_UNAVAILABLE);
    expect(res.json).toHaveBeenCalledWith(
      expect.objectContaining({ status: 'error', database: 'DISCONNECTED' }),
    );
  });
});
