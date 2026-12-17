import { useEffect, useMemo, useState } from 'react';
import { Droplets, Calculator, Package, Wallet } from 'lucide-react';
import Home from './pages/Home';
import CalculatorPage from './pages/Calculator';
import ProductsPage from './pages/Products';
import ExpensesPage from './pages/Expenses';
import { syncFromSupabase, saveConfigRemote, saveSeasonRemote, saveProductStockRemote, insertExpenseRemote, deleteExpenseRemote } from './lib/supabaseClient';
import { DEFAULT_CONFIG, PRODUCTS_SEED } from './lib/constants';
import { dose } from './lib/format';
import type { Expense, PoolConfig, Product, Season } from './lib/types';

type Route = 'home' | 'calculator' | 'products' | 'expenses';

const NAV: { route: Route; label: string }[] = [
  { route: 'home', label: 'Inicio' },
  { route: 'calculator', label: 'Calculadora' },
  { route: 'products', label: 'Productos' },
  { route: 'expenses', label: 'Gastos' },
];

const NAV_ICONS: Record<Route, typeof Droplets> = {
  home: Droplets,
  calculator: Calculator,
  products: Package,
  expenses: Wallet,
};

export default function App() {
  const [route, setRoute] = useState<Route>('home');
  const [loading, setLoading] = useState(true);
  const [online, setOnline] = useState(true);
  const [toast, setToast] = useState<string | null>(null);
  const [config, setConfig] = useState<PoolConfig>(DEFAULT_CONFIG);
  const [products, setProducts] = useState<Product[]>(PRODUCTS_SEED);
  const [expenses, setExpenses] = useState<Expense[]>([]);

  useEffect(() => {
    (async () => {
      try {
        const result = await syncFromSupabase();
        setConfig(result.config);
        setProducts(result.products);
        setExpenses(result.expenses);
        setOnline(result.online);
      } catch {
        setOnline(false);
      } finally {
        setLoading(false);
      }
    })();
  }, []);

  useEffect(() => {
    if (!toast) return;
    const timer = setTimeout(() => setToast(null), 2600);
    return () => clearTimeout(timer);
  }, [toast]);

  const relevantProducts = useMemo(
    () =>
      products.filter((p) =>
        config.system === 'SALT' ? p.supportssalt : p.supportschlorine
      ),
    [products, config.system]
  );
  const lowStockCount = relevantProducts.filter(
    (p) => p.stockamount < dose(p, config)
  ).length;

  async function handleSeasonChange(season: Season) {
    setConfig((prev) => ({ ...prev, season }));
    try {
      await saveSeasonRemote(season);
      setOnline(true);
    } catch {
      setOnline(false);
    }
  }

  async function handleSaveConfig(next: PoolConfig) {
    setConfig(next);
    setToast('Configuración guardada');
    try {
      await saveConfigRemote(next);
      setOnline(true);
    } catch {
      setOnline(false);
      setToast('Guardado local (sin conexión)');
    }
  }

  async function handleApply(product: Product) {
    const amount = dose(product, config);
    const next = Math.max(0, product.stockamount - amount);
    setProducts((prev) =>
      prev.map((p) => (p.id === product.id ? { ...p, stockamount: next } : p))
    );
    setToast(`Aplicado: ${amount.toFixed(1)} de ${product.name}`);
    try {
      await saveProductStockRemote(product.id, next);
      setOnline(true);
    } catch {
      setOnline(false);
    }
  }

  async function handleRestock(product: Product, amount: number, cost: number) {
    if (!amount || amount <= 0) return;
    const next = product.stockamount + amount;
    setProducts((prev) =>
      prev.map((p) => (p.id === product.id ? { ...p, stockamount: next } : p))
    );
    if (cost > 0) {
      const expense: Omit<Expense, 'id'> = {
        description: `Reposición ${product.name}`,
        amount: cost,
        category: 'CHEMICALS',
        season: config.season,
        timestampmillis: Date.now(),
      };
      const tempId = -Date.now();
      setExpenses((prev) => [{ ...expense, id: tempId }, ...prev]);
      try {
        const saved = await insertExpenseRemote(expense);
        setExpenses((prev) =>
          prev.map((e) => (e.id === tempId ? saved : e))
        );
        setOnline(true);
      } catch {
        setOnline(false);
      }
    }
    setToast('Stock actualizado');
    try {
      await saveProductStockRemote(product.id, next);
      setOnline(true);
    } catch {
      setOnline(false);
    }
  }

  async function handleAddExpense(expense: Omit<Expense, 'id'>) {
    if (!expense.description || expense.amount <= 0) return;
    const tempId = -Date.now();
    setExpenses((prev) => [{ ...expense, id: tempId }, ...prev]);
    setToast('Gasto registrado');
    try {
      const saved = await insertExpenseRemote(expense);
      setExpenses((prev) => prev.map((e) => (e.id === tempId ? saved : e)));
      setOnline(true);
    } catch {
      setOnline(false);
      setToast('Guardado local (sin conexión)');
    }
  }

  async function handleDeleteExpense(id: number) {
    const previous = expenses;
    setExpenses((prev) => prev.filter((e) => e.id !== id));
    setToast('Gasto eliminado');
    if (id < 0) {
      // Registro que nunca llegó a la base: solo existía en memoria.
      return;
    }
    try {
      await deleteExpenseRemote(id);
      setOnline(true);
    } catch {
      setOnline(false);
      setExpenses(previous);
      setToast('No se pudo eliminar el gasto');
    }
  }

  if (loading) {
    return (
      <div className="grid min-h-screen place-items-center bg-[#071d31] text-cyan-100">
        <div className="flex items-center gap-3">
          <Droplets className="animate-pulse" />
          <span className="text-sm">Conectando...</span>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-[#071d31] pb-20 text-slate-800">
      <div
        className={`fixed right-3 top-2.5 z-20 rounded-full px-2.5 py-1 text-[11px] backdrop-blur ${
          online
            ? 'bg-emerald-900/70 text-emerald-200'
            : 'bg-orange-900/70 text-orange-200'
        }`}
      >
        {online ? 'Supabase conectado' : 'Modo local'}
      </div>

      <main>
        {route === 'home' && (
          <Home
            config={config}
            relevantProductCount={relevantProducts.length}
            lowStockCount={lowStockCount}
            expenses={expenses}
            onGoTo={setRoute}
            onSeasonChange={handleSeasonChange}
          />
        )}
        {route === 'calculator' && (
          <div className="bg-slate-50 min-h-screen">
            <CalculatorPage config={config} onSave={handleSaveConfig} />
          </div>
        )}
        {route === 'products' && (
          <div className="bg-slate-50 min-h-screen">
            <ProductsPage
              config={config}
              products={products}
              onApply={handleApply}
              onRestock={handleRestock}
            />
          </div>
        )}
        {route === 'expenses' && (
          <div className="bg-slate-50 min-h-screen">
            <ExpensesPage
              config={config}
              expenses={expenses}
              onAdd={handleAddExpense}
              onDelete={handleDeleteExpense}
            />
          </div>
        )}
      </main>

      <nav className="fixed inset-x-0 bottom-0 z-10 border-t border-white/10 bg-[#061b2b] pb-[env(safe-area-inset-bottom)] sm:mx-auto sm:max-w-md sm:rounded-t-2xl sm:border-x sm:border-white/15">
        <div className="grid grid-cols-4 px-2 py-1.5">
          {NAV.map((item) => {
            const Icon = NAV_ICONS[item.route];
            const active = route === item.route;
            return (
              <button
                key={item.route}
                onClick={() => setRoute(item.route)}
                className={`flex min-h-[48px] flex-col items-center justify-center gap-0.5 rounded-xl text-[11px] transition ${
                  active
                    ? 'bg-[#124357] text-cyan-100'
                    : 'text-slate-400 hover:text-slate-200'
                }`}
              >
                <Icon size={19} />
                {item.label}
              </button>
            );
          })}
        </div>
      </nav>

      {toast && (
        <div className="fixed inset-x-4 bottom-24 z-30 rounded-xl bg-slate-900 px-4 py-3 text-center text-sm text-white shadow-lg sm:inset-x-auto sm:right-5 sm:bottom-5 sm:text-left">
          {toast}
        </div>
      )}
    </div>
  );
}
