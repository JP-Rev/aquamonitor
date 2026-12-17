export type Season = 'SUMMER' | 'WINTER';
export type Shape = 'RECTANGULAR' | 'CIRCULAR' | 'OVAL' | 'KIDNEY';
export type System = 'CHLORINE' | 'SALT';

export interface PoolConfig {
  id: number;
  name: string;
  shape: Shape;
  system: System;
  season: Season;
  lengthm: number;
  widthm: number;
  diameterm: number;
  depthminm: number;
  depthmaxm: number;
  manualliters: number | null;
}

export interface Product {
  id: string;
  name: string;
  subtitle: string;
  category: string;
  unit: 'GRAMS' | 'MILLILITERS';
  doseper1000l: number;
  winterdosemultiplier: number;
  summerfrequency: string;
  winterfrequency: string;
  stockamount: number;
  supportschlorine: boolean;
  supportssalt: boolean;
  usagetip: string;
}

export interface Expense {
  id: number;
  description: string;
  amount: number;
  category: string;
  season: Season;
  timestampmillis: number;
}
