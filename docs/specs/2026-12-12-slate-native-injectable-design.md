# Slate Native — inyectable nativo para OneClient 1.8.9 (Ornithe)

Fecha: 2026-12-12
Estado: propuesta (pendiente de revisión)
Alcance del primer plan: **Fase 0 — spike de viabilidad**

## 1. Contexto

Slate es un cliente ghost para Minecraft 1.8.9 escrito como **mod Fabric/Ornithe**
(`fabric.mod.json` → entrypoint `yt.ren.slate.SlateClient`, `slate.mixins.json`,
`slate.accesswidener`). Hoy se ejecuta en **Polyfrost OneClient**, cluster
`1.8.9 Fabric`, que usa el loader **Ornithe 0.20.1** sobre Minecraft 1.8.9.

El usuario quiere un **inyectable nativo** (estilo OpenSlinky) para poder cargar
Slate en OneClient sin depender del sistema de mods.

## 2. Objetivo

Construir `Slate Native`: un cliente nativo inyectable (`Slate.exe` + `libslate.dll`)
que funcione dentro del JVM de OneClient 1.8.9 (Ornithe), reutilizando como base la
infraestructura nativa ya existente de **OpenSlinky Rework**
(`C:\Users\Jose Daniel\Documents\Slinky Rework\openslinky`).

### No objetivos (de este primer plan)

- No portar los ~70 módulos de Slate a C++.
- No implementar stealth, evasión de anticheat ni persistencia.
- No tocar el mod Fabric de Slate ni sus releases.

## 3. Hechos verificados en esta investigación

1. **OneClient** (`%APPDATA%\Polyfrost\OneClient\clusters\1.8.9 Fabric\.instance.json`):
   `mc_version 1.8.9`, `mc_loader Ornithe`, `mc_loader_version 0.20.1`.
2. Los mods del cluster se registran en `.oneclient-mods.json` con `path` + **SHA-1
   plano** del archivo (verificado contra `pylon-0.3.2.jar`).
3. Slate está **deshabilitado** en OneClient: existen
   `slate-1.0.0+mc1.8.9.jar.disabled` (cluster y mods globales) y nuestro backup
   `.jar.bak-20261116`. Hoy no se carga.
4. **Slate no es inyectable en caliente**: sus mixins y el `accessWidener` se aplican
   antes de que las clases de Minecraft carguen, así que no pueden aplicarse a un JVM
   ya iniciado. "DLL nativo de Slate" implica **reimplementar** su lógica en C++.
5. **Namespace de ejecución de OneClient (a confirmar con experimento):** el log del
   cluster muestra clases objetivo de mixin como
   `net.minecraft.unmapped.C_73166169`; en el jar remapeado de Slate aparecen campos
   `f_<n>` (p. ej. `Minecraft.f_28396371`) mezclados con nombres clásicos
   (`net.minecraft.client.Minecraft`). El namespace exacto (intermediary/Feather) debe
   verificarse en runtime, no asumirse.
6. **OpenSlinky no soporta Ornithe.** `mappings.hpp` define
   `MappingFlavor { kVanilla, kMcp, kForgeSrg }` y el `jvmti_installer` busca métodos
   por nombre (Notch/MCP/SRG: `func_71407_l`, `runTick`, ...). En OneClient los nombres
   no coinciden, por lo que sus hooks no resuelven.
7. **Toolchain disponible:** CMake (`C:\Program Files\CMake`) y MinGW
   (`C:\mingw64\bin\g++.exe`). `libslinky.dll` y `Slinky Rework.exe` ya compilan
   (build del 3/12). Ninja no está en PATH pero el árbol `build.ninja` existe.

## 4. Arquitectura propuesta

- **Base:** fork de `openslinky` → proyecto `slate-native`.
- **Loader:** reutilizar `tools/injector` (`Slate.exe`, GUI, embebe el payload).
- **Payload:** `libslate.dll` con `DllMain` → attach al JVM → JVMTI → hooks.
- **Capa de mappings (nueva, crítica):** un perfil Ornithe además de
  `kVanilla/kMcp/kForgeSrg`. Dos estrategias a evaluar en Fase 0:
  - **(A) Tabla por namespace:** generar `class/member` para el namespace real de
    OneClient desde los mappings de Ornithe (Feather + intermediary) y añadirlo como
    cuarto flavor.
  - **(B) Resolución estructural:** localizar clases/miembros por firma (descriptor,
    jerarquía, conteo de miembros) en vez de por nombre. Más robusto entre variantes,
    más costoso.
  - Recomendación inicial: intentar (A); usar (B) solo para lo que no se pueda mapear.
- **Resto de OpenSlinky sin cambios de diseño:** classfile rewriter por JVMTI, GUI
  NanoVG, event bus, config `.slinky`, comandos de chat.

## 5. Fase 0 — spike de viabilidad (primer entregable)

Objetivo: confirmar con datos que un cliente nativo puede operar dentro de OneClient,
y dejar la capa de mappings encaminada.

Tareas:

- **T0.1 — Namespace real.** Inyectar el `libslinky.dll` actual en OneClient y capturar
  en log: qué clases/miembros resuelve y cuáles fallan (`NoSuchMethod`/`NoClassDefFound`
  por `C_*`/`f_*`). Instrumentar `resolve_class_const` / `resolve_method_const` para
  volcar cada fallo.
- **T0.2 — Fuente de mappings Ornithe.** Obtener Feather + intermediary 1.8.9
  (maven.ornithemc.net y/o el `source_mappings` del cache de Loom de Slate:
  `.gradle/loom-cache/source_mappings/*.tiny`). Generar el mapa
  `named → runtime` para las clases que OpenSlinky usa.
- **T0.3 — Perfil Ornithe en OpenSlinky.** Añadir la variante de mappings y resolver,
  como mínimo, los hooks de ciclo: `runTick`, `updateDisplay`, `getMouseOver`,
  `clickMouse`, `rightClickMouse`, `updateEntities`.
- **T0.4 — GUI mínima.** Verificar que el GUI abre dentro de OneClient con la tecla
  configurada y que un par de módulos no-visuales (p. ej. `sprint`, `no_hurt_cam`)
  funcionan.

Criterio de éxito: el DLL adaptado muestra su GUI dentro de OneClient y ejecuta los
hooks de ciclo + 2 módulos de prueba.

Criterio de aborto/revisión: si ningún mapeo por nombre resuelve y la resolución
estructural resulta inviable en tiempo razonable, se replantea la estrategia (volver al
atajo `javaagent` o al instalador).

## 6. Riesgos

| Riesgo | Impacto | Mitigación |
|---|---|---|
| Namespace de OneClient no documentado / cambia con actualizaciones de Ornithe | Alto | Resolver en runtime; preferir resolución estructural donde se pueda; documentar versión de mappings |
| OpenSlinky es de código reversado; cambios suyos ya sin commitear en su repo | Medio | Trabajar sobre un fork limpio y aislar el perfil Ornithe en archivos nuevos |
| Volumen del port (67 módulos C++ + 70 Java) | Alto | Fase 0 acota; fases siguientes priorizan módulos por valor |
| Antivirus marca el loader/injector | Medio | Notas y exclusiones (ya documentado en OpenSlinky) |

## 7. Roadmap posterior (fuera del primer plan)

- **Fase 1 — Núcleo nativo en OneClient:** mappings completos, hooks, GUI y config.
- **Fase 2 — Identidad Slate:** rebrand del loader (`Slate.exe`), splash/logo/icono,
  tema del GUI, compatibilidad de config con `.slinky/settings`.
- **Fase 3 — Paridad de módulos:** portar lo que difiere de OpenSlinky.
- **Fase 4 — Distribución:** single-file, updater, notas de antivirus.

## 8. Decisiones abiertas (para revisión)

1. **Base del fork:** ¿partimos del OpenSlinky actual (tiene muchos cambios sin
   commitear) o de un clon limpio?
2. **Ubicación/nombre** del proyecto nativo (p. ej. `C:\Users\Jose Daniel\Documents\Slate Native`
   o una carpeta `native/` dentro del repo de Slate).
3. **Config:** ¿debe leer/escribir el `.slinky/settings` que usa Slate y el OpenSlinky
   actual, o un archivo propio?
