import { useState } from 'react';
import type { Expense, Season } from '../lib/types';
import { EXPENSE_CATEGORIES } from '../lib/constants';
import { currency, seasonLabel } from '../lib/format';

interface ExpensesProps {
  config: { season: Season };
  expenses: Expense[];
  onAdd: (
    expense: Omit<Expense, 'id'>
  ) => Promise<void>;
  onDelete: (id: number) => Promise<void>;
}

export default function Expenses({
  expenses,
  onAdd,
  onDelete,
}: ExpensesProps) {
  const [filter, setFilter] = useState<Season | null>(null);
  const [dialogOpen, setDialogOpen] = useState(false);

  const filtered = expenses.filter((e) => !filter || e.season === filter);
  const total = filtered.reduce((sum, e) => sum + Number(e.amount), 0);
  const byCategory = Object.keys(EXPENSE_CATEGORIES)
    .map((category) => [
      category,
      filtered
        .filter((e) => e.category === category)
        .reduce((sum, e) => sum + Number(e.amount), 0),
    ])
    .filter(([, amount]) => Number(amount) > 0) as [string, number][];

  const byMonth: Record<string, number> = {};
  filtered.forEach((expense) => {
    const date = new Date(expense.timestampmillis || Date.now());
    const key = date.toLocaleDateString('es-AR', {
      month: 'long',
      year: 'numeric',
    });
    byMonth[key] = (byMonth[key] || 0) + Number(expense.amount);
  });

  return (
    <div className="mx-auto max-w-3xl px-5 py-6 pb-28">
      <header className="mb-5">
        <h1 className="text-3xl font-bold text-slate-900">
          Gastos de temporada
        </h1>
        <p className="mt-1 text-sm text-slate-500">
          Totales por categoría y movimiento
        </p>
      </header>

      <div className="mb-4 flex flex-wrap gap-2">
        <Chip label="Todas" active={filter === null} onClick={() => setFilter(null)} />
        <Chip
          label="Verano"
          active={filter === 'SUMMER'}
          onClick={() => setFilter('SUMMER')}
        />
        <Chip
          label="Invierno"
          active={filter === 'WINTER'}
          onClick={() => setFilter('WINTER')}
        />
      </div>

      <article className="rounded-2xl bg-gradient-to-br from-teal-800 to-teal-600 p-5 text-white shadow-sm">
        <span className="text-sm text-teal-100">Total</span>
        <div className="mt-1 text-4xl font-bold">{currency(total)}</div>
        <button
          onClick={() => setDialogOpen(true)}
          className="mt-3 min-h-[42px] rounded-xl bg-white px-4 py-2 font-bold text-teal-800 transition hover:bg-teal-50"
        >
          + Registrar gasto
        </button>
      </article>

      {byCategory.length > 0 && (
        <div className="mt-4 grid grid-cols-1 gap-4 sm:grid-cols-2">
          <article className="rounded-2xl border border-slate-200 bg-white p-4 shadow-sm">
            <h3 className="font-bold text-slate-900">Por categoría</h3>
            <div className="mt-2 grid gap-2">
              {byCategory.map(([category, amount]) => (
                <div key={category} className="flex justify-between text-sm">
                  <span className="text-slate-600">
                    {EXPENSE_CATEGORIES[category] ?? category}
                  </span>
                  <strong className="text-slate-900">{currency(amount)}</strong>
                </div>
              ))}
            </div>
          </article>
          <article className="rounded-2xl border border-slate-200 bg-white p-4 shadow-sm">
            <h3 className="font-bold text-slate-900">Mes por mes</h3>
            <div className="mt-2 grid gap-2">
              {Object.entries(byMonth).map(([month, amount]) => (
                <div key={month} className="flex justify-between text-sm">
                  <span className="text-slate-600">{month}</span>
                  <strong className="text-slate-900">{currency(amount)}</strong>
                </div>
              ))}
            </div>
          </article>
        </div>
      )}

      <div className="mt-4 grid gap-3">
        {filtered.length ? (
          filtered.map((expense) => (
            <article
              key={expense.id}
              className="flex items-center justify-between gap-3 rounded-2xl border border-slate-200 bg-white p-4 shadow-sm"
            >
              <div className="min-w-0">
                <strong className="block truncate text-slate-900">
                  {expense.description}
                </strong>
                <span className="text-xs text-slate-500">
                  {EXPENSE_CATEGORIES[expense.category] ?? expense.category} ·{' '}
                  {seasonLabel(expense.season)} ·{' '}
                  {new Date(expense.timestampmillis || Date.now()).toLocaleDateString(
                    'es-AR'
                  )}
                </span>
              </div>
              <div className="flex shrink-0 items-center gap-2">
                <strong className="text-slate-900">
                  {currency(Number(expense.amount))}
                </strong>
                <button
                  onClick={() => onDelete(expense.id)}
                  className="rounded-xl bg-red-50 px-3 py-2 text-sm font-bold text-red-700 transition hover:bg-red-100"
                >
                  Eliminar
                </button>
              </div>
            </article>
          ))
        ) : (
          <article className="rounded-2xl border border-slate-200 bg-white p-4 text-center shadow-sm">
            <h3 className="font-bold text-slate-900">Todavía no hay gastos</h3>
            <p className="mt-1 text-sm text-slate-500">
              Registrá una compra o una reposición de stock.
            </p>
          </article>
        )}
      </div>

      {dialogOpen && (
        <AddExpenseDialog
          onClose={() => setDialogOpen(false)}
          onSubmit={async (expense) => {
            await onAdd(expense);
            setDialogOpen(false);
          }}
        />
      )}
    </div>
  );
}

function Chip({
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

function AddExpenseDialog({
  onClose,
  onSubmit,
}: {
  onClose: () => void;
  onSubmit: (expense: Omit<Expense, 'id'>) => Promise<void>;
}) {
  const [description, setDescription] = useState('');
  const [amount, setAmount] = useState('');
  const [category, setCategory] = useState('CHEMICALS');
  const [season, setSeason] = useState<Season>('SUMMER');
  const [saving, setSaving] = useState(false);

  return (
    <div className="fixed inset-0 z-30 flex items-end justify-center bg-slate-900/40 p-4 sm:items-center">
      <div className="w-full max-w-md rounded-2xl bg-white p-5 shadow-xl">
        <h2 className="text-lg font-bold text-slate-900">Registrar gasto</h2>
        <form
          onSubmit={async (event) => {
            event.preventDefault();
            setSaving(true);
            await onSubmit({
              description: description.trim(),
              amount: Number(amount),
              category,
              season,
              timestampmillis: Date.now(),
            });
            setSaving(false);
          }}
        >
          <label className="mt-4 block">
            <span className="mb-1.5 block text-sm font-semibold text-slate-700">
              Descripción
            </span>
            <input
              required
              value={description}
              onChange={(event) => setDescription(event.target.value)}
              className="w-full rounded-xl border border-slate-200 px-3.5 py-2.5 outline-none focus:border-teal-600 focus:ring-2 focus:ring-teal-600/20"
            />
          </label>
          <label className="mt-3 block">
            <span className="mb-1.5 block text-sm font-semibold text-slate-700">
              Importe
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
              Categoría
            </span>
            <select
              value={category}
              onChange={(event) => setCategory(event.target.value)}
              className="w-full rounded-xl border border-slate-200 px-3.5 py-2.5 outline-none focus:border-teal-600 focus:ring-2 focus:ring-teal-600/20"
            >
              {Object.entries(EXPENSE_CATEGORIES).map(([value, label]) => (
                <option key={value} value={value}>
                  {label}
                </option>
              ))}
            </select>
          </label>
          <label className="mt-3 block">
            <span className="mb-1.5 block text-sm font-semibold text-slate-700">
              Temporada
            </span>
            <select
              value={season}
              onChange={(event) => setSeason(event.target.value as Season)}
              className="w-full rounded-xl border border-slate-200 px-3.5 py-2.5 outline-none focus:border-teal-600 focus:ring-2 focus:ring-teal-600/20"
            >
              <option value="SUMMER">Verano</option>
              <option value="WINTER">Invierno</option>
            </select>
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
