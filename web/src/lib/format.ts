import type { PoolConfig, Product } from './types';

export function liters(config: PoolConfig): number {
  if (config.manualliters && config.manualliters > 0) {
    return Math.round(config.manualliters);
  }
  const average = (Number(config.depthminm) + Number(config.depthmaxm)) / 2;
  let cubic: number;
  if (config.shape === 'CIRCULAR') {
    cubic = Math.PI * (Number(config.diameterm) / 2) ** 2 * average;
  } else if (config.shape === 'OVAL') {
    cubic = Number(config.lengthm) * Number(config.widthm) * average * 0.89;
  } else if (config.shape === 'KIDNEY') {
    cubic = Number(config.lengthm) * Number(config.widthm) * average * 0.85;
  } else {
    cubic = Number(config.lengthm) * Number(config.widthm) * average;
  }
  return Math.max(0, Math.round(cubic * 1000));
}

export function formatLiters(value: number): string {
  return new Intl.NumberFormat('es-AR').format(value) + ' L';
}

export function currency(value: number): string {
  return new Intl.NumberFormat('es-AR', {
    style: 'currency',
    currency: 'ARS',
    maximumFractionDigits: 0,
  }).format(value);
}

export function dose(product: Product, config: PoolConfig): number {
  const seasonMultiplier =
    config.season === 'WINTER' ? product.winterdosemultiplier : 1;
  return (
    (liters(config) / 1000) * product.doseper1000l * seasonMultiplier
  );
}

export function formatAmount(value: number, unit: Product['unit']): string {
  if (unit === 'GRAMS') {
    return value >= 1000
      ? `${(value / 1000).toLocaleString('es-AR', { maximumFractionDigits: 2 })} kg`
      : `${value.toLocaleString('es-AR', { maximumFractionDigits: 1 })} g`;
  }
  return value >= 1000
    ? `${(value / 1000).toLocaleString('es-AR', { maximumFractionDigits: 2 })} L`
    : `${value.toLocaleString('es-AR', { maximumFractionDigits: 1 })} ml`;
}

export function stockText(product: Product): string {
  return formatAmount(product.stockamount, product.unit);
}

export function doseText(product: Product, config: PoolConfig): string {
  return formatAmount(dose(product, config), product.unit);
}

export function seasonLabel(season: string): string {
  return season === 'SUMMER' ? 'Verano' : 'Invierno';
}
