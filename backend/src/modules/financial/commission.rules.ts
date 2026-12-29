// Exact decimal arithmetic using scaled integer minor units (scale = 10_000 for NUMERIC(18,4)).
// Never uses IEEE-754 floating-point math for financial calculations.

export const MONEY_SCALE = 10_000n;

export const COMMISSION_RATES_BPS = {
  FREE: 1500n, // 15.00%
  PRO: 1000n, // 10.00%
  PREMIUM: 700n, // 7.00%
} as const;

export type CommissionTierKey = keyof typeof COMMISSION_RATES_BPS;

export interface CommissionSplit {
  grossAmountMinor: bigint;
  commissionRateBps: bigint;
  platformCutMinor: bigint;
  sellerCutMinor: bigint;
}

export interface LedgerLeg {
  account:
    | 'CUSTOMER_CLEARING'
    | 'PLATFORM_REVENUE'
    | 'SELLER_PAYABLE'
    | 'WITHDRAWAL_CLEARING'
    | 'PROVIDER_FEES';
  debitMinor: bigint;
  creditMinor: bigint;
}

/**
 * Parses a decimal string (e.g. "89.0000" or "89.5") into scaled BigInt minor units (scale 10^4).
 */
export function parseDecimalToMinor(value: string): bigint {
  const trimmed = value.trim();
  if (!/^-?\d+(\.\d{1,4})?$/.test(trimmed)) {
    throw new Error(`Invalid monetary decimal format: "${value}"`);
  }
  const negative = trimmed.startsWith('-');
  const unsigned = negative ? trimmed.slice(1) : trimmed;
  const [intPart, fracPart = ''] = unsigned.split('.');
  const paddedFrac = fracPart.padEnd(4, '0');
  const minor = BigInt(intPart) * MONEY_SCALE + BigInt(paddedFrac);
  return negative ? -minor : minor;
}

export function formatMinorToDecimal(minor: bigint): string {
  const negative = minor < 0n;
  const abs = negative ? -minor : minor;
  const intPart = abs / MONEY_SCALE;
  const fracPart = (abs % MONEY_SCALE).toString().padStart(4, '0');
  return `${negative ? '-' : ''}${intPart}.${fracPart}`;
}

/**
 * Computes server-authoritative platform commission and seller payable split.
 * Rounding goes in favor of deterministic conservation: sellerCut = gross - platformCut.
 */
export function calculateCommissionSplit(
  grossAmountMinor: bigint,
  tier: CommissionTierKey,
): CommissionSplit {
  if (grossAmountMinor < 0n) {
    throw new Error('Gross amount cannot be negative.');
  }
  const bps = COMMISSION_RATES_BPS[tier];
  const platformCutMinor = (grossAmountMinor * bps) / 10_000n;
  const sellerCutMinor = grossAmountMinor - platformCutMinor;
  return {
    grossAmountMinor,
    commissionRateBps: bps,
    platformCutMinor,
    sellerCutMinor,
  };
}

/**
 * Builds balanced double-entry ledger legs for a verified purchase.
 * Guarantees TOTAL DEBITS === TOTAL CREDITS.
 */
export function buildSaleLedgerLegs(split: CommissionSplit): LedgerLeg[] {
  const legs: LedgerLeg[] = [
    { account: 'CUSTOMER_CLEARING', debitMinor: split.grossAmountMinor, creditMinor: 0n },
    { account: 'PLATFORM_REVENUE', debitMinor: 0n, creditMinor: split.platformCutMinor },
    { account: 'SELLER_PAYABLE', debitMinor: 0n, creditMinor: split.sellerCutMinor },
  ];
  assertLedgerBalanced(legs);
  return legs;
}

export function assertLedgerBalanced(legs: LedgerLeg[]): void {
  const totalDebits = legs.reduce((sum, l) => sum + l.debitMinor, 0n);
  const totalCredits = legs.reduce((sum, l) => sum + l.creditMinor, 0n);
  if (totalDebits !== totalCredits) {
    throw new Error(
      `Unbalanced ledger transaction: debits=${formatMinorToDecimal(totalDebits)} credits=${formatMinorToDecimal(totalCredits)}`,
    );
  }
}
