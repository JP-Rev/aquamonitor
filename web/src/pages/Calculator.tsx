import { useMemo, useState } from 'react';
import type { PoolConfig, Shape, System } from '../lib/types';
import { formatLiters, liters } from '../lib/format';

interface CalculatorProps {
  config: PoolConfig;
  onSave: (config: PoolConfig) => Promise<void>;
}

const SHAPES: { value: Shape; label: string }[] = [
  { value: 'RECTANGULAR', label: 'Rectangular' },
  { value: 'CIRCULAR', label: 'Circular' },
  { value: 'OVAL', label: 'Ovalada' },
  { value: 'KIDNEY', label: 'Riñón / Irregular' },
];

export default function Calculator({ config, onSave }: CalculatorProps) {
  const [draft, setDraft] = useState<PoolConfig>(config);
  const [saving, setSaving] = useState(false);

  const estimated = useMemo(() => liters(draft), [draft]);

  function update<K extends keyof PoolConfig>(key: K, value: PoolConfig[K]) {
    setDraft((prev) => ({ ...prev, [key]: value }));
  }

  function field(name: keyof PoolConfig, label: string, step = '0.1') {
    const raw = draft[name];
    const value =
      name === 'manualliters' ? (raw == null ? '' : String(raw)) : String(raw);
    return (
      <label className="block">
        <span className="mb-1.5 block text-sm font-semibold text-slate-700">
          {label}
        </span>
        <input
          type="number"
          min="0"
          step={step}
          value={value}
          onChange={(event) => {
            const next = event.target.value;
            update(
              name,
              next === '' ? null : (Number(next) as PoolConfig[typeof name])
            );
          }}
          className="w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-slate-800 outline-none transition focus:border-teal-600 focus:ring-2 focus:ring-teal-600/20"
        />
      </label>
    );
  }

  return (
    <div className="mx-auto max-w-2xl px-5 py-6">
      <header className="mb-5">
        <h1 className="text-3xl font-bold text-slate-900">Calculadora</h1>
        <p className="mt-1 text-sm text-slate-500">
          Configurá el volumen y el sistema de tratamiento
        </p>
      </header>

      <form
        onSubmit={async (event) => {
          event.preventDefault();
          setSaving(true);
          await onSave(draft);
          setSaving(false);
        }}
        className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm"
      >
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
          <label className="block sm:col-span-2">
            <span className="mb-1.5 block text-sm font-semibold text-slate-700">
              Nombre
            </span>
            <input
              required
              value={draft.name}
              onChange={(event) => update('name', event.target.value)}
              className="w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-slate-800 outline-none transition focus:border-teal-600 focus:ring-2 focus:ring-teal-600/20"
            />
          </label>

          <label className="block">
            <span className="mb-1.5 block text-sm font-semibold text-slate-700">
              Forma
            </span>
            <select
              value={draft.shape}
              onChange={(event) => update('shape', event.target.value as Shape)}
              className="w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-slate-800 outline-none transition focus:border-teal-600 focus:ring-2 focus:ring-teal-600/20"
            >
              {SHAPES.map((shape) => (
                <option key={shape.value} value={shape.value}>
                  {shape.label}
                </option>
              ))}
            </select>
          </label>

          <label className="block">
            <span className="mb-1.5 block text-sm font-semibold text-slate-700">
              Sistema
            </span>
            <select
              value={draft.system}
              onChange={(event) => update('system', event.target.value as System)}
              className="w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-slate-800 outline-none transition focus:border-teal-600 focus:ring-2 focus:ring-teal-600/20"
            >
              <option value="CHLORINE">Cloro tradicional</option>
              <option value="SALT">Clorador salino</option>
            </select>
          </label>

          {field('lengthm', 'Largo (m)')}
          {field('widthm', 'Ancho (m)')}
          {field('diameterm', 'Diámetro (m)')}
          {field('depthminm', 'Profundidad mínima (m)')}
          {field('depthmaxm', 'Profundidad máxima (m)')}
          {field('manualliters', 'Litros manuales (opcional)', '1')}

          <label className="block sm:col-span-2">
            <span className="mb-1.5 block text-sm font-semibold text-slate-700">
              Temporada
            </span>
            <select
              value={draft.season}
              onChange={(event) =>
                update('season', event.target.value as PoolConfig['season'])
              }
              className="w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-slate-800 outline-none transition focus:border-teal-600 focus:ring-2 focus:ring-teal-600/20"
            >
              <option value="SUMMER">Verano</option>
              <option value="WINTER">Invierno</option>
            </select>
          </label>
        </div>

        <div className="mt-4 rounded-2xl bg-teal-50 p-4 text-teal-900">
          <strong>Volumen estimado:</strong> {formatLiters(estimated)}
        </div>

        <button
          type="submit"
          disabled={saving}
          className="mt-4 w-full rounded-xl bg-teal-700 py-3 font-bold text-white transition hover:bg-teal-800 disabled:opacity-60"
        >
          {saving ? 'Guardando...' : 'Guardar configuración'}
        </button>
      </form>
    </div>
  );
}
