# Countdown

Plugin para Minecraft de cuenta atrás para Paper 26.2 utilizando BossBars y ActionBars.


## Comandos

- `/countdown <bossbar|actionbar|both> <tiempo> [alias]` — inicia la cuenta atrás.
  - `tiempo`: formato `1h5m10s` (podés combinar h/m/s o usar solo uno, ej `30s`, `10m`, `1h`). Máximo 24h.
  - `alias`: opcional, podés usar espacios y colores.
- `/countdown stop` — detiene la cuenta atrás activa.

Solo puede haber **una** cuenta atrás activa a la vez.

## Permisos

- `countdown.use` (default: op) — crear cuenta atrás.
- `countdown.stop` (default: op) — detenerla.

## Configuración

- `config.yml`: color/estilo de la bossbar, si la barra baja de progreso, y formato de hora (h:m:s vs m:s).
- `lang.yml`: todos los mensajes, incluyendo el formato del texto mostrado (`{alias}` y `{time}`).
  Soporta `&e`, `&#RRGGBB`, `#RRGGBB` y `<#RRGGBB>`.
