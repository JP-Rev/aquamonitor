# Mi Piscina / Aquamonitor

Aplicación para cálculo de litros, dosis de productos, stock y gastos de mantenimiento de la pileta.

El repositorio contiene dos clientes sobre la misma base de datos Supabase:

- `app/` — aplicación Android (Kotlin + Jetpack Compose, caché local con Room).
- `web/` — aplicación web (Vite + React + TypeScript + Tailwind), la versión publicada.

## 1. Base de datos (Supabase)

En el panel de Supabase, **SQL Editor**, ejecutar:

```
supabase/migrations/20261217190210_create_mi_piscina_schema.sql
```

Crea las tablas `pool_config`, `products` y `expenses`, habilita RLS con políticas públicas
(la app no tiene login: es single-tenant a propósito) y carga la configuración y el catálogo
inicial de productos. El script es idempotente: se puede volver a ejecutar sin duplicar datos.

La base en uso es el proyecto Supabase administrado desde Bolt (lo que Bolt llama
"Bolt Database"), el mismo que usa el deploy publicado. Un proyecto Supabase anterior quedó
en desuso: la app no lo referencia y no debe reutilizarse sin migrar los datos primero.

## 2. Aplicación web

```bash
cd web
cp .env.example .env     # completar VITE_SUPABASE_URL y VITE_SUPABASE_ANON_KEY
npm install
npm run dev              # desarrollo: http://localhost:5173
```

Build de producción:

```bash
cd web
npm run build            # genera web/dist
npm run preview          # sirve el build para verificarlo
```

Otros comandos: `npm run typecheck` (TypeScript) y `npm run lint` (ESLint).

`web/dist` es estático: se puede publicar en cualquier hosting (Bolt, Netlify, Nginx, etc.).
`web/public/_redirects` deja todas las rutas apuntando a `index.html`.

El deploy actual está en Bolt. Allí las variables `VITE_SUPABASE_URL` y `VITE_SUPABASE_ANON_KEY`
se cargan en la configuración del proyecto, no en el repositorio.

Las variables `VITE_*` quedan embebidas en el bundle, por eso **solo** debe usarse la clave
pública `anon`. Nunca la `service_role`.

Si la app no puede conectarse a Supabase, no falla: muestra el cartel **Modo local** y
trabaja con los datos precargados en memoria.

## 3. Aplicación Android

**Prerequisito:** [Android Studio](https://developer.android.com/studio)

1. Abrir Android Studio con **Open** sobre esta carpeta.
2. Copiar `.env.example` a `.env` y completar `SUPABASE_URL` y `SUPABASE_KEY`.
3. Sincronizar Gradle y ejecutar en un emulador o dispositivo.

## Notas

- `.env` y `web/.env` están ignorados por git. No commitear credenciales.
- La app Android mantiene Room como caché local; si Supabase no está disponible, los datos
  siguen estando en el dispositivo.
