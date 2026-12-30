import type { Config } from 'jest';

/**
 * Jest configuration for @emporium/api.
 *
 * `transformIgnorePatterns` lets ts-jest compile the @nestjs/* packages that
 * ship untranspiled ESM sources in node_modules, which otherwise fail to load
 * with "Cannot use import statement outside a module".
 */
const config: Config = {
  moduleFileExtensions: ['js', 'json', 'ts'],
  rootDir: 'src',
  testRegex: '.*\\.spec\\.ts$',
  transform: {
    '^.+\\.(t|j)s$': 'ts-jest',
  },
  transformIgnorePatterns: ['/node_modules/(?!@nestjs/)'],
  moduleNameMapper: {
    '^src/(.*)$': '<rootDir>/$1',
  },
  collectCoverageFrom: ['**/*.(t|j)s'],
  coverageDirectory: '../coverage',
  testEnvironment: 'node',
};

export default config;
