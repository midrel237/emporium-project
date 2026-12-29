import { PrismaClient, FinancialAccountType } from '@prisma/client';

const prisma = new PrismaClient();

const PERMISSIONS = [
  { slug: 'products.read', description: 'Read catalog products' },
  { slug: 'products.create', description: 'Create draft or pending products' },
  { slug: 'products.update', description: 'Update owned products' },
  { slug: 'products.delete', description: 'Archive owned products' },
  { slug: 'products.publish', description: 'Publish or approve products for public visibility' },
  { slug: 'orders.read', description: 'View own orders' },
  { slug: 'orders.manage', description: 'Manage platform orders and disputes' },
  { slug: 'storefront.manage', description: 'Create and update seller storefront' },
  { slug: 'payouts.request', description: 'Submit seller payout withdrawal requests' },
  { slug: 'payouts.approve', description: 'Review and approve seller payout withdrawals' },
  { slug: 'moderation.review', description: 'Review flagged products and enforce policies' },
  { slug: 'users.manage', description: 'Inspect, verify, and suspend user accounts' },
  { slug: 'financial.audit', description: 'Read immutable financial ledger and audit logs' },
  { slug: 'system.manage', description: 'Configure platform settings and commission rates' },
];

const ROLE_DEFINITIONS: Array<{ name: string; description: string; permissions: string[] }> = [
  {
    name: 'VISITOR',
    description: 'Unauthenticated guest browsing public catalog.',
    permissions: ['products.read'],
  },
  {
    name: 'BUYER',
    description: 'Authenticated customer purchasing digital products.',
    permissions: ['products.read', 'orders.read'],
  },
  {
    name: 'SELLER',
    description: 'Standard creator (15% platform commission tier).',
    permissions: [
      'products.read',
      'products.create',
      'products.update',
      'products.delete',
      'orders.read',
      'storefront.manage',
      'payouts.request',
    ],
  },
  {
    name: 'PROFESSIONAL_SELLER',
    description: 'Professional creator (10% platform commission tier).',
    permissions: [
      'products.read',
      'products.create',
      'products.update',
      'products.delete',
      'orders.read',
      'storefront.manage',
      'payouts.request',
    ],
  },
  {
    name: 'PREMIUM_SELLER',
    description: 'Premium volume creator (7% platform commission tier).',
    permissions: [
      'products.read',
      'products.create',
      'products.update',
      'products.delete',
      'orders.read',
      'storefront.manage',
      'payouts.request',
    ],
  },
  {
    name: 'MODERATOR',
    description: 'Reviews flagged products and enforces marketplace guidelines.',
    permissions: ['products.read', 'products.publish', 'moderation.review'],
  },
  {
    name: 'SUPPORT_AGENT',
    description: 'Assists buyers and sellers with orders and tickets.',
    permissions: ['products.read', 'orders.read', 'orders.manage'],
  },
  {
    name: 'FINANCE_MANAGER',
    description: 'Audits ledger entries and approves seller payouts.',
    permissions: ['payouts.approve', 'financial.audit', 'orders.read'],
  },
  {
    name: 'SUPER_ADMIN',
    description: 'Full administrative control over EMPORIUM.',
    permissions: PERMISSIONS.map((p) => p.slug),
  },
];

const CURRENCIES = [
  { code: 'USD', symbol: '$', name: 'US Dollar', exchangeRateToUsd: '1.000000', isAfricanMobileMoneySupported: false },
  { code: 'EUR', symbol: '€', name: 'Euro', exchangeRateToUsd: '0.920000', isAfricanMobileMoneySupported: false },
  { code: 'XAF', symbol: 'FCFA', name: 'Central African CFA Franc', exchangeRateToUsd: '605.000000', isAfricanMobileMoneySupported: true },
  { code: 'XOF', symbol: 'CFA', name: 'West African CFA Franc', exchangeRateToUsd: '605.000000', isAfricanMobileMoneySupported: true },
  { code: 'GBP', symbol: '£', name: 'British Pound', exchangeRateToUsd: '0.790000', isAfricanMobileMoneySupported: false },
  { code: 'CAD', symbol: 'CA$', name: 'Canadian Dollar', exchangeRateToUsd: '1.360000', isAfricanMobileMoneySupported: false },
];

const FINANCIAL_ACCOUNTS: FinancialAccountType[] = [
  FinancialAccountType.CUSTOMER_CLEARING,
  FinancialAccountType.PLATFORM_REVENUE,
  FinancialAccountType.SELLER_PAYABLE,
  FinancialAccountType.WITHDRAWAL_CLEARING,
  FinancialAccountType.PROVIDER_FEES,
];

const SYSTEM_SETTINGS = [
  { key: 'commission.tier.free', value: '0.1500', description: 'Standard seller platform commission rate (15%)' },
  { key: 'commission.tier.pro', value: '0.1000', description: 'Professional seller platform commission rate (10%)' },
  { key: 'commission.tier.premium', value: '0.0700', description: 'Premium seller platform commission rate (7%)' },
];

async function main() {
  for (const perm of PERMISSIONS) {
    await prisma.permission.upsert({
      where: { slug: perm.slug },
      update: { description: perm.description },
      create: perm,
    });
  }

  for (const def of ROLE_DEFINITIONS) {
    const role = await prisma.role.upsert({
      where: { name: def.name },
      update: { description: def.description },
      create: { name: def.name, description: def.description },
    });

    for (const permSlug of def.permissions) {
      const perm = await prisma.permission.findUniqueOrThrow({ where: { slug: permSlug } });
      await prisma.rolePermission.upsert({
        where: { roleId_permissionId: { roleId: role.id, permissionId: perm.id } },
        update: {},
        create: { roleId: role.id, permissionId: perm.id },
      });
    }
  }

  for (const curr of CURRENCIES) {
    await prisma.currency.upsert({
      where: { code: curr.code },
      update: {
        symbol: curr.symbol,
        name: curr.name,
        exchangeRateToUsd: curr.exchangeRateToUsd,
        isAfricanMobileMoneySupported: curr.isAfricanMobileMoneySupported,
      },
      create: curr,
    });
  }

  for (const accountType of FINANCIAL_ACCOUNTS) {
    await prisma.financialAccount.upsert({
      where: { accountType },
      update: {},
      create: { accountType, balance: '0.0000', currency: 'USD' },
    });
  }

  for (const setting of SYSTEM_SETTINGS) {
    await prisma.systemSetting.upsert({
      where: { key: setting.key },
      update: { value: setting.value, description: setting.description },
      create: setting,
    });
  }

  console.log('Seed completed: 14 permissions, 9 roles, 6 currencies, 5 ledger accounts, 3 commission settings.');
}

main()
  .catch((err) => {
    console.error('Seed failed:', err);
    process.exit(1);
  })
  .finally(async () => {
    await prisma.$disconnect();
  });
