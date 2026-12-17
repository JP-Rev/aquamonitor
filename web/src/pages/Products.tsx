import { useState } from 'react';
import type { Product, PoolConfig } from '../lib/types';
import { CATEGORY_LABELS } from '../lib/constants';
import { dose, doseText, seasonLabel, stockText } from '../lib/format';

interface ProductsProps {
  config: PoolConfig;
  products: Product[];
  onApply: (product: Product) => Promise<void>;
  onRestock: (product: Product, amount: number, cost: number) => Promise<void>;
}

export default function Products({
  config,
  products,
  onApply,
  onRestock,
}: ProductsProps) {
  const [filter, setFilter] = useState<string | null>(null);
  const [expandedTip, setExpandedTip] = useState<string | null>(null);
  const [restockProduct, setRestockProduct] = useState<Product | null>(null);

  const relevant = products.filter((p) =>
    config.system === 'SALT' ? p.supportssalt : p.supportschlorine
  );
  const categories = [...new Set(relevant.map((p) => p.category))];
  const visible = relevant.filter((p) => !filter || p.category === filter);

  return (
    <div className="mx-auto max-w-5xl px-5 py-6 pb-28">
      <header className="mb-5">
        <h1 className="text-3xl font-bold text-slate-900">
          Productos y stock
        </h1>
        <p className="mt-1 text-sm text-slate-500">
          Temporada {seasonLabel(config.season)}
        </p>
      </header>

      <div className="mb-4 flex flex-wrap gap-2">
        <FilterChip
          label={`Todos (${relevant.length})`}
          active={filter === null}
          onClick={() => setFilter(null)}
        />
        {categories.map((category) => (
          <FilterChip
            key={category}
            label={`${CATEGORY_LABELS[category] ?? category} (${
              relevant.filter((p) => p.category === category).length
            })`}
            active={filter === category}
            onClick={() => setFilter(category)}
          />
        ))}
      </div>

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
        {visible.map((product) => (
          <ProductCard
            key={product.id}
            product={product}
            config={config}
            tipOpen={expandedTip === product.id}
            onToggleTip={() =>
              setExpandedTip((open) => (open === product.id ? null : product.id))
            }
            onApply={() => onApply(product)}
            onRestock={() => setRestockProduct(product)}
          />
        ))}
      </div>

      {restockProduct && (
        <RestockDialog
          product={restockProduct}
          onClose={() => setRestockProduct(null)}
          onSubmit={async (amount, cost) => {
            await onRestock(restockProduct, amount, cost);
            setRestockProduct(null);
          }}
        />
      )}
    </div>
  );
}

function FilterChip({
  label,
  active,
  onClick,
}: {
  label: string;
  active: boolean;
  onClick: () => void;
}) {
  return (
    <button
      onClick={onClick}
      className={`rounded-full border px-3.5 py-1.5 text-sm transition ${
        active
          ? 'border-teal-700 bg-teal-700 text-white'
          : 'border-slate-200 bg-white text-slate-500 hover:border-teal-600 hover:text-teal-700'
      }`}
    >
      {label}
    </button>
  );
}

function ProductCard({
  product,
  config,
  tipOpen,
  onToggleTip,
  onApply,
  onRestock,
}: {
  product: Product;
  config: PoolConfig;
  tipOpen: boolean;
  onToggleTip: () => void;
  onApply: () => void;
  onRestock: () => void;
}) {
  const required = dose(product, config);
  const enough = product.stockamount >= required && required > 0;
  const dosesCount = required ? Math.floor(product.stockamount / required) : 0;
  const progress = Math.min(100, required ? (product.stockamount / (required * 6)) * 100 : 0);

  return (
    <article className="flex flex-col gap-3.5 rounded-2xl border border-slate-200 bg-white p-4 shadow-sm">
      <div className="flex items-start justify-between gap-3">
        <div>
          <h3 className="font-bold text-slate-900">{product.name}</h3>
          <span className="text-sm text-slate-500">{product.subtitle}</span>
        </div>
        <span className="shrink-0 rounded-full bg-teal-50 px-2.5 py-1 text-[11px] font-bold text-teal-800">
          {CATEGORY_LABELS[product.category] ?? product.category}
        </span>
      </div>

      <div className="rounded-2xl bg-teal-50 p-3.5">
        <span className="text-xs text-teal-800/70">
          Dosis recomendada ({seasonLabel(config.season)})
        </span>
        <div className="mt-0.5 text-2xl font-bold text-teal-900">
          {doseText(product, config)}
        </div>
        <div className="text-xs text-teal-800/70">
          {config.season === 'SUMMER'
            ? product.summerfrequency
            : product.winterfrequency}
        </div>
      </div>

      <div>
        <div className="flex items-center justify-between text-sm">
          <strong className="text-slate-800">Stock: {stockText(product)}</strong>
          <span className="text-slate-500">
            {dosesCount
              ? `Alcanza para ${dosesCount} dosis`
              : 'Sin dosis completa'}
          </span>
        </div>
        <div className="mt-2 h-2 overflow-hidden rounded-full bg-slate-100">
          <span
            className="block h-full rounded-full bg-teal-600 transition-all"
            style={{ width: `${Math.max(0, progress)}%` }}
          />
        </div>
      </div>

      {!enough && (
        <div className="rounded-xl bg-orange-50 px-3 py-2 text-sm text-orange-800">
          Stock insuficiente para la dosis actual
        </div>
      )}

      <div className="flex flex-wrap gap-2">
        <button
          onClick={onApply}
          disabled={product.stockamount <= 0}
          className="min-h-[42px] flex-1 rounded-xl bg-teal-700 px-4 font-bold text-white transition hover:bg-teal-800 disabled:opacity-50"
        >
          Aplicar dosis
        </button>
        <button
          onClick={onRestock}
          className="min-h-[42px] flex-1 rounded-xl bg-slate-100 px-4 font-bold text-slate-800 transition hover:bg-slate-200"
        >
          Reponer stock
        </button>
      </div>

      <button
        onClick={onToggleTip}
        className="w-full rounded-xl bg-slate-100 px-4 py-2.5 text-sm font-semibold text-slate-700 transition hover:bg-slate-200"
      >
        {tipOpen ? 'Ocultar modo de uso' : 'Ver modo de uso'}
      </button>
      {tipOpen && (
        <p className="rounded-xl bg-slate-50 px-3.5 py-2.5 text-sm text-slate-500">
          {product.usagetip}
        </p>
      )}
    </article>
  );
}

function RestockDialog({
  product,
  onClose,
  onSubmit,
}: {
  product: Product;
  onClose: () => void;
  onSubmit: (amount: number, cost: number) => Promise<void>;
}) {
  const [amount, setAmount] = useState('');
  const [cost, setCost] = useState('');
  const [saving, setSaving] = useState(false);

  return (
    <div className="fixed inset-0 z-30 flex items-end justify-center bg-slate-900/40 p-4 sm:items-center">
      <div className="w-full max-w-md rounded-2xl bg-white p-5 shadow-xl">
        <h2 className="text-lg font-bold text-slate-900">
          Reponer stock · {product.name}
        </h2>
        <form
          onSubmit={async (event) => {
            event.preventDefault();
            setSaving(true);
            await onSubmit(Number(amount), Number(cost || 0));
            setSaving(false);
          }}
        >
          <label className="mt-4 block">
            <span className="mb-1.5 block text-sm font-semibold text-slate-700">
              Cantidad a agregar ({product.unit === 'GRAMS' ? 'gramos' : 'mililitros'})
            </span>
            <input
              required
              type="number"
              min="0.01"
              step="0.01"
              value={amount}
              onChange={(event) => setAmount(event.target.value)}
              className="w-full rounded-xl border border-slate-200 px-3.5 py-2.5 outline-none focus:border-teal-600 focus:ring-2 focus:ring-teal-600/20"
            />
          </label>
          <label className="mt-3 block">
            <span className="mb-1.5 block text-sm font-semibold text-slate-700">
              Costo de compra (opcional)
            </span>
            <input
              type="number"
              min="0"
              step="1"
              value={cost}
              onChange={(event) => setCost(event.target.value)}
              className="w-full rounded-xl border border-slate-200 px-3.5 py-2.5 outline-none focus:border-teal-600 focus:ring-2 focus:ring-teal-600/20"
            />
          </label>
          <div className="mt-5 flex justify-end gap-2">
            <button
              type="button"
              onClick={onClose}
              className="rounded-xl bg-slate-100 px-4 py-2.5 font-bold text-slate-700"
            >
              Cancelar
            </button>
            <button
              type="submit"
              disabled={saving}
              className="rounded-xl bg-teal-700 px-4 py-2.5 font-bold text-white disabled:opacity-60"
            >
              {saving ? 'Guardando...' : 'Guardar'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
