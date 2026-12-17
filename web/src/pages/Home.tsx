import { useState } from 'react';
import {
  Droplets,
  Ruler,
  Sun,
  Snowflake,
  HelpCircle,
  Waves,
} from 'lucide-react';
import type { PoolConfig, Season } from '../lib/types';
import { HERO_IMAGE } from '../lib/constants';
import { currency, liters, seasonLabel } from '../lib/format';

interface HomeProps {
  config: PoolConfig;
  relevantProductCount: number;
  lowStockCount: number;
  expenses: { amount: number; season: Season }[];
  onGoTo: (route: 'calculator' | 'products') => void;
  onSeasonChange: (season: Season) => void;
}

export default function Home({
  config,
  relevantProductCount,
  lowStockCount,
  expenses,
  onGoTo,
  onSeasonChange,
}: HomeProps) {
  const [routineOpen, setRoutineOpen] = useState(false);

  const total = expenses
    .filter((e) => e.season === config.season)
    .reduce((sum, e) => sum + Number(e.amount), 0);
  const purchaseCount = expenses.filter((e) => e.season === config.season).length;

  const shapeLabel =
    config.shape === 'RECTANGULAR'
      ? 'Rectangular'
      : config.shape === 'CIRCULAR'
        ? 'Circular'
        : config.shape === 'OVAL'
          ? 'Ovalada'
          : 'Irregular';
  const systemLabel =
    config.system === 'SALT' ? 'Clorador salino' : 'Cloro tradicional';
  const cubic = (liters(config) / 1000).toLocaleString('es-AR', {
    maximumFractionDigits: 1,
  });

  const routineAdvice =
    config.season === 'SUMMER'
      ? 'Temporada alta: filtrá 8 a 10 horas al día y aplicá cloro al atardecer para evitar evaporación por UV.'
      : 'Temporada fría: reducí el filtrado y proteg\u00e9 el agua con invernador.';

  return (
    <div>
      <section className="relative overflow-hidden">
        <img
          src={HERO_IMAGE}
          alt="Piscina"
          className="absolute inset-0 h-full w-full object-cover"
        />
        <div className="absolute inset-0 bg-gradient-to-t from-[#071d31] via-[#071d31]/60 to-[#071d31]/30" />
        <div className="relative px-5 pt-5 pb-8">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2.5 text-white font-extrabold text-lg">
              <span className="grid h-9 w-9 place-items-center rounded-full bg-cyan-200 text-[#08243a]">
                <Waves size={18} />
              </span>
              {config.name}
            </div>
            <button
              onClick={() => onGoTo('calculator')}
              className="flex items-center gap-1.5 rounded-full border border-white/25 bg-[#14374f]/70 px-4 py-2 text-sm text-cyan-100 backdrop-blur transition hover:bg-[#1c4a68]/80"
            >
              <Ruler size={15} /> Medidas
            </button>
          </div>
          <p className="mt-7 text-sm text-slate-300">Volumen calculado</p>
          <div className="font-serif text-4xl text-white mt-1">
            {liters(config).toLocaleString('es-AR')} L
            <small className="ml-2 font-sans text-sm text-slate-300">
              ({cubic} m³)
            </small>
          </div>
          <div className="mt-3 flex gap-2 text-xs text-slate-200">
            <span className="rounded-full bg-white/10 px-3 py-1.5 backdrop-blur">
              {shapeLabel}
            </span>
            <span className="rounded-full bg-white/10 px-3 py-1.5 backdrop-blur">
              {systemLabel}
            </span>
          </div>
        </div>
      </section>

      <div className="px-5 py-4">
        <p className="text-xs uppercase tracking-wide text-slate-400">
          Temporada activa
        </p>
        <div className="mt-2 grid grid-cols-2 gap-3">
          {(['SUMMER', 'WINTER'] as Season[]).map((season) => (
            <button
              key={season}
              onClick={() => onSeasonChange(season)}
              className={`flex min-h-[76px] items-center gap-3 rounded-2xl p-3 text-left transition ${
                config.season === season
                  ? 'bg-slate-100 text-[#1b3f52] shadow-lg'
                  : 'bg-[#0e2a42] text-slate-400 hover:bg-[#123453]'
              }`}
            >
              {season === 'SUMMER' ? (
                <Sun size={24} className={config.season === season ? 'text-amber-500' : ''} />
              ) : (
                <Snowflake size={24} className={config.season === season ? 'text-sky-500' : ''} />
              )}
              <span>
                <strong className="block text-sm">{seasonLabel(season)}</strong>
                <small className="block text-[11px] opacity-70">
                  {season === 'SUMMER' ? 'Uso intensivo' : 'Mantenimiento'}
                </small>
              </span>
            </button>
          ))}
        </div>

        <div className="mt-4 grid grid-cols-2 gap-3">
          <article className="min-h-[86px] rounded-2xl bg-[#0e2a42] p-3.5">
            <span className="text-xs text-slate-400">
              Gasto {seasonLabel(config.season)}
            </span>
            <div className="mt-1.5 font-serif text-xl text-slate-100">
              {currency(total)}
            </div>
            <small className="text-[11px] text-slate-500">
              {purchaseCount} compras registradas
            </small>
          </article>
          <article className="min-h-[86px] rounded-2xl bg-[#0e2a42] p-3.5">
            <span className="text-xs text-slate-400">Stock productos</span>
            <div
              className={`mt-1.5 font-serif text-xl ${
                lowStockCount ? 'text-amber-300' : 'text-emerald-300'
              }`}
            >
              {lowStockCount ? 'Atención' : 'Stock completo'}
            </div>
            <small className="text-[11px] text-slate-500">
              {relevantProductCount} productos activos
            </small>
          </article>
        </div>

        <button
          onClick={() => onGoTo('products')}
          className="mt-4 grid w-full grid-cols-[44px_1fr_24px] items-center gap-2 rounded-2xl bg-gradient-to-br from-cyan-600 to-sky-800 p-3 text-left text-white transition hover:from-cyan-500 hover:to-sky-700"
        >
          <span className="grid h-10 w-10 place-items-center rounded-full border border-white/50">
            <HelpCircle size={18} />
          </span>
          <span>
            <strong className="block text-sm">¿Cómo está tu agua?</strong>
            <small className="block text-[11px] opacity-80">
              Mirá qué producto usar con dosis exactas
            </small>
          </span>
          <span aria-hidden>→</span>
        </button>

        <article className="mt-4 overflow-hidden rounded-2xl bg-[#0e2a42]">
          <div className="flex items-center justify-between bg-slate-100 px-4 py-3 text-[#08243a]">
            <strong className="font-serif text-lg">
              Rutina de {seasonLabel(config.season)}
            </strong>
            <button
              onClick={() => setRoutineOpen((open) => !open)}
              className="rounded-full bg-orange-200 px-3 py-1 text-[11px] font-semibold text-orange-900"
            >
              {config.season === 'SUMMER' ? 'Cloro intensivo' : 'Mantenimiento'}
            </button>
          </div>
          {routineOpen && (
            <div className="border-t border-white/10 px-4 py-3">
              <p className="text-xs text-slate-400">{routineAdvice}</p>
              <div className="mt-3 flex items-center justify-between text-sm text-sky-300">
                <span>
                  {config.season === 'SUMMER'
                    ? 'Filtrado diario'
                    : 'Filtrado de mantenimiento'}
                </span>
                <span className="text-[10px] text-slate-400">
                  {config.season === 'SUMMER'
                    ? 'Todos los días · 8 a 10 hs'
                    : 'Todos los días · 2 a 3 hs'}
                </span>
              </div>
              <p className="mt-2 text-[11px] text-slate-400">
                {config.season === 'SUMMER'
                  ? 'Dividí en dos ciclos diurnos y vaciá los canastos de skimmers.'
                  : 'Alcanza para mover el agua y evitar estancamiento o heladas en cañerías.'}
              </p>
            </div>
          )}
        </article>

        <div className="mt-4 flex items-center gap-2 rounded-2xl bg-[#0e2a42] p-3.5 text-slate-400">
          <Droplets size={18} className="text-cyan-300" />
          <p className="text-xs leading-relaxed">
            Configurá tu pileta en <strong className="text-slate-200">Medidas</strong> y las
            dosis se calculan automáticamente.
          </p>
        </div>
      </div>
    </div>
  );
}
