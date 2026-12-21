# Dragon Prime Battle (DPB): pelea del Ender Dragon, mod NeoForge 1.21.1

Proyecto compartido: el usuario es Alined-henaid; el otro colaborador es Ender (kemonogoat). Contexto al día el 20-12-2026.

## Reglas del usuario (siempre)
- **Respuestas cortas.** Al terminar, contar solo lo que se hizo.
- **Antes de escribir código de más de 2 puntos:** decir qué se entendió y esperar confirmación.
- **Log:** después de cada cambio, `CAMBIOS.txt` (raíz del repo) con solo los **últimos 5 cambios**, y subir la versión: `mod_version` en `mod/gradle.properties` y en ese archivo.
- **Comentarios:** cada función nueva o cambiada lleva `# DPB mod X.Y.Z: qué hace / ejecutor / cómo forzarla`.
- **Ataques nuevos:** sin avisos en la barra de acción salvo que se pida.
- **QTE:** no añadir tiempo de mash salvo que se pida (si se añaden partes, se reparte).
- **Chimera Blaze** (`cb/*`, `cbf/*`) está sin terminar: no tocarlo salvo que lo pidan.
- **GitHub** (`kemonogoat/DPB-datapack`): `git fetch` al empezar y antes de cada push, y mirar si `origin/dpb-mod` tiene commits de Ender. Rama propia sacada de `dpb-mod` + PR contra `dpb-mod`; sin merge ni push directo a `dpb-mod`. Commits como Alined-henaid (ya configurado en el clon). `gh` está en `~/.local/bin/gh`; nunca pedir el token por chat.
- **Optimizar siempre recursos y tokens:** leer solo lo necesario (`grep`, `sed -n`, `head`, `cut -c`), no repetir lecturas, salidas cortas (filtrar con `grep`/`tail`), sin resúmenes largos. Los `.md` de contexto, compactos: el historial va a `HISTORIAL.md`, aquí solo lo vigente.
- **PC del usuario:** usarlo para compilar, probar (servidor dedicado, scripts) y lo que haga falta sin preguntar. **Instalar algo (paquetes, programas, mods, dependencias): preguntar siempre antes.**
- **Ahorro de tokens:** avisar de empezar una conversación nueva (en una línea al final) solo si el contexto ya gasta tokens en exceso (muchos archivos o salidas grandes leídos). Momentos de avisar, siempre con esa condición: al terminar una tarea, al subir una versión, o en cualquier momento si el gasto ya es muy alto. Nunca a mitad de una tarea. Antes de avisar, dejar `CLAUDE.md` al día para que baste con `/retomar`.
- **Antes de terminar una conversación:** subir siempre la versión actual (`/subir`), copiando este archivo a la raíz del repo.
- **Releases:** con cada versión, `dpb-mod-X.Y.Z` solo con el jar (lleva todo dentro; `--target` la rama propia). Descripción: autor de cada versión y sus cambios desde la release anterior. Luego borrar la anterior (`gh release delete <tag> --yes --cleanup-tag`), diciendo antes cuál es: solo queda la última.

## Herramientas (solo las que aportan al proyecto)
- **Usar:** Bash (`git`, `gh`, `grep`, `build.sh`, `val.py`, `gen_*.py`), Read/Edit/Write, y las skills `/retomar` y `/subir`. Preguntas al usuario solo si bloquean.
- **Solo si hace falta:** WebSearch o `web-fetch` (dudas de la API de NeoForge/Minecraft 1.21.1 que no resuelva el código); `/code-review` (antes de un PR grande de Java); subagentes, solo si el usuario los pide.
- **No usar, salvo que el usuario lo pida:** artifacts, Claude Docs, gráficas (easel, `dataviz`), navegador y control del escritorio, skills de oficina (docx, pdf, pptx, xlsx, Google), `claude-api`, `deep-research`, tareas programadas y `/loop`, DesignSync. Los resultados van en el chat, cortos.
- No añadir dependencias al mod (KubeJS, EntityJS...): lo nuevo va en Java o en las funciones del jar.

## Al empezar una conversación
1. `git -C repo fetch` y `git -C repo log 126e13d..origin/dpb-mod --oneline` (`126e13d` = commit analizado).
2. Sin commits nuevos: este archivo vale, **no volver a analizar el proyecto**. Con commits: leer solo esos y actualizar aquí lo que cambie y el commit.
3. Detalle de cosas viejas: `grep` en `HISTORIAL.md` (no leerlo entero; puede estar obsoleto). Si difiere de `repo/CLAUDE.md`, manda este archivo.

## Rutas
- **Clon de trabajo:** `repo/` (aquí se edita todo). Instancia: `/home/alined/.local/share/PrismLauncher/instances/ender prime/minecraft` (`mods/`; versiones viejas en `_old/`; desde 1.0.27 sin `resourcepacks/DPB Resources`).
- **Mundo de prueba:** `saves/test 1` (sin datapacks: usa el mod).
- `kit/tools/` (generadores `gen_*.py` y validador `val.py`), `kit/texturas/`. Lo antiguo de `kit/` (mods `dpb_ai` y BEI, paquetes v88/v359) se quitó el 11-12-2026.
- `~/Desktop/capturas` (referencias del usuario), `~/Desktop/efectos de sonido`.
- `SPEC_Prime_ataques_y_QTE.md`: ataques de Prime por hacer y QTE propio (`/dpbqte`, sección 8; ya no `qte_engine`); leerlo solo al trabajar en eso.

## Compilar, validar e instalar
- `cd repo && JAVA_HOME=/usr/lib/jvm/java-21-openjdk INSTALL=0 bash build.sh` -> `dist/DragonPrimeBattle-1.21.1-X.Y.Z.jar` (un solo archivo: funciones, sonidos, música, modelos y texturas). Siempre `INSTALL=0` (su ruta de instalación es la del PC de Ender).
- Instalar a mano: jar a `mods/`; lo anterior a `_old/`.
- Las funciones van dentro del jar: cambiar un `.mcfunction` exige recompilar y reiniciar Minecraft (no basta `/reload`).
- `python3 -I kit/tools/val.py repo/mod/src/main/resources`: base = 40 FALTA, todos prefijos de macro (falsos positivos). Solo importa lo nuevo.
- Función que no carga: `logs/latest.log`, "Failed to load function".

## Estructura
- Desde 1.0.27 ya no hay datapack ni resourcepack aparte (no llamarlo "datapack"): funciones en `repo/mod/src/main/resources/data/` (`dke` principal, `true_ending` TRU.E, `tornado`, `minecraft` tags); sonidos, modelos y texturas en `repo/mod/src/main/resources/assets/` (`dke`, `minecraft`, `explosiveenhancement`, `dpb_ai`). `repo/mod/src/main/java/dpb/`: Java. Rutas de función de abajo: relativas a `dke:`.
- **Mods necesarios:** Illager Invasion, Mutant Monsters. Opcionales: BetterEnd (jardín), End Remastered, Explosive Enhancement, Iris. Incompatibles: YUNG's Better End Island y `dpb_ai`.
- **Java (`dpb.*`):**
  - `qte`: `Qte` (QTE propio: sesión por jugador en el servidor, tipos press/mash/hold/sequence/choice, opciones freeze/protect/hard/strict, marcadores `dke.qte` progreso y `dke.qtr` resultado), `QteSpec` (1.0.70: receta para Java: `QteSpec.mash(12,60,"w").freeze().title(..).hint(..).color(..).ok(p->..).fail(p->..).onTick(..).cancelIf(..).then(otro).play(p)`; `fn(ok,fail)` = funciones del jar), `EnderBladeQte` (1.0.70: toda la lógica del QTE de ENDER BLADE; recetas en `mashSpec`/`slashSpec`/`throwSpec`), `QteCommand` (`/dpbqte play|stop|demo`, sintaxis en su cabecera), `QtePayload` (S2C cada tick) y `QteKeyPayload` (C2S); lo dibuja `vfx.client.QteHud` (lee los controles del jugador y consume los clics que pide el QTE).
  - `DragonPrimeBattle` (eventos y ticks), `core.Scores` (puente con el scoreboard), `command.DpbCommand` (`/dpb`, `/dpbhook`).
  - `ai.dragon`: `DragonBrain` (vuelo), `EnderBite`, `FinalRoar` + `RoarSpiral`, `ChaosRays`, `DiveWave` (onda; se salta), `BlackHole`, `UglyBlades`, `Bouncing` (BILINEAR/TRILINEAR; lo dibuja `vfx.client.BouncingFx`). `DragonTick` (inicio y tick del dragón), `PrisonAttacks` (ataques 26-39 de la Chaos Prison). `ai.blaze.BlazeFlight` (`/dpbai`, Chimera).
  - `island`: `IslandService` (reset, invocar), `Garden*`/`Palette`/`Terrain` (jardín), `Pillars`, `CenterSpike`, `ArrivalPlatform`, `ArenaGuard` (nadie rompe bloques; lo puesto dura 30 s), `TempBlocks`, `TowerBloom`, `FireTrail`, `ProjectileSweep`, `EndCrystals` (cristales y regeneración), `RaidChest` (cofre de ender de la raid: item_display vacío `dke.rchest` que vuela; lee `$rd`, `$rt` y `$rq` de `dke.raid`: se abre con mobs en cola y muere con `$rd` 2; lo dibuja `vfx.client.ChestFairy`).
  - `vfx`: `VfxCommand` (`/dpbvfx`: sintaxis en su comentario de cabecera), `DragonAura`. `vfx.client`: `ClientVfx` (casi todos los efectos), `Intro`, `IntroFx` (invocación: dragones de luz, luz de la punta de bedrock, esferas, rayos del suelo, alas; texturas `intro_*.png` hechas con `kit/tools/gen_intro.py`: dragones desde `capturas/`, alas dibujadas pluma a pluma), `IntroRelics` (huevo, 2 llaves y cofre de ender que suben con las alas; efecto de cine 3D rojo/celeste), `GlassCeiling` (techo de cristal que rompe el huevo), `ShockFall` (impacto hacia abajo de la onda expansiva), `RaidFx` (aparición de los mobs de la raid: `/dpbvfx raid shot|fall|hit`), `Cinema`, `DeathCine` (muerte), `DeathVfx` (DEATHSTRIKE), `DragonSkins`, `MusicLoops`, `PixelShots` (blazes), `BlackHoles`, `VfxBuffers` (Iris).
  - Texturas de VFX: `mod/src/main/resources/assets/dpb_ai/textures/vfx/`.
- **`/dpbhook` (funciones -> Java):** `island green|green_fast|wreck|greatcrack|edgefall|barren|sof|heal|bloom|damage <1-7>|reset`, `summon`, `nofight`, `endeyes <ent>`, `blackhole`, `tempblock <pos> <bloque> <ticks>|clear`, `pillarhit <radio> <daño>`, `enderbite`, `roar`, `fire <pos> <ticks>`, `uiblades`, `bouncing bi|tri|stop`, `ignite <ticks>`, `dragonstart`, `cpx <ataque>|stop`, `dget <health|phase|y|silent> [escala]` y `dset <invul|silent|phase|noai|nogravity> <n>` (1.0.69: leer/escribir el ejecutor sin NBT; usar siempre en vez de `data get/modify entity` sobre el dragón; `compat/is_silent`, `compat/is_phase9` para `if function`).

## Flujo de la pelea (`dke.phase`)
- **Inicio:** primera entrada al End: crea la isla (`isl/init`) y 4 perlas (`si/pl_*`). Al cogerlas, invocación `si/run` (`$t` de -28 a 549; t-28 `si/dragons` (dragones y rayos del suelo), t0 música, t42 `si/eye_on`, t230 `si/wings`, t276 clímax `si/wing_fx`, t327 subida `si/p2`, t341 `si/boom` con el techo de cristal (desde t327 el huevo del servidor es aire y lo dibuja el mod); sonidos en `si/snd`) -> `si/finish` -> `p1s/begin` -> `si/sof` -> raid. Muerto el dragón, se revive con 4 cristales del End (`si/cr_chk`).
- **0 Set of Fools** (`$p1s dke.compat` ≥ 1): dragón oculto, 4 cristales enjaulados con ataques de torre, raid de 7 oleadas (`raid/*`; las chispas de invocación salen del cofre volador, `raid/so_go`; mobs a 12-15 bloques del centro, `raid/put_m`; descansos de 15 s tras la 3 y la 5), el jardín se destroza. Cristales rotos -> `p1s/to_s2` (golpear el ojo) -> `p1s/s3` (intro) -> `p1s/chaos_begin`.
- **1 Chaos Prison** (1024 HP): dragón fijo a 12 bloques del suelo, en la jaula, invulnerable mientras queden cristales. A 512 HP se libera (`compat/phase_free`, tag `dke.freed`). A 60 HP, huevo y monólogo (`compat/seq_run`).
- **3 Prime** (1024 HP): planificador `p2/sched` + `p2/sq_pick`. FURIOUS al romper un cristal; DEATHSTRIKE al 66 % y 33 %.
- **4 The Final Roar:** `compat/final_roar_start` -> Java `FinalRoar`; suspendido en un pilar de luz, solo muere con un golpe cuerpo a cuerpo. Luego `ender_dragon_death` + `DeathCine` y vuelve el jardín.

## Sistemas
- **Tick:** el único es `gate/tick` (apagado hasta que alguien entra al End; en reposo tras 1200 ticks sin pelea, 1 tick/s). `pz/g_*` filtra por la pausa global (`$pz dke.compat` ≥ 1). `compat/phase_tick` nunca se pausa y coordina todo. `compat/phase_pin` va tras TRU.E y fuerza invulnerabilidad, posición y `DragonPhase`.
- **Chaos Prison** (ejecutor: dragón): `f1/cycle` (`$a` ataque, `$t` tick, `$c` espera), despachador `f1/atk_tick`, cada ataque acaba con `f1/atk_end`, bolsa `f1/pick*`. Ids: 1-8, 10-17, 19 (`f1/`), 20-23, 25 (`cpn/`) y 26-39 (`cpn/`, Java `PrisonAttacks`).
- **Torres** (ejecutor: cristal `dke.f1tower`): `f1/towers` (`$ta`, `$tt`, `$tc`), despachador `f1/tower_tick`, fin `f1/tower_end`, bolsa `f1/tpick*`. Ids: 1-4, 7, 8, 10, 12-17, 19-27, 29-31 (17 solo en Set of Fools; 21 y 24-31 nunca en Set of Fools).
- **Prime:** id en `$pk dke.sq`, interruptor `$p2xxx dke.compat`, usado `$uxxx dke.sq`. 1 `grid`, 2 `ebl` ENDER BLADE, 3 `gsh` GRAVITY-SHOCK, 4/5 `vrt` VIRTUE V/H, 6 `lzr` BLAST, 9 `p2/dsd`, 10 `p2/chg` ABYSSAL CHARGES, 11 `rpr` REAPER, 12 `trn` agujero negro, 13 `tt` TOWERTRIDENT, 14 `gm` GHASTMINE, 15 `fi` FISSION, 16 `ev` EVOLVED VORTEX, 18 BILINEAR y 19 TRILINEAR BOUNCING (Java `Bouncing`; `#run ender_bil|ender_tri`), 20 `fs` FURIOUS SHOT, 21 `stw` SNIPER TOWER, 22/26 `vrt` FURIOUS VIRTUE H/V, 23 `sk` SHOCKTRAIN, 24 `p2/fd` FURIOUS DIVE, 25 `fi/ff` FURIOUS FISSION, 27 `ui` UGLY IMPACT, 28 `mb` METEOR BURST, 29 `ra` RAIN AMETHYST, 30 `fbl` FURIOUS BLAST, 31 `sd` SOUL DRILL, 32 `fdr` FURIOUS DRILL (reusa `sd`), 33 `osl` OBSIDIAN DISK, 34 `fdk` FURIOUS DISK, 35/36 `edh` EYE DASH / FURIOUS, 37 `ebt` ENDERBITE.
- **Otros grupos:** `cr` Crystal Raid (blazes), `ds` DEATHSTRIKE, `hc` HYPERCHARGE, `gsp` GOLDEN SPEAR, `omt` OMNI-TRIDENT, `music`, `qte`, `si` invocación, `p1s` intro de Chaos Prison.
- **Daño de ataques nuevos:** `f1/cph {d:N}` (magia, enfriamiento de 1 s).
- **Rayo de cristal:** `beam_target:[I;x,y,z]` no se puede borrar: apagar con `f1/beam_park`, apuntar con `f1/beam_to`.
- **QTE (desde 1.0.31, propio):** `dpbqte play @s <tipo> <teclas> <ticks> <objetivo> <fn_ok> <fn_fallo> [opciones]` (ejecutor: el jugador; `dke:none` = nada); las funciones corren como el jugador en su dimensión. Interruptor `$qte dke.compat`. Desde Java, usar `QteSpec` (título, texto, color, cadenas, cancelación). ENDER BLADE (1.0.70) en Java: `ebl/axe_s` -> `/dpbhook ebq axe`, `x_sq` -> `ebq slash`, `x_q` -> `ebq throw`; clic derecho por `PlayerInteractEvent.EntityInteract` (interacción `dke.ebq.int`); Java llama a `ebl/q_axe` (solo parpadeo), `q_gone`, `q_rm`, `q_pen`, `q_done`, `x_start`, `x_throw`; borradas `q_tick|click|engage|wtime|wt|w_ok|w_retry|chk|s_ok|s2_ok|t_ok|fail`. Enlace jugador-hacha: `dke.ebqi` y tags `dke.ebq.p|b|on`. `qte_engine` ya no se usa; la carpeta `qte/` se borró.

## Probar
- `/dpb help`; `/dpb attack <nombre>` (= `dke:force/<nombre>`; Chaos Prison `cp/a<N>`, torres `cp/t<N>`, todos `cp/all_a|all_t`, parar `cp/stop`).
- `/dpb goto raid|eye|chaos|free|monologue|prime|roar|stop` (salta etapa a etapa desde donde esté), `/dpb skip wave|raid|towers|chaos|monologue|prime|roar`, `/dpb summon`, `/dpb stop`, `/dpb test on|off` (sin ataques automáticos), `/dpb reset` (pelea + isla), `/dpb reset island`.

## Trampas (1.21.1)
- `anchored eyes` afecta a **cada** `^` posterior, también en funciones llamadas: volver a `anchored feet` antes de avanzar un rayo.
- `tp` sobre un proyectil anula su velocidad vertical: primero `tp`, luego `Motion`.
- Las líneas con `$(x)` empiezan por `$`. `random value a..b` exige a < b. `damage` acepta un solo objetivo: `execute as @a[...] run damage @s`.
- Partículas: `dust{color:[r,g,b],scale:s}`, `block{block_state:"..."}`. Atributos: `attribute @s minecraft:generic.<attr> modifier add <id> <valor> add_multiplied_total`.
- Sonido nuevo: `.ogg` en `repo/mod/src/main/resources/assets/dke/sounds/sfx/...` + evento en `assets/dke/sounds.json`.
- Música: volumen siempre 1 (más se salta la barra de Música); `predicate=dke:music_zone`, no `dragon_lair`; nunca `stopsound X` + `playsound X` en el mismo tick.

## Estado actual
- **Versión: DPB mod 1.0.70** (Alined-henaid, 20-12-2026): rama `dpb-mod-1.0.70` (de `dpb-mod-1.0.69`), PR #15 y release `dpb-mod-1.0.70` (la 1.0.69 se borra); PR #2-#15 abiertos. Instalada, compila y carga en servidor dedicado, sin probar en el juego. `dpb-mod` = 1.0.8 de Ender + `126e13d` (17-12: `LICENSE` Apache 2.0, README nuevo que aún habla de `datapack/`/`resourcepack/`, `license="Apache-2.0"` en `neoforge.mods.toml`): aún NO juntado en las ramas propias (preguntar al usuario antes de hacer merge; luego adaptar el README a un solo jar).
- Detalle de cada versión 1.0.20-1.0.70: `grep` en `HISTORIAL.md` (sección VERSIONES). Claves vigentes: "láseres que orbitan el dragón" = 34 LASER (`lines orbit`); su rastro y el de los rayos de la jaula = aura de los pilares del Final Roar (`ClientVfx.fireTrailsDraw`, confirmado). 1.0.70: QTE en Java (`QteSpec`, `EnderBladeQte`, `/dpbqte demo`).
- 1.0.20-1.0.27 probadas en el juego por el usuario (11-12-2026); 1.0.28-1.0.66 y 1.0.68 sin probar.

## Pendiente
- Botín personalizado del dragón y sus logros (gancho `ender_dragon_death/ender_dragon_loot`), cuando el usuario lo diga.
- Lista de 37 puntos (12-12-2026): quedan ataques 18-21, 26-29, 31; 36 liberación (`free dragon intro.png`); 37 muerte vanilla en Chaos Prison (no sustituye DeathCine). Imágenes en `capturas/`: `rayo TE`, `rastro rayo TE`, `torre destruida`, `torre regenerandose`.
- Nombres "V" originales de los blazes: no aparecen en ningún sitio; se usan los del código (avisado).
- Más QTE con `QteSpec` desde Java (tabla del SPEC: cadenas `a22`, DEATHSTRIKE, Final Roar...).
- Llevar el QTE a SOUL DRILL (`sd/stop` es el gancho para quitar el taladro antes de tiempo).
- Sonido `dke:fx.ebl.parry` (bloqueo de espadas): falta el `.ogg` y el evento; luego usarlo en `ebl/parry_fx`.
- Opcional: espada del castigo (`ebl/q_pen`) que crezca girando.
- Ataques del SPEC: Tiempo detenido, Parry, Punto débil, Eco, Mirada, Fractura, Intercambio.
- Terminar Chimera Blaze, cuando el usuario lo pida.

## Complemento DPB Island FX (por hacer; confirmar antes de programar)
- Punto 26: shader propio sobre toda la isla en el Final Roar, en un mod aparte solo cliente (`repo/addon/`, jar en cada release) que se apaga con un pack de shaders (Iris por reflexión). Malla pegada a la superficie (cuadros 2x2), vetas moradas/blancas que palpitan, ondas desde el centro, sube con `IslandBreak` y se apaga al morir. El mod principal no depende de él: gancho de cliente que dispara `FinalRoar` (inicio/`end`) y `/dpbvfx islandfx on|off`. **Nada de copiar The Shooting Star** (All Rights Reserved): ni código ni ideas visuales.
