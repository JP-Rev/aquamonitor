import { createClient } from '@supabase/supabase-js';
import type { Expense, PoolConfig, Product } from './types';
import { DEFAULT_CONFIG, PRODUCTS_SEED } from './constants';

const supabaseUrl = import.meta.env.VITE_SUPABASE_URL as string | undefined;
const supabaseAnonKey = import.meta.env.VITE_SUPABASE_ANON_KEY as
  | string
  | undefined;

export const supabase =
  supabaseUrl && supabaseAnonKey
    ? createClient(supabaseUrl, supabaseAnonKey)
    : null;

export interface SyncResult {
  config: PoolConfig;
  products: Product[];
  expenses: Expense[];
  online: boolean;
}

export async function syncFromSupabase(): Promise<SyncResult> {
  if (!supabase) throw new Error('Supabase no configurado');
  const [configResult, productResult, expenseResult] = await Promise.all([
    supabase.from('pool_config').select('*'),
    supabase.from('products').select('*'),
    supabase.from('expenses').select('*').order('id', { ascending: false }),
  ]);

  const firstError =
    configResult.error || productResult.error || expenseResult.error;
  if (firstError) throw firstError;

  let configRows = (configResult.data ?? []) as PoolConfig[];
  let productRows = (productResult.data ?? []) as Product[];
  const expenseRows = (expenseResult.data ?? []) as Expense[];

  if (configRows.length === 0) {
    const { error } = await supabase.from('pool_config').upsert(DEFAULT_CONFIG);
    if (error) throw error;
    configRows = [DEFAULT_CONFIG];
  }
  if (productRows.length === 0) {
    const { error } = await supabase
      .from('products')
      .upsert(PRODUCTS_SEED, { onConflict: 'id' });
    if (error) throw error;
    productRows = PRODUCTS_SEED;
  }

  return {
    config: configRows.find((row) => row.id === 1) ?? configRows[0],
    products: productRows.length ? productRows : PRODUCTS_SEED,
    expenses: expenseRows,
    online: true,
  };
}

export async function saveConfigRemote(config: PoolConfig): Promise<void> {
  if (!supabase) throw new Error('Supabase no configurado');
  const { error } = await supabase.from('pool_config').upsert(config);
  if (error) throw error;
}

export async function saveSeasonRemote(season: string): Promise<void> {
  if (!supabase) throw new Error('Supabase no configurado');
  const { error } = await supabase
    .from('pool_config')
    .update({ season })
    .eq('id', 1);
  if (error) throw error;
}

export async function saveProductStockRemote(
  id: string,
  stockamount: number
): Promise<void> {
  if (!supabase) throw new Error('Supabase no configurado');
  const { error } = await supabase
    .from('products')
    .update({ stockamount })
    .eq('id', id);
  if (error) throw error;
}

export async function insertExpenseRemote(
  expense: Omit<Expense, 'id'>
): Promise<Expense> {
  if (!supabase) throw new Error('Supabase no configurado');
  const { data, error } = await supabase
    .from('expenses')
    .insert(expense)
    .select()
    .single();
  if (error) throw error;
  return data as Expense;
}

export async function deleteExpenseRemote(id: number): Promise<void> {
  if (!supabase) throw new Error('Supabase no configurado');
  const { error } = await supabase.from('expenses').delete().eq('id', id);
  if (error) throw error;
}
