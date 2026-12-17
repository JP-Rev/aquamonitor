package com.example.domain

object PoolCatalogData {
  val defaultProducts: List<PoolProduct> =
    listOf(
      PoolProduct(
        id = "cloro_granulado",
        name = "Cloro Granulado Rápido",
        subtitle = "Desinfección diaria y recuperación",
        category = ProductCategory.SANITIZER,
        unit = ProductUnit.GRAMS,
        dosePer1000L = 15.0,
        winterDoseMultiplier = 0.5,
        summerFrequency = "2 a 3 veces por semana",
        winterFrequency = "Cada 15 días",
        stockAmount = 5000.0,
        supportsChlorine = true,
        supportsSalt = false,
        usageTip = "Disolver previamente en un balde con agua y repartir por los bordes al atardecer.",
      ),
      PoolProduct(
        id = "pastillas_cloro",
        name = "Pastillas Triple Acción",
        subtitle = "Cloro lento, alguicida y clarificador",
        category = ProductCategory.SANITIZER,
        unit = ProductUnit.GRAMS,
        dosePer1000L = 4.0,
        winterDoseMultiplier = 0.5,
        summerFrequency = "Reposición semanal en boya",
        winterFrequency = "Cada 2 a 3 semanas",
        stockAmount = 2000.0,
        supportsChlorine = true,
        supportsSalt = false,
        usageTip = "Colocar en boya flotante o skimmer con la bomba en marcha.",
      ),
      PoolProduct(
        id = "sal_piscina",
        name = "Sal Pura para Clorador",
        subtitle = "Reposición para electrólisis salina",
        category = ProductCategory.SANITIZER,
        unit = ProductUnit.GRAMS,
        dosePer1000L = 50.0,
        winterDoseMultiplier = 0.4,
        summerFrequency = "Reposición mensual según nivel",
        winterFrequency = "Control cada 30 a 45 días",
        stockAmount = 25000.0,
        supportsChlorine = false,
        supportsSalt = true,
        usageTip = "Esparcir por el perímetro con el clorador apagado y filtrar 6 horas antes de reactivar.",
      ),
      PoolProduct(
        id = "baja_ph",
        name = "Reductor de pH Líquido (pH-)",
        subtitle = "Baja alcalinidad y evita sarro/irritación",
        category = ProductCategory.PH_BALANCE,
        unit = ProductUnit.MILLILITERS,
        dosePer1000L = 10.0,
        winterDoseMultiplier = 0.6,
        summerFrequency = "Según medición (ideal 7,2 – 7,6)",
        winterFrequency = "Control quincenal",
        stockAmount = 3000.0,
        supportsChlorine = true,
        supportsSalt = true,
        usageTip = "Diluir en balde con agua y volcar frente a los retornos con bomba encendida.",
      ),
      PoolProduct(
        id = "sube_ph",
        name = "Incrementador de pH (pH+)",
        subtitle = "Corrige agua ácida por lluvias intensas",
        category = ProductCategory.PH_BALANCE,
        unit = ProductUnit.GRAMS,
        dosePer1000L = 10.0,
        winterDoseMultiplier = 0.7,
        summerFrequency = "Cuando el pH baje de 7,2",
        winterFrequency = "Tras lluvias fuertes",
        stockAmount = 2000.0,
        supportsChlorine = true,
        supportsSalt = true,
        usageTip = "Disolver en agua tibia y distribuir en forma pareja con el filtro funcionando.",
      ),
      PoolProduct(
        id = "alguicida",
        name = "Alguicida Concentrado",
        subtitle = "Previene agua verde y paredes resbaladizas",
        category = ProductCategory.ALGAE,
        unit = ProductUnit.MILLILITERS,
        dosePer1000L = 3.0,
        winterDoseMultiplier = 0.6,
        summerFrequency = "1 vez por semana",
        winterFrequency = "Cada 15 a 20 días",
        stockAmount = 1000.0,
        supportsChlorine = true,
        supportsSalt = true,
        usageTip = "Aplicar después de cepillar paredes y dejar filtrar al menos 4 horas.",
      ),
      PoolProduct(
        id = "clarificador",
        name = "Clarificador / Floculante",
        subtitle = "Agrupa partículas para recuperar brillo",
        category = ProductCategory.CLARIFIER,
        unit = ProductUnit.MILLILITERS,
        dosePer1000L = 4.0,
        winterDoseMultiplier = 0.5,
        summerFrequency = "Cada 10 días o tras mucho uso",
        winterFrequency = "Solo si pierde transparencia",
        stockAmount = 1500.0,
        supportsChlorine = true,
        supportsSalt = true,
        usageTip = "Dejar decantar toda la noche con la bomba apagada y luego pasar barrefondo al desagüe.",
      ),
      PoolProduct(
        id = "invernador",
        name = "Invernador Multiacción",
        subtitle = "Mantiene el agua estable en temporada fría",
        category = ProductCategory.SPECIALTY,
        unit = ProductUnit.MILLILITERS,
        dosePer1000L = 5.0,
        winterDoseMultiplier = 1.0,
        summerFrequency = "No requerido en verano",
        winterFrequency = "Cada 30 días en invierno",
        stockAmount = 1000.0,
        supportsChlorine = true,
        supportsSalt = true,
        usageTip = "Ideal antes de cubrir la piscina; reduce drásticamente el consumo de cloro.",
      ),
      PoolProduct(
        id = "secuestrante_metales",
        name = "Secuestrante de Metales y Cal",
        subtitle = "Evita manchas de hierro/cobre y turbidez",
        category = ProductCategory.SPECIALTY,
        unit = ProductUnit.MILLILITERS,
        dosePer1000L = 5.0,
        winterDoseMultiplier = 0.8,
        summerFrequency = "Al llenar o reponer agua de pozo",
        winterFrequency = "Según dureza del agua",
        stockAmount = 500.0,
        supportsChlorine = true,
        supportsSalt = true,
        usageTip = "Aplicar antes de clorar si llenás la piscina con agua de pozo.",
      ),
      PoolProduct(
        id = "estabilizador",
        name = "Estabilizador de Cloro",
        subtitle = "Protege el cloro libre de los rayos UV",
        category = ProductCategory.SPECIALTY,
        unit = ProductUnit.GRAMS,
        dosePer1000L = 15.0,
        winterDoseMultiplier = 0.5,
        summerFrequency = "Inicio de temporada o tras recambio",
        winterFrequency = "Solo si se renueva el agua",
        stockAmount = 1000.0,
        supportsChlorine = true,
        supportsSalt = true,
        usageTip = "Colocar en el skimmer lentamente; tarda hasta 24 h en disolverse por completo.",
      ),
    )

  val diagnosisSituations: List<WaterDiagnosisSituation> =
    listOf(
      WaterDiagnosisSituation(
        id = "agua_verde",
        symptomTitle = "Agua verde o con algas visibles",
        shortTag = "Algas",
        probableCause = "Nivel de cloro insuficiente sumado a altas temperaturas o falta de filtrado.",
        recommendedProductId = "cloro_granulado",
        doseMultiplier = 2.0,
        practicalAdvice = "Cepillá paredes y fondo, ajustá el pH entre 7,2 y 7,4 y aplicá dosis de choque al caer el sol.",
        forChlorine = true,
        forSalt = false,
      ),
      WaterDiagnosisSituation(
        id = "agua_verde_sal",
        symptomTitle = "Agua verde en piscina de sal",
        shortTag = "Algas / Clorador",
        probableCause = "Horas de electrólisis insuficientes, célula sucia o falta de alguicida tras lluvia.",
        recommendedProductId = "alguicida",
        doseMultiplier = 1.5,
        practicalAdvice = "Activá el modo Boost del clorador 24 horas, cepillá paredes y reforzá con alguicida sin cobre.",
        forChlorine = false,
        forSalt = true,
      ),
      WaterDiagnosisSituation(
        id = "agua_turbia",
        symptomTitle = "Agua turbia, opaca o lechosa",
        shortTag = "Turbidez",
        probableCause = "Micropartículas en suspensión, filtro saturado o pH elevado.",
        recommendedProductId = "clarificador",
        doseMultiplier = 1.0,
        practicalAdvice = "Hacé un retrolavado del filtro, aplicá clarificador con bomba 2 h y aspirá al desagüe al día siguiente.",
      ),
      WaterDiagnosisSituation(
        id = "olor_cloro",
        symptomTitle = "Olor fuerte a cloro y ardor en ojos",
        shortTag = "Cloraminas",
        probableCause = "Paradoja del cloro: hay cloraminas acumuladas por falta de cloro libre activo o pH alto.",
        recommendedProductId = "cloro_granulado",
        doseMultiplier = 1.5,
        practicalAdvice = "Primero bajá el pH a 7,2 y realizá una cloración de choque nocturna para oxidar las cloraminas.",
        forChlorine = true,
        forSalt = false,
      ),
      WaterDiagnosisSituation(
        id = "ph_alto",
        symptomTitle = "pH alto (mayor a 7,6)",
        shortTag = "Alcalinidad alta",
        probableCause = "Aireación intensa, agua dura o uso frecuente de cloro líquido/hipoclorito.",
        recommendedProductId = "baja_ph",
        doseMultiplier = 1.0,
        practicalAdvice = "Un pH alto inutiliza hasta el 50 % del cloro. Corregilo en dos etapas separadas por 4 horas.",
      ),
      WaterDiagnosisSituation(
        id = "ph_bajo",
        symptomTitle = "pH bajo (menor a 7,2)",
        shortTag = "Agua ácida",
        probableCause = "Lluvias abundantes o exceso de pastillas ácidas en la boya.",
        recommendedProductId = "sube_ph",
        doseMultiplier = 1.0,
        practicalAdvice = "El agua ácida corroe juntas y escaleras e irrita la piel. Subilo gradualmente midiendo cada 4 horas.",
      ),
      WaterDiagnosisSituation(
        id = "cloro_bajo",
        symptomTitle = "Cloro bajo o en cero en el test",
        shortTag = "Sin desinfectante",
        probableCause = "Sol intenso sin estabilizador o exceso de bañistas.",
        recommendedProductId = "cloro_granulado",
        doseMultiplier = 1.0,
        practicalAdvice = "Reponé cloro rápido al atardecer y verificá que el estabilizador esté en rango.",
        forChlorine = true,
        forSalt = false,
      ),
      WaterDiagnosisSituation(
        id = "sal_baja",
        symptomTitle = "Alarma de sal baja en el clorador",
        shortTag = "Sal baja",
        probableCause = "Recambios de agua por retrolavados, lluvias o salpicaduras.",
        recommendedProductId = "sal_piscina",
        doseMultiplier = 1.0,
        practicalAdvice = "Apagá el equipo, agregá sal fina sin yodo distribuida y filtrá 6 horas antes de volver a medir.",
        forChlorine = false,
        forSalt = true,
      ),
      WaterDiagnosisSituation(
        id = "cloro_muy_alto",
        symptomTitle = "Cloro muy alto tras choque o error",
        shortTag = "Exceso",
        probableCause = "Sobredosificación reciente o boya demasiado abierta.",
        recommendedProductId = "baja_ph",
        doseMultiplier = 0.0,
        practicalAdvice = "No agregues más químicos: destapá la piscina al sol, cerrá la boya/clorador y dejá bajar de 3 ppm antes de bañarse.",
      ),
      WaterDiagnosisSituation(
        id = "espuma_superficie",
        symptomTitle = "Espuma blanca en la superficie",
        shortTag = "Restos orgánicos",
        probableCause = "Exceso de cremas solares, alguicidas viejos o baja dureza cálcica.",
        recommendedProductId = "clarificador",
        doseMultiplier = 1.0,
        practicalAdvice = "Retirá hojas con sacahojas, reforzá el filtrado y aplicá clarificador con limpieza de skimmers.",
      ),
      WaterDiagnosisSituation(
        id = "manchas_oxido",
        symptomTitle = "Agua verdosa tras llenar o manchas óxido",
        shortTag = "Metales / Pozo",
        probableCause = "Presencia de hierro o manganeso en agua de perforación que oxida al tocar el cloro.",
        recommendedProductId = "secuestrante_metales",
        doseMultiplier = 1.0,
        practicalAdvice = "Aplicá secuestrante de metales con el filtro en marcha continua durante 12 horas.",
      ),
      WaterDiagnosisSituation(
        id = "paredes_resbaladizas",
        symptomTitle = "Paredes resbaladizas o pegajosas",
        shortTag = "Biofilm",
        probableCause = "Inicio de colonias de algas adheridas antes de cambiar el color del agua.",
        recommendedProductId = "alguicida",
        doseMultiplier = 1.0,
        practicalAdvice = "Cepillá todo el vaso de la piscina antes de aplicar alguicida para desprender la biopelícula.",
      ),
      WaterDiagnosisSituation(
        id = "preventivo_cristalina",
        symptomTitle = "Agua cristalina: mantener así",
        shortTag = "Rutina ideal",
        probableCause = "El agua está equilibrada; conviene sostener la protección UV y prevención.",
        recommendedProductId = "pastillas_cloro",
        doseMultiplier = 1.0,
        practicalAdvice = "Mantené el pH entre 7,2 y 7,6, limpiá los canastos del skimmer y medí dos veces por semana.",
        forChlorine = true,
        forSalt = false,
      ),
      WaterDiagnosisSituation(
        id = "preventivo_cristalina_sal",
        symptomTitle = "Agua cristalina en sistema salino",
        shortTag = "Rutina salina",
        probableCause = "El clorador genera hipoclorito estable pero tiende a subir lentamente el pH.",
        recommendedProductId = "baja_ph",
        doseMultiplier = 1.0,
        practicalAdvice = "Revisá el pH semanalmente y limpiá las placas de la célula si ves incrustaciones calcáreas.",
        forChlorine = false,
        forSalt = true,
      ),
    )

  fun diagnosisFor(system: PoolSystem): List<WaterDiagnosisSituation> =
    diagnosisSituations.filter {
      when (system) {
        PoolSystem.CHLORINE -> it.forChlorine
        PoolSystem.SALT -> it.forSalt
      }
    }

  fun seasonalRoutine(season: SeasonMode, system: PoolSystem): Pair<String, List<RoutineStep>> {
    return when (season) {
      SeasonMode.SUMMER -> {
        val advice =
          if (system == PoolSystem.CHLORINE) {
            "Temporada alta: filtrá 8 a 10 horas al día y aplicá cloro al atardecer para evitar evaporación por UV."
          } else {
            "Temporada alta salina: operá el clorador 6 a 8 horas diarias y vigilá la subida natural del pH."
          }
        val steps =
          listOf(
            RoutineStep(
              id = "sum_filter",
              title = "Filtrado diario",
              cadence = "Todos los días · 8 a 10 hs",
              detail = "Dividí en dos ciclos diurnos y vaciá los canastos de skimmers.",
            ),
            RoutineStep(
              id = "sum_sanitizer",
              title = if (system == PoolSystem.CHLORINE) "Refuerzo de cloro" else "Control de sal y célula",
              cadence = if (system == PoolSystem.CHLORINE) "2 a 3 veces/semana" else "Semanal",
              detail =
                if (system == PoolSystem.CHLORINE) {
                  "Mantené cloro libre entre 1 y 2 ppm."
                } else {
                  "Mantené entre 4 y 5 g/L según tu equipo."
                },
              productId = if (system == PoolSystem.CHLORINE) "cloro_granulado" else "sal_piscina",
            ),
            RoutineStep(
              id = "sum_ph",
              title = "Control de pH",
              cadence = "2 veces/semana",
              detail = "Rango óptimo 7,2 – 7,6 para máximo rendimiento desinfectante.",
              productId = "baja_ph",
            ),
            RoutineStep(
              id = "sum_algae",
              title = "Prevención de algas",
              cadence = "1 vez/semana",
              detail = "Cepillá escalones y esquinas antes de dosificar.",
              productId = "alguicida",
            ),
          )
        advice to steps
      }

      SeasonMode.WINTER -> {
        val advice =
          "Temporada fría: con agua por debajo de 15 °C las algas frenan su crecimiento. Reducí el filtrado y protegé el agua con invernador."
        val steps =
          listOf(
            RoutineStep(
              id = "win_filter",
              title = "Filtrado de mantenimiento",
              cadence = "Todos los días · 2 a 3 hs",
              detail = "Alcanza para mover el agua y evitar estancamiento o heladas en cañerías.",
            ),
            RoutineStep(
              id = "win_winterizer",
              title = "Dosis de invernador",
              cadence = "Cada 30 días",
              detail = "Mantiene el agua limpia sin exigir recambios en primavera.",
              productId = "invernador",
            ),
            RoutineStep(
              id = "win_sanitizer",
              title = if (system == PoolSystem.CHLORINE) "Cloro quincenal" else "Revisión de sal",
              cadence = "Cada 15 días",
              detail =
                if (system == PoolSystem.CHLORINE) {
                  "Dosis reducida al 50 % para conservar desinfección base."
                } else {
                  "Chequeá salinidad y bajá la producción del clorador al 30 %."
                },
              productId = if (system == PoolSystem.CHLORINE) "cloro_granulado" else "sal_piscina",
            ),
            RoutineStep(
              id = "win_cover",
              title = "Cobertor y limpieza de hojas",
              cadence = "Semanal",
              detail = "Retirá hojas con sacahojas para evitar manchas orgánicas en el fondo.",
            ),
          )
        advice to steps
      }
    }
  }
}
