---
name: SignalCrow CE
description: Sistema de diseño para la app SignalCrow Community Edition, basado en el de SignalCrow.

# 1 px = 1 dp (Android) = 1 pt (iOS). Los tamaños de letra, en sp en Android.

colors:
  light:                       # Claro, el tema claro por defecto. Los comentarios valen para todos
    page: "#eaeef4"            # fondo de pantalla, detrás de las tarjetas
    surface: "#ffffff"         # tarjetas, filas, diálogos, barra inferior
    header: "#f8fafc"          # cabecera de pantalla
    well: "#f1f5f9"            # hueco gris dentro de una tarjeta
    track: "#e2e8f0"           # carril de barras y de pestañas
    border: "#e2e8f0"          # separadores
    border-input: "#cbd5e1"    # contorno de campos
    text-strong: "#1e293b"     # títulos y cifras
    text: "#334155"            # etiquetas de fila, texto de botones grises
    text-secondary: "#475569"  # descripciones y texto de apoyo
    text-muted: "#64748b"      # subtítulos y valores de fila, solo sobre surface o header
    icon-faint: "#94a3b8"      # flechas e iconos decorativos, nunca texto
    accent: "#3700ff"          # relleno del botón principal
    accent-pressed: "#2600b3"
    accent-text: "#3700ff"     # enlaces, pestaña activa, icono activo
    on-accent: "#ffffff"
    switch-on: "#059669"
    info: "#2600b3"
    success: "#047857"
    warning: "#b45309"
    error: "#b91c1c"           # solo texto e iconos; el botón de borrar usa #dc2626
  amoled:                      # AMOLED: negro puro, el tema oscuro por defecto
    page: "#000000"
    surface: "#141414"
    header: "#141414"
    well: "#000000"
    track: "#2e2e2e"
    border: "#2e2e2e"
    border-input: "#4d4d4d"
    text-strong: "#ffffff"
    text: "#dedede"
    text-secondary: "#c4c4c4"
    text-muted: "#9a9a9a"
    icon-faint: "#6e6e6e"
    accent: "#3700ff"
    accent-pressed: "#2600b3"
    accent-text: "#6086ff"     # el acento puro no se lee sobre negro
    on-accent: "#ffffff"
    switch-on: "#10b981"
    info: "#94b3ff"
    success: "#34d399"
    warning: "#fbbf24"
    error: "#f87171"
  soft:                        # Claro suave: como light, con menos brillo
    page: "#dce1e8"
    surface: "#eceff3"
    header: "#eceff3"
    well: "#e1e5ea"
    track: "#d3d8e0"
    border: "#d3d8e0"
    border-input: "#bcc4cf"
    text-strong: "#1e293b"
    text: "#334155"
    text-secondary: "#475569"
    text-muted: "#566377"
    icon-faint: "#94a3b8"
    accent: "#3700ff"
    accent-pressed: "#2600b3"
    accent-text: "#3700ff"
    on-accent: "#ffffff"
    switch-on: "#059669"
    info: "#2600b3"
    success: "#065f46"
    warning: "#92400e"
    error: "#b91c1c"
  slate:                       # Oscuro: gris azulado
    page: "#0f172a"
    surface: "#1e293b"
    header: "#1e293b"
    well: "#141c2f"
    track: "#334155"
    border: "#334155"
    border-input: "#475569"
    text-strong: "#ffffff"
    text: "#e2e8f0"
    text-secondary: "#cbd5e1"
    text-muted: "#94a3b8"
    icon-faint: "#64748b"
    accent: "#3700ff"
    accent-pressed: "#2600b3"
    accent-text: "#7a9dff"
    on-accent: "#ffffff"
    switch-on: "#10b981"
    info: "#94b3ff"
    success: "#34d399"
    warning: "#fbbf24"
    error: "#f87171"
  signalcrow:                  # SignalCrow: azul marino
    page: "#121f42"
    surface: "#1c2e58"
    header: "#1c2e58"
    well: "#152449"
    track: "#2c4170"
    border: "#2c4170"
    border-input: "#415889"
    text-strong: "#ffffff"
    text: "#d4e0f8"
    text-secondary: "#b0c4ec"
    text-muted: "#8099cf"
    icon-faint: "#5a72a6"
    accent: "#3700ff"
    accent-pressed: "#2600b3"
    accent-text: "#7a9dff"
    on-accent: "#ffffff"
    switch-on: "#10b981"
    info: "#94b3ff"
    success: "#34d399"
    warning: "#fbbf24"
    error: "#f87171"
  forest:                      # Bosque: verde, con acento propio
    page: "#12271f"
    surface: "#1c382c"
    header: "#1c382c"
    well: "#152c23"
    track: "#2a4d3c"
    border: "#2a4d3c"
    border-input: "#3b6650"
    text-strong: "#ffffff"
    text: "#c9e6d6"
    text-secondary: "#9fceb5"
    text-muted: "#6fa88a"
    icon-faint: "#4f8268"
    accent: "#0a7341"
    accent-pressed: "#085e35"
    accent-text: "#34cf7e"
    on-accent: "#ffffff"
    switch-on: "#10b981"
    info: "#6ee3a3"
    success: "#34d399"
    warning: "#fbbf24"
    error: "#f87171"
  violet:                      # Violeta, con acento propio
    page: "#20183e"
    surface: "#2f2456"
    header: "#2f2456"
    well: "#251c45"
    track: "#433470"
    border: "#433470"
    border-input: "#5a488c"
    text-strong: "#ffffff"
    text: "#ddd5f8"
    text-secondary: "#c0b1ee"
    text-muted: "#9f8bd8"
    icon-faint: "#7561ad"
    accent: "#7432e8"
    accent-pressed: "#5f22c4"
    accent-text: "#a17eff"
    on-accent: "#ffffff"
    switch-on: "#10b981"
    info: "#c1adff"
    success: "#34d399"
    warning: "#fbbf24"
    error: "#f87171"

typography:
  family-text: "Figtree"           # variable, licencia OFL
  family-mono: "JetBrains Mono"    # variable, licencia OFL
  family-map: "Noto Sans"          # solo etiquetas sobre el mapa, licencia OFL
  pill:         { size: 12, weight: 600 }
  label-small:  { size: 12, weight: 600 }
  chart-tick:   { size: 12, weight: 400 }
  body-small:   { size: 14, weight: 400 }
  control:      { size: 14, weight: 600 }
  group-title:  { size: 15, weight: 600 }
  body:         { size: 16, weight: 400 }
  row-label:    { size: 16, weight: 600 }
  screen-title: { size: 18, weight: 700 }
  figure:       { size: "18–36", weight: 700, numerals: tabular }

rounded: { chip: 6, small: 8, card: 12, dialog: 16, full: 9999 }
spacing: { 1: 4, 2: 8, 3: 12, 4: 16, 5: 20, 6: 24 }

layout:
  touch-target: 44
  content-max-width: 672
  bottom-bar-height: 68
  side-rail-width: 72      # desde 640 px de ancho sustituye a la barra inferior
  side-panel-width: 384
  header-min-height: 48    # sin contar el relleno

signal-map:                # mediciones en el mapa, por RSRP
  excellent: "#00e676"
  good: "#16a34a"
  fair: "#facc15"
  poor: "#ef4444"
  no-service: "#6b7280"
  unknown: "#94a3b8"

signal-live:               # conexión en vivo, texto #020617 encima
  excellent: "#34d399"
  good: "#4ade80"
  fair: "#a3e635"
  weak: "#fbbf24"
  poor: "#fb923c"
  broken: "#f87171"

generation:
  light: { 2G: "#64748b", 3G: "#10b981", 4G: "#0ea5e9", 5G: "#8b5cf6", text: "#ffffff" }
  # En los temas oscuros, 2G usa text-muted y el texto usa page, los dos del tema activo.
  dark:  { 3G: "#34d399", 4G: "#38bdf8", 5G: "#a78bfa" }

bands:
  B28: "#7c3aed"
  n28: "#7c3aed"
  B20: "#2563eb"
  B8: "#3b82f6"
  B3: "#16a34a"
  B1: "#0891b2"
  n1: "#0891b2"
  B7: "#d97706"
  n78: "#dc2626"
  n258: "#e11d48"
  3G-2100: "#059669"
  3G-900: "#10b981"
  2G-900: "#78716c"
  2G-1800: "#a8a29e"
  unknown: "#64748b"

operators:
  Movistar: "#019df4"
  Vodafone: "#ee3023"
  Orange: "#ff6600"
  MásMóvil: "#ffcc00"
  Digi: "#0030ff"
  Otros: "#161616"
  Comunidad: "#9333ea"     # torres añadidas por usuarios
---

# SignalCrow CE: guía de diseño

Esta guía define el aspecto y el comportamiento visual de la app: colores, letra, componentes y forma de escribir. No define qué pantallas tiene ni con qué tecnología se hace. Los valores exactos están en la cabecera de este archivo y el texto los cita por su nombre, por ejemplo `surface` o `text-muted`.

Las secciones de datos de radio y de mapa solo hacen falta si la app muestra esos datos.

## 1. Principios

1. **El dato es lo primero.** La cifra o el estado que la persona busca se ve antes que nada. El resto es más pequeño y gris.
2. **La interfaz es neutra y el color significa algo.** Las superficies son neutras, con el tono del tema elegido. El color se reserva para la acción principal, la selección, los avisos y los datos de radio.
3. **Una sola forma de hacer cada cosa.** Hay un tipo de botón, una fila de menú y un aviso. Si falta algo, se amplía el componente; no se crea otro parecido.
4. **Responde al instante.** Al tocar una pestaña, su cabecera y su fondo aparecen enseguida, aunque el contenido tarde.
5. **Se usa en la calle.** Con sol, con una mano y en movimiento: buen contraste, zonas de toque grandes y nada de letra diminuta.

## 2. Color

### Superficies

La pantalla se construye con tres capas: `page` al fondo, tarjetas `surface` encima y, dentro de una tarjeta, huecos `well` para agrupar datos. No hace falta una cuarta.

En los temas oscuros, las tarjetas se distinguen del fondo por el salto de tono, porque ahí las sombras apenas se ven.

### Temas

Hay dos temas claros y cinco oscuros. Todos tienen los mismos nombres de color, así que un componente se escribe una vez y vale para los siete.

| Tema | Nombre en la app | Base | Carácter |
|---|---|---|---|
| `light` | Claro | clara | Tarjetas blancas sobre gris. Tema claro por defecto |
| `soft` | Claro suave | clara | Grises en lugar de blanco, para que deslumbre menos |
| `amoled` | AMOLED | oscura | Fondo negro puro. Tema oscuro por defecto |
| `slate` | Oscuro | oscura | Gris azulado |
| `signalcrow` | SignalCrow | oscura | Azul marino |
| `forest` | Bosque | oscura | Verde profundo, con acento verde |
| `violet` | Violeta | oscura | Violeta, con acento violeta |

- **Elección:** cada persona elige un tema claro y uno oscuro. Aparte, decide cuándo se ve cada uno: como el sistema, siempre claro, siempre oscuro o por horario.
- **Cambio:** todos los colores cambian a la vez, sin fundidos, y la elección se aplica antes de pintar la primera pantalla para que no haya un destello blanco.
- **Código:** ningún componente lleva un color escrito a mano ni pregunta qué tema hay. Solo usa los nombres. Si hace falta distinguir, se pregunta por la base, clara u oscura.
- **Sistema:** la barra de estado usa `surface`. Los controles nativos, como calendarios y barras de desplazamiento, siguen la base del tema.
- **Lo que no cambia:** los colores de señal, bandas y operadores son iguales en todos los temas. El mapa base solo tiene dos versiones, clara y oscura.

Para añadir un tema, rellena todos los nombres y comprueba los contrastes de más abajo.

### Acento

El acento es el índigo `#3700ff`, salvo en Bosque, que es verde, y en Violeta. Se usa en:

- el relleno del botón principal, con texto blanco
- la pestaña, la fila o el icono activos
- los enlaces
- casillas y opciones marcadas
- las agrupaciones de torres en el mapa

Para textos e iconos usa siempre `accent-text`, no `accent`. En los temas oscuros es un tono más claro, porque el índigo puro sobre negro se queda en 2,6:1 de contraste. El relleno del botón sí usa `accent`.

### Estados

`success`, `warning`, `error` e `info` colorean el icono y el texto, nunca el fondo. El color no va solo: siempre lo acompaña un icono o una palabra.

### Contraste

- El texto necesita al menos 4,5:1 sobre su fondo.
- En `light`, `text-muted` solo llega a esa cifra sobre `surface` y `header`. Sobre `page` o `well`, usa `text-secondary`.
- `icon-faint` no llega a 4,5:1, así que no sirve para texto.

## 3. Letra

Figtree para todo el texto. JetBrains Mono solo para identificadores: CI, PCI, eNB, EARFCN.

| Uso | Estilo |
|---|---|
| Pastillas, recuentos, etiqueta dentro de una tarjeta | `pill`, `label-small` (12) |
| Marcas de un gráfico | `chart-tick` (12) |
| Descripciones, unidades, texto de apoyo | `body-small` (14) |
| Botones, pestañas, filtros | `control` (14) |
| Título encima de una tarjeta o un grupo | `group-title` (15) |
| Instrucciones, permisos, confirmaciones, campos de formulario | `body` (16) |
| Nombre de una fila de menú, botón grande | `row-label` (16) |
| Título de pantalla o de diálogo | `screen-title` (18) |
| Cifra principal | `figure` (18–36) |

- **12 es el mínimo.** Si algo no cabe, cambia la distribución: otra línea, un detalle desplegable o menos datos. La única excepción son las etiquetas sobre el mapa, de 10.
- No uses tamaños intermedios como 11 o 13.
- Las cifras que cambian o se comparan en columna llevan números tabulares, para que no bailen.
- La unidad va junto a su valor, más pequeña y gris: **87,4** Mbps.
- Títulos y etiquetas en minúscula normal, con mayúscula inicial. Nada de texto todo en mayúsculas.

## 4. Espacio y distribución

- Todo se mide en múltiplos de 4.
- Margen lateral de pantalla: 16. Relleno de tarjeta: 16. Entre tarjetas: 12. Entre grupos con título: 24.
- En pantallas anchas, el contenido se centra con un máximo de 672.
- Cada zona de toque mide al menos 44 × 44, aunque el dibujo sea menor.
- La navegación principal va abajo en el móvil. Desde 640 de ancho pasa a una columna lateral de 72.
- Los paneles junto al mapa miden 384 de ancho. En el móvil ocupan la pantalla.
- Comprueba cada pantalla a 320 de ancho y con la letra del sistema ampliada.

## 5. Forma y profundidad

- Radios: 6 en chips, 8 en controles pequeños, 12 en tarjetas y botones, 16 en diálogos y completo en pastillas.
- Sombra de tarjeta: `0 1px 2px` negro al 5 %. Solo los diálogos y lo que flota sobre el mapa llevan una sombra mayor.
- Las tarjetas no llevan borde. Los campos de formulario, sí.
- Sin degradados decorativos, sombras de color ni brillos.

## 6. Iconos

[Lucide](https://lucide.dev) (licencia ISC), de línea y con trazo de 2. Tamaños: 18 en botones y filas, 20 en cabeceras, 22 en la barra inferior y 12 en pastillas.

Los iconos son grises. Solo toman color cuando algo está activo o en un aviso. Un botón que solo tiene icono necesita un nombre para el lector de pantalla.

## 7. Componentes

### Botón

| Variante | Aspecto | Uso |
|---|---|---|
| Principal | Relleno `accent`, texto blanco | La acción de la pantalla. Una por vista |
| Secundario | Relleno `surface`, texto `text`, sombra suave | Acciones alternativas |
| Gris | Gris translúcido: `#64748b` al 15 % en claro, blanco al 10 % en oscuro | Cancelar, Volver, Ahora no |
| Destructivo | Relleno `#dc2626`, texto blanco | Borrar |
| Solo icono | Sin relleno, o como el secundario en cabeceras | Barras de herramientas |

- Alturas: 48 para la acción de ancho completo, 40 normal y 32 dentro de tarjetas, con la zona de toque ampliada a 44.
- Al pulsar, se reduce al 98 % y el relleno se oscurece un poco.
- Deshabilitado: relleno gris y texto gris. No es el mismo color más pálido.
- Cancelar siempre parece un botón, no un texto suelto.

### Tarjeta

Fondo `surface`, radio 12 y sombra suave. Si toda la tarjeta se puede tocar, es un único botón y no lleva otros dentro.

### Cabecera de pantalla

Fondo `header`. De izquierda a derecha: botón atrás si hace falta, icono de 20 en un círculo gris de 40, título y subtítulo opcional, y acciones. La altura se reserva desde el principio para que no salte al llegar el subtítulo. Es igual en todas las secciones, sin un color por sección.

### Fila de menú

Icono de 18 en un cuadro `well` de 36 con radio 8, nombre y flecha. Relleno de 20 a los lados y 16 arriba y abajo. Las filas se agrupan en una tarjeta con un título corto encima.

- Empieza solo con icono y nombre. Añade una descripción únicamente si el nombre no se entiende solo.
- El valor actual puede ir a la derecha, en `text-muted`. Si no cabe, baja a otra línea; no se corta.
- Si la fila solo informa, no lleva flecha.

### Pestañas

De 2 a 4 opciones en un carril `track` con radio 12. La activa va sobre `surface`, con texto `accent-text`; las demás, en `text-secondary`. En los temas oscuros, el carril usa `page`. Con más de 4 opciones, usa un menú desplegable.

### Interruptor y casillas

- Interruptor de 36 × 20, con `switch-on` cuando está activo. Cambia un ajuste al momento, sin botón Guardar.
- Círculo para elegir una opción y cuadrado redondeado para elegir varias. Al marcarlos se rellenan con el acento.

### Campo de texto

Radio 8 y borde `border-input`. Fondo `surface` en los temas claros y `well` en los oscuros. Con el foco, borde y anillo de acento. El texto es de 16 en el móvil, porque con menos iOS amplía la página. La etiqueta va siempre visible encima, no solo como texto de ejemplo.

### Pastilla

12 semibold, radio completo, fondo `well` y texto `text`. Para un recuento o un estado breve: «89 / 2247», «Pendiente».

### Aviso

Icono de 18 y mensaje de 14 sobre `surface`, o sobre `well` si está dentro de una tarjeta. Sin título, el mensaje va en el color del estado. Con título, solo el título lleva color. Si se puede reintentar, el botón va en el propio aviso.

### Estado vacío

Centrado: icono gris de 40 sin recuadro, título de 16 semibold, una o dos líneas de explicación y un botón si hay algo que hacer. El mismo bloque sirve para «inicia sesión» y «sin conexión».

### Carga

- La pantalla se pinta enseguida, con su título, sus textos y sus botones reales.
- El indicador giratorio va solo en el bloque que espera datos.
- Los botones que dependen de esos datos aparecen deshabilitados, no ocultos.
- Si falla, ese bloque muestra el error y Reintentar. Lo demás sigue igual.

### Diálogo

Radio 16, relleno 24 y fondo oscurecido al 50 %. El título dice qué va a pasar y los botones nombran la acción: «Borrar lecturas», no «Aceptar».

### Barra inferior

Icono de 22 y etiqueta de 12. La pestaña activa va en `accent-text`, con trazo de 2,5 y un punto pequeño debajo. Un punto rojo indica que hay algo sin leer.

## 8. Datos de radio

### Dos escalas de señal

Son distintas a propósito. La del mapa resume muchas mediciones; la de la conexión en vivo necesita más detalle. No las mezcles en un mismo elemento.

**Mapa**, por RSRP:

| Nivel | RSRP | Color |
|---|---|---|
| Excelente | −85 dBm o más | `excellent` |
| Buena | de −105 a −85 | `good` |
| Regular | de −115 a −105 | `fair` |
| Pobre | menos de −115 | `poor` |
| Sin servicio | zona sin cobertura registrada | `no-service` |
| Desconocida | sin dato de RSRP | `unknown` |

**Conexión en vivo.** Cada columna da el valor mínimo de ese nivel:

| Nivel | RSRP (dBm) | RSRQ (dB) | SNR (dB) |
|---|---|---|---|
| `excellent` | −80 | −10 | 20 |
| `good` | −90 | −13 | 10 |
| `fair` | −100 | −15 | 3 |
| `weak` | −110 | −20 | 0 |
| `poor` | −125 | −25 | −5 |
| `broken` | por debajo | por debajo | por debajo |

Se dibuja como una barra de 20 de alto sobre `track`, con la cifra escrita dentro. La barra va de −130 a −70 en RSRP, de −20 a −3 en RSRQ y de −10 a 30 en SNR. Si el teléfono no da el dato, barra vacía y un guion, nunca un cero.

### Generación y banda

- 2G, 3G, 4G y 5G tienen siempre el mismo color, en una versión para los temas claros y otra para los oscuros.
- En los temas claros, el texto blanco sobre 3G y 4G no llega a 4,5:1 (2,5 y 2,8). Si la app debe cumplir WCAG AA, usa ahí texto `#0f172a`.
- Cada banda tiene un color fijo en toda la app. Las que comparten frecuencia comparten color: B28 y n28, B1 y n1.
- Se escribe B20 en 4G y n78 en 5G.
- Una celda se muestra en un solo chip con dos mitades: «4G» con su color y «B20 800» sobre gris.

### Operadores

El color del operador va en un punto junto a su nombre, no en el texto: el amarillo de MásMóvil no se lee en los temas claros ni el azul de Digi en los oscuros.

### Gráficos

- Líneas solo para datos en el tiempo. Para comparar categorías, columnas finas o barras.
- Pocos colores. El gris es la base y el color destaca lo que importa.
- Rejilla muy suave o ninguna, marcas de 12 y la cifra encima de cada columna.
- Sin datos no es cero: deja el hueco y dilo.

## 9. Mapa

- El mapa base es discreto, claro u oscuro según la base del tema. Los datos van encima.
- Cada torre es un pin con el color de su operador. Si hay varios, el pin se reparte en sectores iguales. El borde es blanco en los temas claros y oscuro en los demás.
- De lejos (zoom 8–10) se ve un punto, en 11–12 un círculo que crece y desde 13 el pin entero.
- Las agrupaciones son un círculo de acento de 28 con un halo de 44 al 18 % y el número en blanco.
- Las bandas van encima del pin en chips de 14 de alto, con texto blanco de 10 en Noto Sans Bold. Cuatro por fila como máximo.
- Los controles flotan en pastillas `surface` y no tapan el centro del mapa.
- El crédito del proveedor del mapa queda siempre visible.

## 10. Movimiento

- Transiciones de 150 a 300 ms, para explicar de dónde sale algo. No decoran.
- Las filas y los botones no cambian de fondo al pasar el ratón. Al pulsar sí hay respuesta.
- Las pestañas visitadas conservan su posición al volver.
- Con «reducir movimiento» activado en el sistema, sin animaciones.

## 11. Textos

- Trata de tú, con frases cortas y palabras corrientes. El término técnico se queda si es el correcto, como RSRP o PCI.
- Los botones dicen lo que hacen: «Iniciar sesión», «Exportar», «Reintentar».
- Un error dice qué ha pasado y qué hacer: «No se pudieron cargar las lecturas. Comprueba la conexión y vuelve a intentarlo.»
- Antes de borrar, di qué se pierde y qué no: «Se borrarán 12.400 lecturas de este dispositivo. Las que ya subiste siguen en tu cuenta.»
- Cuenta lo que se ha medido, con su límite. «Sin lecturas en esta zona» no es lo mismo que «sin cobertura». No digas que una red es «la mejor».
- Coma decimal y punto de millares en español: 87,4 Mbps, 12.400 lecturas.

## 12. Accesibilidad

- Todo se puede usar con lector de pantalla y, en escritorio, con teclado y foco visible.
- Cada medidor tiene un nombre y un valor legibles: «RSRP, −95 dBm».
- Los errores se anuncian al aparecer.
- El color nunca es la única pista: los niveles de señal también llevan su nombre o su cifra.
- Se puede ampliar la letra hasta el 200 % sin que se corte el contenido.

## 13. Logos

Están en la carpeta `logos`, junto a este archivo. El nombre se escribe **SignalCrow** en los textos, aunque en el logo vaya en minúsculas.

| Archivo | Qué es | Dónde |
|---|---|---|
| `signalcrow-completo.svg` | Cuervo y nombre | Bienvenida y «Acerca de», sobre fondo claro |
| `signalcrow-nombre.svg` | Solo el nombre | Cabeceras, sobre fondo claro |
| `signalcrow-nombre-oscuro.svg` | El nombre, con «signal» en blanco | Cabeceras, sobre fondo oscuro |
| `signalcrow-cuervo.svg` | Silueta del cuervo en negro | Espacios pequeños. Se puede teñir de un solo color |
| `signalcrow-ce-icono.svg` | Icono de la CE: cuervo blanco y marca «CE» en un círculo índigo | Avatar, web y tiendas |
| `signalcrow-ce-icono-ios.png` | El mismo icono en un cuadrado azul noche, 1024 × 1024 y sin transparencia | Icono de la app en iOS |
| `android/` | Icono adaptable con la marca «CE» y logo de arranque para fondo oscuro, en formato vectorial de Android | Proyecto Android: `ic_launcher.xml` va en `mipmap-anydpi-v26` y el resto en `drawable` |

- El icono de la app lleva siempre la marca «CE», para que no se confunda con la app oficial. Las letras son del color del fondo del icono: si cambias uno, cambia el otro.
- Por debajo de 24 px las letras no se leen. Ahí usa la silueta del cuervo.
- Dentro de la app, el cuervo se tiñe con `accent-text` y así sigue al tema. El nombre no se tiñe: se elige la versión clara u oscura.
- El azul del nombre en fondo oscuro (`#2563eb`) es propio del logo. No lo uses como acento.
- No deformes, gires ni recortes el logo, ni le pongas sombras o degradados.
- Deja aire alrededor y no lo pongas sobre una foto o sobre el mapa sin un fondo liso debajo.

## 14. Repaso antes de dar por buena una pantalla

- [ ] Se ve bien en los siete temas, o al menos en `light`, `soft`, `amoled` y `forest`
- [ ] Cabe a 320 de ancho y con la letra ampliada
- [ ] Tiene como mucho un botón principal
- [ ] Ningún texto baja de 12, salvo las etiquetas del mapa
- [ ] No hay avisos con fondo de color, degradados ni texto todo en mayúsculas
- [ ] Están resueltos los casos de carga, vacío, error y sin conexión
- [ ] Un dato que falta se ve como que falta, no como cero
- [ ] Reutiliza los componentes de esta guía
