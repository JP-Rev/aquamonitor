<div align="center">
<img width="1200" height="475" alt="GHBanner" src="https://ai.google.dev/static/site-assets/images/share-ais-513315318.png" />
</div>

# Mi Piscina

Aplicación Android para cálculos, productos, stock y gastos de mantenimiento.

## Run Locally

**Prerequisitos:** [Android Studio](https://developer.android.com/studio)


1. Abrí Android Studio y elegí **Open** sobre esta carpeta.
2. Esperá a que Gradle sincronice el proyecto.
3. Ejecutá la app en un emulador o dispositivo físico.

## Configuración de Supabase

1. En Supabase, abrí **SQL Editor** y ejecutá [`supabase/schema.sql`](supabase/schema.sql).
2. El archivo `.env` del proyecto contiene el Project URL y la clave pública configurados.
3. Volvé a sincronizar Gradle y ejecutá la app.

La app usa Supabase como almacenamiento compartido y conserva Room como caché local. Si Supabase no está disponible, los datos siguen disponibles localmente.

## Versión web

La versión web se puede abrir en Chrome, Edge, Firefox o Safari. La navegación principal está en la barra inferior.

Desde PowerShell, en esta carpeta, ejecutá:

```powershell
cd web
npm start
```

Luego abrí `http://localhost:4173`.
