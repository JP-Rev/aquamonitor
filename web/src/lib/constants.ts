import type { PoolConfig, Product } from './types';

export const DEFAULT_CONFIG: PoolConfig = {
  id: 1,
  name: 'Mi Piscina',
  shape: 'RECTANGULAR',
  system: 'CHLORINE',
  season:
    new Date().getMonth() >= 11 || new Date().getMonth() <= 2
      ? 'SUMMER'
      : 'WINTER',
  lengthm: 8,
  widthm: 4,
  diameterm: 4.5,
  depthminm: 1.2,
  depthmaxm: 1.8,
  manualliters: null,
};

type ProductSeed = [
  string, string, string, string, 'GRAMS' | 'MILLILITERS',
  number, number, string, string, number, boolean, boolean, string,
];

const productSeeds: ProductSeed[] = [
  ['cloro_granulado', 'Cloro Granulado Rápido', 'Desinfección diaria y recuperación', 'SANITIZER', 'GRAMS', 15, 0.5, '2 a 3 veces por semana', 'Cada 15 días', 5000, true, false, 'Disolver previamente en un balde con agua y repartir por los bordes al atardecer.'],
  ['pastillas_cloro', 'Pastillas Triple Acción', 'Cloro lento, alguicida y clarificador', 'SANITIZER', 'GRAMS', 4, 0.5, 'Reposición semanal en boya', 'Cada 2 a 3 semanas', 2000, true, false, 'Colocar en boya flotante o skimmer con la bomba en marcha.'],
  ['sal_piscina', 'Sal Pura para Clorador', 'Reposición para electrólisis salina', 'SANITIZER', 'GRAMS', 50, 0.4, 'Reposición mensual según nivel', 'Control cada 30 a 45 días', 25000, false, true, 'Esparcir por el perímetro con el clorador apagado y filtrar 6 horas antes de reactivar.'],
  ['baja_ph', 'Reductor de pH Líquido (pH-)', 'Baja alcalinidad y evita sarro/irritación', 'PH_BALANCE', 'MILLILITERS', 10, 0.6, 'Según medición (ideal 7,2 – 7,6)', 'Control quincenal', 3000, true, true, 'Diluir en balde con agua y volcar frente a los retornos con bomba encendida.'],
  ['sube_ph', 'Incrementador de pH (pH+)', 'Corrige agua ácida por lluvias intensas', 'PH_BALANCE', 'GRAMS', 10, 0.7, 'Cuando el pH baje de 7,2', 'Tras lluvias fuertes', 2000, true, true, 'Disolver en agua tibia y distribuir en forma pareja con el filtro funcionando.'],
  ['alguicida', 'Alguicida Concentrado', 'Previene agua verde y paredes resbaladizas', 'ALGAE', 'MILLILITERS', 3, 0.6, '1 vez por semana', 'Cada 15 a 20 días', 1000, true, true, 'Aplicar después de cepillar paredes y dejar filtrar al menos 4 horas.'],
  ['clarificador', 'Clarificador / Floculante', 'Agrupa partículas para recuperar brillo', 'CLARIFIER', 'MILLILITERS', 4, 0.5, 'Cada 10 días o tras mucho uso', 'Solo si pierde transparencia', 1500, true, true, 'Dejar decantar toda la noche con la bomba apagada y luego pasar barrefondo al desagüe.'],
  ['invernador', 'Invernador Multiacción', 'Mantiene el agua estable en temporada fría', 'SPECIALTY', 'MILLILITERS', 5, 1, 'No requerido en verano', 'Cada 30 días en invierno', 1000, true, true, 'Ideal antes de cubrir la piscina; reduce drásticamente el consumo de cloro.'],
  ['secuestrante_metales', 'Secuestrante de Metales y Cal', 'Evita manchas de hierro/cobre y turbidez', 'SPECIALTY', 'MILLILITERS', 5, 0.8, 'Al llenar o reponer agua de pozo', 'Según dureza del agua', 500, true, true, 'Aplicar antes de clorar si llenás la piscina con agua de pozo.'],
  ['estabilizador', 'Estabilizador de Cloro', 'Protege el cloro libre de los rayos UV', 'SPECIALTY', 'GRAMS', 15, 0.5, 'Inicio de temporada o tras recambio', 'Solo si se renueva el agua', 1000, true, true, 'Colocar en el skimmer lentamente; tarda hasta 24 h en disolverse por completo.'],
];

export const PRODUCTS_SEED: Product[] = productSeeds.map(
  ([id, name, subtitle, category, unit, doseper1000l, winterdosemultiplier, summerfrequency, winterfrequency, stockamount, supportschlorine, supportssalt, usagetip]) => ({
    id, name, subtitle, category, unit, doseper1000l, winterdosemultiplier,
    summerfrequency, winterfrequency, stockamount, supportschlorine, supportssalt, usagetip,
  })
);

export const CATEGORY_LABELS: Record<string, string> = {
  SANITIZER: 'Desinfección',
  PH_BALANCE: 'Control de pH',
  ALGAE: 'Antialgas',
  CLARIFIER: 'Clarificador',
  SPECIALTY: 'Especiales',
};

export const EXPENSE_CATEGORIES: Record<string, string> = {
  CHEMICALS: 'Químicos',
  ACCESSORIES: 'Accesorios',
  MAINTENANCE: 'Limpieza y service',
  WATER_ENERGY: 'Agua y energía',
  OTHER: 'Otros',
};

export const HERO_IMAGE = '/pool-hero.jpg';
