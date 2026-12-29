import { ExecutionContext, ForbiddenException } from '@nestjs/common';
import { Reflector } from '@nestjs/core';
import { RolesGuard } from './roles.guard';

describe('RolesGuard (RBAC enforcement)', () => {
  let reflector: { getAllAndOverride: jest.Mock };
  let guard: RolesGuard;

  const makeContext = (user?: { roles?: string[]; permissions?: string[] }) =>
    ({
      getHandler: () => ({}),
      getClass: () => ({}),
      switchToHttp: () => ({
        getRequest: () => ({ user }),
      }),
    }) as unknown as ExecutionContext;

  beforeEach(() => {
    reflector = { getAllAndOverride: jest.fn() };
    guard = new RolesGuard(reflector as unknown as Reflector);
  });

  it('allows access when no roles or permissions metadata are attached', () => {
    reflector.getAllAndOverride.mockReturnValueOnce(undefined).mockReturnValueOnce(undefined);
    expect(guard.canActivate(makeContext())).toBe(true);
  });

  it('denies access when user is missing or has no roles array', () => {
    reflector.getAllAndOverride.mockReturnValueOnce(['SELLER']).mockReturnValueOnce(undefined);
    expect(() => guard.canActivate(makeContext(undefined))).toThrow(ForbiddenException);
  });

  it('denies access on role mismatch', () => {
    reflector.getAllAndOverride.mockReturnValueOnce(['MODERATOR']).mockReturnValueOnce(undefined);
    expect(() =>
      guard.canActivate(makeContext({ roles: ['BUYER'], permissions: [] })),
    ).toThrow(ForbiddenException);
  });

  it('denies access on permission mismatch even when role matches', () => {
    reflector.getAllAndOverride
      .mockReturnValueOnce(['FINANCE_MANAGER'])
      .mockReturnValueOnce(['financial.audit']);
    expect(() =>
      guard.canActivate(makeContext({ roles: ['FINANCE_MANAGER'], permissions: ['catalog.read'] })),
    ).toThrow(ForbiddenException);
  });

  it('allows SUPER_ADMIN bypass', () => {
    reflector.getAllAndOverride
      .mockReturnValueOnce(['FINANCE_MANAGER'])
      .mockReturnValueOnce(['financial.audit']);
    expect(guard.canActivate(makeContext({ roles: ['SUPER_ADMIN'], permissions: [] }))).toBe(true);
  });

  it('allows access when both role and granular permissions match', () => {
    reflector.getAllAndOverride
      .mockReturnValueOnce(['FINANCE_MANAGER', 'SUPER_ADMIN'])
      .mockReturnValueOnce(['financial.audit']);
    expect(
      guard.canActivate(
        makeContext({ roles: ['FINANCE_MANAGER'], permissions: ['financial.audit'] }),
      ),
    ).toBe(true);
  });
});
