import {
  MONEY_SCALE,
  parseDecimalToMinor,
  formatMinorToDecimal,
  calculateCommissionSplit,
  buildSaleLedgerLegs,
  assertLedgerBalanced,
} from './commission.rules';

describe('Financial commission rules & double-entry invariants', () => {
  it('parses and formats exact 4-decimal scaled BigInt values without float drift', () => {
    expect(parseDecimalToMinor('0')).toBe(0n);
    expect(parseDecimalToMinor('89.5')).toBe(895_000n);
    expect(parseDecimalToMinor('89.0001')).toBe(890_001n);
    expect(parseDecimalToMinor('0.1') + parseDecimalToMinor('0.2')).toBe(3_000n);
    expect(formatMinorToDecimal(parseDecimalToMinor('0.1') + parseDecimalToMinor('0.2'))).toBe('0.3000');
    expect(formatMinorToDecimal(-125_050n)).toBe('-12.5050');
    expect(MONEY_SCALE).toBe(10_000n);
  });

  it('rejects malformed decimal strings', () => {
    expect(() => parseDecimalToMinor('abc')).toThrow();
    expect(() => parseDecimalToMinor('12.34567')).toThrow();
    expect(() => parseDecimalToMinor('12.')).toThrow();
    expect(() => parseDecimalToMinor('')).toThrow();
  });

  it.each([
    ['FREE', '100.0000', '15.0000', '85.0000'],
    ['PRO', '100.0000', '10.0000', '90.0000'],
    ['PREMIUM', '100.0000', '7.0000', '93.0000'],
    ['FREE', '89.9900', '13.4985', '76.4915'],
    ['PREMIUM', '19.9999', '1.3999', '18.6000'],
  ] as const)('splits %s tier commission for %s exactly', (tier, gross, expectedPlatform, expectedSeller) => {
    const split = calculateCommissionSplit(parseDecimalToMinor(gross), tier);
    expect(formatMinorToDecimal(split.platformCutMinor)).toBe(expectedPlatform);
    expect(formatMinorToDecimal(split.sellerCutMinor)).toBe(expectedSeller);
    expect(split.platformCutMinor + split.sellerCutMinor).toBe(split.grossAmountMinor);
  });

  it('rejects negative gross amounts', () => {
    expect(() => calculateCommissionSplit(-1n, 'FREE')).toThrow('Gross amount cannot be negative.');
  });

  it('builds balanced double-entry sale ledger legs (debits === credits)', () => {
    const split = calculateCommissionSplit(parseDecimalToMinor('149.9900'), 'PRO');
    const legs = buildSaleLedgerLegs(split);
    expect(legs).toHaveLength(3);
    const totalDebits = legs.reduce((s, l) => s + l.debitMinor, 0n);
    const totalCredits = legs.reduce((s, l) => s + l.creditMinor, 0n);
    expect(totalDebits).toBe(split.grossAmountMinor);
    expect(totalCredits).toBe(split.grossAmountMinor);
    expect(totalDebits).toBe(totalCredits);
  });

  it('throws when ledger legs are unbalanced', () => {
    expect(() =>
      assertLedgerBalanced([
        { account: 'CUSTOMER_CLEARING', debitMinor: 100_000n, creditMinor: 0n },
        { account: 'SELLER_PAYABLE', debitMinor: 0n, creditMinor: 99_999n },
      ]),
    ).toThrow('Unbalanced ledger transaction');
  });
});
