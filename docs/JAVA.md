# Java de Dragon Prime Battle

Generado por `tools/gen_docs.py` desde los comentarios del codigo (no editar a mano).
Paquete `dpb`: `mod/src/main/java/dpb/`. `client` = solo cliente.

## dpb

### DragonPrimeBattle

DRAGON PRIME BATTLE: un solo mod con toda la pelea del Ender Dragon. <pre> dpb.core constantes y puente con el scoreboard de las funciones dpb.command /dpb (pruebas) y /dpbhook (interno, para las funciones) dpb.ai IA de vuelo: dragon (DragonBrain) y jefes blaze (BlazeFlight, /dpbai) dpb.vfx efectos visuales propios (/dpbvfx, render en el cliente) dpb.island pilares, portal central, llegada al End, la isla jardin y su proteccion dpb.block Dragon Blood (fluido de las grietas) y su cubo dpb.mixin enganches con el codigo de vanilla data/dke... las funciones (Set of Fools, Chaos Prison, Prime, musica, monologos, raid, barras): va dentro del .jar </pre>

- `onPayloads`: DPB mod 1.0.25: paquetes de VFX (solo al cliente); cada uno despierta el repartidor ClientHub / ejecutor: carga del mod / forzar: /dpbvfx
- `onEntityTick`: DPB mod 1.0.25: IA del dragon y de Chimera Blaze; sale enseguida con cualquier otra entidad / ejecutor: servidor, cada entidad / forzar: /dpb summon
- `onJoin`: Al aparecer: item_display de las funciones con interpolacion; creepers de efecto (Fuse 0, el creeper mutante de la gravedad) invisibles.
- `onEffect`: Ningun jugador puede volverse invisible en el End (pociones de mobs, cristales, comandos): se ve siempre en la pelea.
- `pregen`: 1.0.2g: la isla se genera nada mas arrancar el mundo (3 s despues), aunque nadie haya entrado al End: asi al llegar ya esta hecha y no se calcula delante del jugador. Solo si no se hizo nunca ($init dke.isl distinto de 4). DPB mod 1.0.34: la construccion es entera en ese tick (Garden.finishNow): al 
- `onServerTick`: DPB mod 1.0.25: tick del servidor de DPB; lo de la pelea solo corre con jugadores en el End / ejecutor: servidor / forzar: entrar al End

## dpb.ai.blaze

### BlazeAiCommand

/dpbai <entidades> roam | hover | off | goto <x y z> <vel> | orbit <centro> <radio> <grados/tick> | speed <mult> | box <desde> <hasta> | impulse <vx vy vz> impulse suma a la velocidad (golpe de ala); no hace nada en goto. Devuelve el numero de entidades cambiadas.

### BlazeFlight

Vuelo con inercia: velocidad propia + aceleracion limitada hacia un objetivo (steering "seek/arrive"). Atraviesa bloques (setPos directo, como el tp de antes). Estado en getPersistentData().dpbai. Modos: roam (vaga alrededor del jugador dke.cb.tgt dentro de la caja), hover (frena y flota), goto (va a un punto a una velocidad), orbit (circulo horizontal alrededor de un centro), off (no toca nada).

- `roamGoal`: Punto de paso del modo roam: alrededor del jugador objetivo (14-28 bloques, 8-20 encima), dentro de la caja.
- `look`: Mira al marcador dke.cb.lk (ataque bloqueado), si no al jugador objetivo, si no hacia donde vuela.

## dpb.ai.dragon

### BlackHole

DPB mod 1.0.6: AGUJERO NEGRO (sustituye al tornado). Lo lleva el nucleo tornado_core de las funciones: cada tick llama a {@code /dpbhook blackhole} en su posicion con su edad (tornado_t): 1..70 se forma (aviso), 71..370 activo, despues se cierra. 1.0.16: mas grande, atrae desde 30 bloques y, activo, persigue a 1 bloque por segundo al jugador mas cercano. El dibujo y la atraccion los hace el cliente (ClientVfx: disco de acrecion morado, particulas de portal que vienen desde lejos, tiro cada vez mas fuerte cuanto mas cerca); aqui el servidor sincroniza el estado y, si un jugador cruza el horizonte, lo manda a y 200 sobre el agujero y lo deja caer.

- `chase`: 1.0.16: 1 bloque/s hacia el jugador mas cercano, pegado al suelo (la altura cambia despacio; sobre el vacio la mantiene).
- `tick`: Un tick del agujero: core = nucleo en el suelo (el centro se eleva LIFT) y edad age.
- `swallow`: 1.0.6: cruzo el horizonte: oscuridad (darkness + ceguera corta) y, a oscuras, aparece en y 200 sobre un punto al azar de la isla con suelo firme (nunca sobre el vacio); un poco de caida lenta mientras dura la ceguera, y cuando vuelve la vista ya esta cayendo.

### Bouncing

DPB mod 1.0.36: BILINEAR BOUNCING (Prime id 18) y TRILINEAR BOUNCING (id 19) en Java (antes 1.763 funciones de bilinear/, trilinear/ y grd/). Servidor: bolas (item_display con magical_fire_charge) que rebotan en los bordes, en el terreno y entre si, dano de 10 corazones con 2 s de respiro, empuje de las paredes del cubo (trilinear), sonidos y #run ender_bil / ender_tri (los leen p2/sched y tri/cover_tick). Lo visual (matriz, paredes, rejilla del suelo, destellos) lo dibuja vfx.client.BouncingFx (VfxPayload.BOUNCING, count = evento). - BILINEAR: 2 planos verticales que se cruzan en el centro (z = 0 y x = 0), 200 x 55; 10 bolas por plano. - TRILINEAR: cubo de 80 x 55 x 80 con techo; 8 bolas en 3D; las paredes no se pueden cruzar. Tiempo: t 0-19 aviso, t 20 erupcion, t 20-420 activo, t 420 fin. Ejecutor: /dpbhook bouncing bi|tri|stop (p2/sq_pick, p2/sq_reset). Forzar: /dpb attack bilinear_bouncing | trilinear_bouncing.

- `start`: DPB mod 1.0.36: empieza el ataque si no hay otro en marcha / ejecutor: /dpbhook bouncing bi|tri (como el dragon) / forzar: /dpb attack bilinear_bouncing o trilinear_bouncing
- `stop`: DPB mod 1.0.36: corta el ataque (bolas fuera, sonidos parados) / ejecutor: /dpbhook bouncing stop (p2/sq_reset) / forzar: /dpb stop
- `tick`: DPB mod 1.0.36: un tick del ataque: aviso, erupcion, bolas, dano, empuje y fin / ejecutor: servidor (DragonPrimeBattle.onServerTick) / forzar: /dpb attack bilinear_bouncing
- `world`: Posicion en el mundo de una bola. Plano 0 (bi): z = 0, eje local x = +x; plano 1: x = 0, eje local x = +z.
- `collide`: Choque entre dos bolas del mismo espacio: cambian el sentido en el eje por el que se acercan.
- `cross`: BILINEAR: bolas de planos distintos solo chocan en la linea de cruce (las dos a menos de 6 bloques del centro).
- `terrain`: Rebote contra bloques solidos: mira 1,8 bloques por delante en cada eje (si la bola ya esta dentro de un bloque, la deja salir).
- `push`: TRILINEAR: las 4 paredes no se pueden cruzar: banda dura (< 0,6) lleva al jugador a su lado; banda blanda (< 1,6) lo empuja.
- `sounds`: DPB mod 1.0.36: sonidos para cada jugador segun el tick (aviso, erupcion, zumbido en bucle y final) / ejecutor: servidor (tick) / forzar: /dpb attack bilinear_bouncing

### ChaosRays

Rayos de la Chaos Prison con el dragon liberado (tag dke.freed): dejan las 3 orbitas fijas del centro y vagan por la isla en arcos redondos encadenados, cada uno con su centro y radio al azar. Al cambiar de arco el centro nuevo queda en la normal del rayo (a un lado u otro), asi la curva sigue sin saltos y a veces gira al reves (forma de S). Las funciones (hazards/arm) dejan de moverlos mientras el dragon esta libre.

- `newArc`: Arco nuevo que pasa por (x, z) con rumbo "heading": radio 5-20, centro a la izquierda o a la derecha.

### DeathRoutes

DPB mod 1.0.17: rutas de los 2 lasers del DEATHSTRIKE. DPB mod 1.0.30: cada pasada es una de las 12 figuras del dibujo del usuario ({@link #figure}), simetrica y del mayor tamano que quepa; cada laser recorre su trazo y los dos acaban a la vez. Ninguna ruta entra en el circulo de exclusion de una torre ni hace que el haz (del centro al suelo) lo cruce. Desde las funciones (ds/*): /dpbhook deathstrike warn | fire | step | clear.

- `warn`: DPB mod 1.0.30: crea las 2 rutas (una figura de {@link #figure}: cada laser hace su trazo continuo, iguales de largas o no) y manda la marca del suelo completa / ejecutor: ds/pass_init (/dpbhook deathstrike warn) / forzar: /function dke:force/deathstrike
- `fire`: Coloca las cabezas (marcadores dke.ds.ha y dke.ds.hb, que hacen el dano) al principio de su ruta.
- `step`: Un tick: avanza, mueve las cabezas, dibuja los haces y borra lo recorrido. Devuelve 0 al terminar.
- `at`: DPB mod 1.0.30: punto de la ruta i por el que va su laser: los dos acaban a la vez aunque sus trazos midan distinto.
- `build`: DPB mod 1.0.30: figura al azar, girada al azar (de 18 en 18 grados, alineada con torres o huecos) y del mayor tamano que no toque ninguna torre y quede sobre la isla / ejecutor: warn / forzar: /function dke:force/deathstrike
- `land`: sobre la isla de principio a fin (en el vacio no hay donde dibujar la marca)
- `place`: Escala (radio 1 -> rad) y gira una figura.
- `force`: DPB mod 1.0.30: la proxima pasada usa la figura n (0-11) / ejecutor: /dpbhook deathstrike figure n / forzar: ese comando y /function dke:force/deathstrike
- `figure`: DPB mod 1.0.30: las 12 figuras del dibujo del usuario (capturas/pasted file.png), limpias y simetricas, en radio 1. Cada una son 2 trazos continuos, uno por laser ([0] rojo, [1] negro); entre los dos forman la figura entera (los tramos que se repasan van y vuelven por el mismo sitio) / ejecutor: bui
- `star`: Estrella {n/m} de radio r en un solo trazo (n y m sin divisores comunes).
- `arrow`: Brazo de la cruz: del centro a la punta en el angulo an, punta de flecha de dos lados y vuelta al centro.
- `tangent`: Punto donde se tocan los circulos interiores i y j (centros a distancia d, angulos 90 + 120k).
- `circleFrom`: Recorre el circulo interior i (radio r) desde el punto "from" un angulo sw.
- `sweep`: Angulo (positivo) que hay que girar en el circulo i, en el sentido dir, para ir del punto p al punto q.
- `resample`: Un punto por bloque de recorrido.
- `clear`: true si ni la ruta ni el haz que baja desde el centro entran en el circulo de exclusion de ninguna torre.

### DiveWave

DPB mod 1.0.4: dano de la onda del dive del mod (/dpbvfx divewave grande). El frente avanza con la misma formula que dibuja el cliente (ClientVfx.dwRadius) hasta el borde de la isla; golpea una vez a cada jugador que esta en el suelo cuando le pasa por debajo: se esquiva saltando. Sustituye a las ondas de particulas (vertical y horizontal) de los dives.

- `start`: 1.0.4: onda nueva en c (mismo alcance que el dibujo: distancia al centro de la isla + 145).
- `radius`: 1.0.4: radio del frente a los t ticks (igual que el cliente para las ondas grandes).
- `source`: Dano de las ondas (true_ending:mob_attack_pierce_shield, del dragon). 1.0.16: tambien PlaneWave y MegaDive.
- `tick`: 1.0.4: avanza las ondas y golpea a los jugadores en el suelo que cruza el frente.

### DragonBrain

IA DE VUELO DEL DRAGON. Sustituye el "empujar con tp cada tick" de las funciones (compat/dragon_bounds, el tp al centro al posarse) por objetivos de vuelo: el dragon sigue moviendose con la fisica de vanilla (alas, giro, inercia) y solo cambia HACIA DONDE vuela. <ul> <li>Vuelta de espera (HOLDING_PATTERN): orbita continua entre radio 40 y 80 alrededor de la isla, a 16-34 bloques del suelo o de la punta de los pilares; cambia a veces de sentido, hace pasadas sobre los jugadores y tandas de embestidas. Las decisiones de vanilla (posarse, ir a por un jugador) se toman con las mismas probabilidades, al acabar cada tramo.</li> <li>Aproximacion (LANDING_APPROACH): planeo recto hacia la punta del pincho central, sin el teletransporte de antes.</li> <li>Prime (fase 3): ronda dentro del anillo de torres (orbita 30-56, embestidas 34-58, nunca mas de 76 del centro) y cambia de sentido mas a menudo.</li> <li>Seguridad (todas las fases libres): mira 8-24 bloques por delante y sube antes de chocar con la isla o un pilar; si sale de la arena durante una carga, vuelve a la vuelta de espera.</li> </ul> No toca al dragon mientras un ataque lo controla: fases distintas de las anteriores, tags trueEnding_inattack / dke.ds.*, secuencias (dke.seq), espejos de TRU.E, o si un comando lo acaba de teletransportar (cede 30 ticks).

- `orbitClamp`: Radio de orbita en [lo, hi]: en Prime el anillo de torres, si no el normal.
- `controls`: La pelea de DPB tiene a este dragon en vuelo libre y nada mas lo esta controlando.
- `postTick`: Cada tick tras moverse el dragon (EntityTickEvent.Post): detecta teletransportes de comandos y aplica la seguridad.
- `teleported`: Antes de decidir (inicio de la fase): si alguien movio al dragon de golpe desde el tick anterior, cede el control.
- `holdTick`: Sustituye DragonHoldingPatternPhase.doServerTick. Orbita continua: el objetivo va siempre ~32 grados por delante en el circulo, con radio y altura que cambian despacio (sin los giros bruscos de ir de punto en punto, que lo hacian tambalearse). Cada 5-10 s decide: posarse, cargar, pasada sobre un jug
- `swoopTick`: 1.0.16: pasada en picado: sube con fuerza hasta climb y desde ahi se lanza en picado hacia el punto junto al jugador.
- `near`: 1.0.16: sonido del dragon en vuelo rapido. playSound lo dejaba en el punto de salida mientras el dragon se alejaba a ~48 bloques por segundo y casi no se oia: ahora suena para cada jugador del End en la direccion del dragon, a 12 bloques como mucho.
- `dashFx`: 1.0.16: sonido de una embestida. DPB mod 1.0.22: sin la onda de viento (barrera del sonido): esa es la del DODGE (dodgeFx). Ejecutor: servidor (vuelo del dragon). Forzar: embestidas del vuelo normal.
- `dodgeFx`: DPB mod 1.0.22: onda de viento (barrera del sonido, Fx.SONIC) del DODGE, en la direccion en que se mueve el dragon (si apenas se mueve, hacia donde mira). Ejecutor: dragon (/dpbhook dodge, desde dke:dg/go). Forzar: /function dke:force/dodge
- `ramTick`: 1.0.6: EMBESTIDA: 22 ticks frenando y mirando al jugador (rugido, linea de aviso del mod hacia el), luego carrera recta a donde estara (posicion + velocidad x 8) a 2.9 b/tick; si lo toca: empujon fuerte (2.6 horizontal, 0.9 hacia arriba) y 8 de dano. Acaba al pasar de largo, al tocar suelo o a los 3
- `vertTick`: 1.0.6: embestida vertical de la rabia (sube recto ~40 bloques) y al acabar lanza el mega picado (SUPER DIVE).
- `approachTick`: Sustituye DragonLandingApproachPhase.doServerTick: planeo hasta la punta del pincho central.
- `resetApproach`: Al salir de la aproximacion por otra via (ataque, golpe) se reinicia.
- `safety`: Fases libres de vanilla (carga, ataque en picado): si sale de la arena, vuelta de espera.
- `avoidTerrain`: Mira por delante y, si va a chocar con la isla o un pilar, sube el objetivo y da un empujon de ala hacia arriba.
- `clearance`: Altura minima segura en (x, z): el suelo o, cerca de un pilar, su punta.

### DragonTick

DPB mod 1.0.39: tick del dragon en Java (sustituye a dragons/ender_dragon_start y dragons/dragon_tick del DKE viejo, sin variantes ni dificultad). Inicio (cada segundo, dragon nuevo en la guarida sin dke.started): tags dke.entity/dke.ticking/dke.started, $$dke.global dke.alive 1, dke.phase 1, marca los cristales con dke.end_crystal, compat/perch_raise y $dke.regen_cd 0. Cada tick (sin pausa $pz, sin dke.seq 1 ni dke.ret, fase distinta de 0): borra el agua que cae cerca del dragon y los explosivos (#dke:explosives, camas) a su alrededor, con chispa de cama y sonido. Ejecutor: servidor (onServerTick, solo con jugadores en el End). Forzar: /summon ender_dragon en el End (o /dpb summon).

- `inLair`: Guarida del dragon (predicado dke:dragon_lair): |x| y |z| <= 100 en el End.
- `start`: Inicio del dragon (antes dragons/ender_dragon_start); tambien /dpbhook dragonstart (si/finish).
- `clean`: Agua que cae (nivel 8) y explosivos junto al dragon (antes el principio de dragons/dragon_tick y dragons/bed_destroyed).

### EnderBite

ENDERBITE (Prime, id 37): el dragon ruge y se encara (1 s), embiste al jugador a gran velocidad, lo agarra con la boca (queda pegado, sin poder moverse), lo eleva mordiendolo 3 veces y lo suelta con caida lenta. Mientras dura el dragon lleva el tag dke.ebt (el planificador p2/sched lo cuenta como ocupado). El movimiento lo pone DragonBrain.holdTick (steer) y el tiempo, el agarre y los mordiscos {@link #postTick}, tras moverse el dragon.

- `begin`: Desde /dpbhook enderbite (ejecutor: dragon).
- `mouth`: Boca: delante de la cabeza, en la direccion cuerpo -> cabeza.
- `steer`: Llamado desde DragonBrain.holdTick: velocidad segun la etapa.
- `postTick`: Cada tick tras moverse el dragon.

### FinalRoar

THE FINAL ROAR (fase 4): al perder Prime el dragon no muere. <ol> <li>RISE: le sale la luz de dentro (rayos como al morir) y vuela hasta flotar sobre el centro (ritual de TRU.E).</li> <li>ARRIVE: temblor de pantalla, rugido enorme con rayos y un empujon que aleja a todos (se puede caer de la isla).</li> <li>HOLD: suspendido en un pilar de luz; quien entra al pilar sube flotando hasta su altura. Lanza sin parar la espiral de pilares hacia fuera ({@link RoarSpiral}). Solo muere con un golpe cuerpo a cuerpo de un jugador.</li> </ol> Lo empiezan las funciones (compat/final_roar_start -> /dpbhook roar) y el dragon lleva el tag {@link #TAG}.

- `tick`: Cada tick del dragon con el tag (DragonPrimeBattle).
- `storm`: 1.0.2g: rayos morados neon y meteoritos (cargas magicas con estela de fuego morado) mientras esta suspendido.
- `meteorHit`: Impacto del meteorito (1.0.2g: onda, alcance y fuego segun su tamano).
- `lose`: 1.0.2g: DERROTA. Pasado el minuto: mega explosion (fogonazo, anillos, temblor), todos salen volando hacia el vacio (sin proteccion de caida) y el dragon desaparece sin morir. Las funciones vuelven a dejar la isla con las perlas.
- `rewindFx`: 1.0.2g: mientras los pilares vuelven atras (ultimos 3 s): sonidos que suben de tono y temblor creciente.
- `arrive`: Llega al centro: temblor, rugido, rayos alrededor y empujon hacia fuera.
- `push`: dir horizontal (normalizada), ticks de empuje horizontal (3.9/tick), ticks de subida y velocidad de subida.
- `pushTick`: 1.0.2i: cada tick del servidor (End): aplica los empujones pendientes.
- `onFall`: 1.0.2g: sin dano de caida tras el empujon de la llegada (DragonPrimeBattle registra el evento).
- `lift`: Quien esta dentro del pilar central sube flotando hasta la altura del dragon y se queda ahi. 1.0.2g: la subida y el movimiento libre (andar en el aire con WASD, saltar/agacharse) los hace el cliente (ClientVfx.liftPlayer); aqui solo se quita el dano de caida y se pone caida lenta.
- `allowDamage`: Daño al dragon (DragonPrimeBattle): en el ritual nada le hace dano; suspendido solo el golpe cuerpo a cuerpo de un jugador, que lo mata.
- `end`: El dragon murio o desaparecio: se apagan la espiral y el pilar.
- `yawTo`: Giro del dragon para mirar en la direccion v (el modelo del dragon mira al reves que el resto de entidades).

### MegaDive

DPB mod 1.0.16: MEGADIVE (Prime, id 38): sube muy alto sobre el jugador, 2 s preparandose (marca en el suelo que se cierra, energia que converge en el dragon), cae en vertical a gran velocidad con la barrera del sonido delante y, al tocar suelo, onda expansiva con dano, explosion y temblor. Mientras dura, el dragon lleva el tag dke.mgd (p2/sched lo cuenta como ocupado). Lo mueve DragonBrain.holdTick (steer) y el tiempo lo lleva {@link #postTick}. Forzar: /function dke:force/megadive

- `begin`: Desde /dpbhook megadive (ejecutor: dragon).
- `ground`: Suelo firme de esa columna; si es vacio, other.

### PlaneWave

DPB mod 1.0.16: dano de las ondas de VIRTUE (/dpbvfx planewave). Anillo que se abre 1 bloque por tick en el plano donde se dibuja el ojo (perpendicular al laser) y golpea una vez a cada jugador que cruza. Sustituye a los 270 marcadores de particulas de p2/vwave_f*, con el mismo alcance (105 bloques), grosor (1.4) y tipo de dano.

### PrisonAttacks

DPB mod 1.0.40: ataques de la Chaos Prison sacados de las variantes del DKE viejo (tanda 1), adaptados al dragon fijo en la jaula y con VFX del mod. El ataque lo arranca cpn/a<id> con /dpbhook cpx <nombre> y acaba solo: pone $cpx dke.f1 a 0 y cpn/a<id> llama a f1/atk_end. Si $a dke.f1 deja de ser su id (cp/stop, fin de fase) se corta y limpia. 26 SLAM (Zombie/vanilla): 3 ondas que salen del suelo bajo la jaula; se esquivan saltando. 27 METEORS (vanilla): 16 meteoritos con marca en el suelo, la mitad sobre jugadores. 28 END RODS (vanilla): 3 anillos de varas del End que brotan del suelo hacia fuera. 29 SIRVIENTES (Zombie, Skeletal, Nether, Tyrant, Desert, Moss): 3 sirvientes de un tipo al azar junto a cada jugador (max 3). 30 REBOTE (Moss): 3 pulsos; quien esta en el suelo sale despedido hacia arriba. 31 SONIC BOOM (Sculk): 3 rayos sonicos a jugadores en el suelo. 32 IGLU (Frost): cupula de hielo sobre hasta 3 jugadores; al romperse congela a quien siga dentro. DPB mod 1.0.41 (tanda 2): 33 HECHIZO (Elder): uno al azar: colmillos que se cierran sobre cada jugador, levitacion o 3 vex por jugador. 34 LASER (Beacon): 2 haces opuestos que barren el suelo dando una vuelta entera. 35 BOLAS DE FUEGO (Desert): 10 bolas de fuego a los jugadores, estallan al chocar. 36 RAYOS (Thunder): 3 tandas de rayos con marca previa sobre jugadores y al azar. 37 MISILES (Artillery): 6 cohetes que suben y caen sobre marcas en el suelo (las minas ya estaban en la Chaos Prison). 38 AMATISTAS (Last): 3 rafagas de amatistas que persiguen un poco a los jugadores. 39 LASERES + ONDA (10k): un laser por jugador (max 5) que lo persigue con retraso y al final una onda desde la jaula. Dano: f1/cph (magia, enfriamiento de 1 s). Ejecutor: servidor (tick). Forzar: /dpb attack cp/a26 ... cp/a32.

- `start`: DPB mod 1.0.40: arranca un ataque por nombre / ejecutor: cpn/a26..a32 (dragon) / forzar: /dpb attack cp/a26
- `clear`: DPB mod 1.0.40: corta el ataque en curso / ejecutor: tick o /dpbhook cpx stop / forzar: /dpb attack cp/stop
- `slam`: ---- 26 SLAM: ondas de 36 bloques en 40 ticks (radio con el mismo suavizado que "lines wave"); pega 6 en la banda si estas en el suelo
- `meteors`: ---- 27 METEORS: cada 8 ticks una marca; 24 ticks despues cae la columna de luz y estalla (7 en 3,5 bloques)
- `rods`: ---- 28 END RODS: 3 anillos de 24 varas que avanzan 1 bloque cada 2 ticks hasta 40; cada vara pega 6 a 1,6 bloques DPB mod 1.0.51: las varas ya no son bloques: el mod las dibuja como objetos 3D grandes que brotan del suelo (lines rods, un paquete por anillo y paso) y pegan el doble (3 -> 6) / ejecut
- `servants`: ---- 29 SIRVIENTES: aviso de sigilo en el suelo y a los 40 ticks 3 sirvientes del tipo elegido junto a cada jugador
- `bounce`: ---- 30 REBOTE: aviso en los pies de cada jugador y pulso verde; quien siga en el suelo sale despedido (4 de dano)
- `sonic`: ---- 31 SONIC BOOM: carga y 3 rayos al jugador en el suelo mas cercano (7 en la linea y en 4 bloques del choque)
- `igloo`: ---- 32 IGLU: aviso hexagonal y nevada 30 ticks; luego cupula de hielo compacto (radio 4) que dura 160 ticks
- `igloos`: DPB mod 1.0.40: al romperse un iglu (TempBlocks ya lo quita) congela 6 a quien siga dentro / ejecutor: tick / forzar: cp/a32
- `spell`: ---- 33 HECHIZO: carga 40 ticks; colmillos (5 anillos que se cierran), levitacion o vex
- `sweep`: DPB mod 1.0.53: los haces son el laser nuevo orbit (orbitBeam) / forzar: /dpb attack cp/a34 ---- 34 LASER: 2 haces opuestos que bajan del dragon al suelo (a 30 bloques) y giran 360 grados en 120 ticks; pegan 2 cada segundo
- `fireballs`: ---- 35 BOLAS DE FUEGO: 10 bolas (una cada 8 ticks) hacia jugadores al azar; estallan al chocar (6 en 3 bloques)
- `thunder`: ---- 36 RAYOS: 3 tandas (t20, t50, t80) de marcas; 14 ticks despues cae el rayo (solo visual) y pega 6 en 2,5 bloques
- `missiles`: ---- 37 MISILES: 6 cohetes que salen hacia arriba (20 ticks) y luego caen en picado sobre su marca (6 en 3,5 bloques)
- `amethysts`: ---- 38 AMATISTAS: 3 rafagas (t20, t45, t70) de una amatista por jugador (max 5) que gira un poco hacia el (4 al dar)
- `orbitBeam`: DPB mod 1.0.53: laser que gira alrededor del centro con el laser nuevo (lines orbit, vfx.client.CpLasers): rojo fino; si cruza a un jugador, grueso con estallido (VfxCommand mira la caja del jugador) / ejecutor: servidor (sweep) / forzar: /dpb attack cp/a34
- `dragon`: ---- utilidades

### RoarSpiral

Pilares de luz de The Final Roar (la invocacion de Prime al reves): pura matematica para que el servidor (dano) y el cliente (dibujo) vean exactamente los mismos pilares sin mandar uno a uno. Todo nace en el anillo {@link #R0} (borde del pilar de elevacion) y se aleja hasta {@link #RMAX}. 1.0.2g: menos pilares por patron pero varios patrones que se cruzan (interferencia fuerte y aleatoria): <ol> <li>espiral lenta (3 brazos);</li> <li>espiral rapida al reves (3 brazos) con desfase al azar en cada oleada;</li> <li>anillos de pilares que se expanden en momentos al azar y con velocidad al azar;</li> <li>radios rectos (2-4) que salen disparados con un giro pequeno al azar.</li> </ol> El azar sale de un hash del numero de oleada: igual en servidor y cliente.

- `forEach`: Recorre los pilares vivos en el tick t (desde el inicio): fn(x, z, edad, id) relativos al centro.
- `wave`: Oleadas cada "period" ticks que salen a "speed" bloques/tick.

### UglyBlades

DPB mod 1.0.32: vuelo curvo de las 2 espadas de UGLY IMPACT. Salen de los lados del dragon (dke.ui.mark), cada una hace un arco hacia fuera por su lado (curva de Bezier cuadratica) y se cierran sobre el punto de impacto, donde chocan a la vez en t=50. Las espadas siguen siendo los item_display dke.ui.swr / dke.ui.swl de ui/wait (giro y dano en ui/sw_tick). Ejecutor: /dpbhook uiblades como el marcador dke.ui.c (en su posicion y con su giro). Forzar: /dpb attack ugly_impact

- `launch`: DPB mod 1.0.32: registra el vuelo de las espadas y las pone junto al dragon / ejecutor: marcador dke.ui.c (ui/wait) / forzar: /dpb attack ugly_impact
- `tick`: DPB mod 1.0.32: mueve cada espada por su curva (lenta al salir, rapida al llegar); si la espada ya no existe, se olvida / ejecutor: servidor (DragonPrimeBattle.onServerTick) / forzar: /dpb attack ugly_impact

## dpb.block

### DpbBlocks

Bloques e items propios del mod: Dragon Blood y su cubo (1.0.15).

### DpbFluids

DPB mod 1.0.2g: la lava morada como fluido de verdad: fluye como la lava del Overworld (lenta, 4 bloques), los mobs la evitan (camino LAVA, al lado DANGER_FIRE), no se puede nadar ni apagar fuego en ella. 1.0.15: DRAGON BLOOD (antes purple_lava; los mundos viejos se convierten solos por los alias): con cubo y las mismas reglas que LavaFluid: la reemplaza solo el agua, tarda 4 veces mas en subir de nivel, deshace lo que arrasa y con el agua hace obsidiana, piedra rota o piedra.

- `props`: Como la lava del Overworld: baja 2 niveles por bloque, busca cuesta a 2 bloques y avanza cada 30 ticks.
- `setup`: 1.0.15: agua al lado (fuente -> obsidiana, corriente -> piedra rota) y dispensador con el cubo, como la lava.
- `replaced`: Reglas de LavaFluid que BaseFlowingFluid no trae (compartidas por la fuente y la corriente)
- `onWater`: Cae sobre agua: piedra. @return true = ya no hay que extenderse.

### DragonBloodBlock

DPB mod 1.0.2g: ahora es un fluido de verdad (DpbFluids): fluye como la lava, los mobs la evitan (camino LAVA) y quema con fuego morado al que entra (entityInside). Antes: lava morada de las grietas: no fluye ni se rompe. Al pisarla prende al que la pisa y deja encima el fuego magico morado de Illager Invasion (si esta instalado), que se apaga solo. De vez en cuando burbujea con chispas moradas.

- `entityInside`: 1.0.2g: dentro de la lava morada: arde, recibe dano como en la lava y le sale fuego magico morado encima (Illager Invasion; si no, fuego de alma).
- `launch`: DPB mod 1.0.22: la lava morada lanza al jugador unos 6 bloques hacia arriba (una vez por contacto: si ya sube rapido no repite), con chispas y sonido. Ejecutor: servidor (entityInside). Forzar: meterse en Dragon Blood (cubo creativo).
- `randomTick`: Muy de vez en cuando una llama morada sale sola de la grieta.
- `isRandomlyTicking`: Solo la fuente (nivel 0) suelta llamas solas.

## dpb.command

### DpbCommand

Comandos de Dragon Prime Battle. {@code /dpb}: solo lo necesario para probar la pelea (saltar fases, raids y oleadas, provocar ataques y reiniciar); {@code /dpb help} lo explica. {@code /dpbhook} es interno: lo usan las funciones para pedirle cosas al mod (cambios de la isla, crear el dragon, The Final Roar, estelas de fuego) y no sale en la ayuda.

- `dget`: DPB mod 1.0.69: valor de /dpbhook dget (como data get entity: floor(valor * escala)) / ejecutor: la entidad / forzar: ver dget.
- `dset`: DPB mod 1.0.69: cambia un campo del ejecutor como data modify (ver /dpbhook dset) / ejecutor: la entidad / forzar: ver dset.
- `fn`: Ejecuta dke:<path> como lo haria /function.
- `attacks`: Ataques que se pueden provocar: dke:force/* menos los que no son ataques.
- `endEyes`: 1.0.2g: pone en cada item_display un ojo de End Remastered distinto (o el ojo de ender si no esta el mod).

### HelpBook

/dpb help: los comandos (pulsar uno lo escribe en el chat) y la lista de ataques.

### IntroTrace

DPB mod 1.0.54: traza de la invocacion en logs/latest.log ("[DPB] invocacion ..."): al empezar, cada 25 ticks de $t dke.si y al acabar o cancelarse; dice si existen el marcador del centro (dke.si.c), el huevo (dke.si.e), las alas y cuantos jugadores hay en el End. Sirve para encontrar por que la invocacion se queda en los dragones. Ejecutor: servidor (DragonPrimeBattle.onServerTick). Forzar: coger las 4 perlas o /dpb summon.

### SkipTo

DPB mod 1.0.53: /dpb goto <fase>: salta etapa a etapa (una cada segundo, esperando a que cada salto surta efecto) hasta la fase pedida, empezando desde donde este la pelea (incluso sin dragon). Etapas: NONE (sin pelea) -> INVOC (invocacion) -> RAID (Set of Fools) -> EYE (ojo del centro) -> INTRO (intro de la Chaos Prison) -> CHAOS -> FREE (liberado) -> MONO (monologo) -> PRIME -> ROAR. Destinos: raid, eye, chaos, free, monologue, prime, roar. Si una etapa no avanza en 30 s se para y avisa. Ejecutor: servidor (DragonPrimeBattle.onServerTick). Forzar: /dpb goto chaos (o /dpb goto stop).

- `start`: DPB mod 1.0.53: empieza un salto encadenado / ejecutor: jugador (/dpb goto) / forzar: /dpb goto <fase>
- `state`: DPB mod 1.0.53: etapa actual de la pelea / ejecutor: servidor / forzar: -
- `tick`: DPB mod 1.0.53: cada segundo mira la etapa y lanza el salto que toca (atajos: a prime/roar/monologo directo desde la Chaos Prison) / ejecutor: servidor / forzar: /dpb goto <fase>

## dpb.core

### Dpb

Constantes compartidas por todas las secciones del mod.

### Scores

Puente con el scoreboard de las funciones (objetivos dke.*). Lee y escribe sin crear objetivos que las funciones no tengan, salvo {@link #set}, que crea el objetivo si falta (como hace load.mcfunction).

- `get`: Valor de un jugador falso ("$st") o de una entidad; {@code fallback} si no hay objetivo o puntuacion.
- `set`: DPB mod 1.0.39: puntuacion de una entidad (crea el objetivo si falta) / ejecutor: servidor / forzar: lo usan DragonTick y EndCrystals.

## dpb.island

### ArenaGuard

Proteccion de la isla del End: <ul> <li>Nadie rompe bloques en ninguna fase: ni jugadores (menos en creativo), ni mobs, ni el dragon, ni explosiones ni proyectiles (radio {@link #PROTECT_R}, incluye los islotes flotantes).</li> <li>Lo que se pone en la isla principal (radio {@link #ARENA_R}: bloques y cubos) desaparece a los 30 s. Mientras tanto quien lo puso lo puede volver a quitar.</li> </ul>

- `Placed`: Bloques puestos: posicion -> (bloque, tick en que se va).
- `fight`: 1.0.5: hay pelea (dragon, invocacion o Set of Fools): solo entonces puede haber mobs hostiles en la isla principal.
- `wildHostile`: 1.0.5: mob hostil o enderman de la naturaleza (sin etiquetas de las funciones ni nombre).
- `onSpawn`: 1.0.5: sin pelea no aparecen mobs hostiles ni endermans en la isla principal (el resto del End, normal).
- `clearHostiles`: 1.0.5: cada segundo, sin pelea, los mobs hostiles y endermans que queden en la isla principal se van (nube de portal).
- `bucket`: Liquido vaciado con un cubo por un jugador (BucketItemMixin).
- `tick`: Cada segundo (DragonPrimeBattle): quita lo que lleva 30 s puesto, si sigue ahi.

### ArrivalPlatform

Llegada al End: plataforma de ladrillo de end en x=170 con el suelo en y{@value #FLOOR_Y} (se aparece en y90) y una escalera de 5 de ancho hacia la isla que baja 1 bloque cada 2 (bloque entero y losa alternos: la bajada es de medio bloque en medio bloque) hasta tocar el suelo. EndPortalBlockMixin lleva aqui a quien entra por el portal.

- `spawn`: Punto donde aparece el jugador (construye si hace falta).
- `stairEndX`: x donde la escalera llega a la isla (los estanques y los adornos no se acercan).
- `support`: 1.0.2g: pilar de soporte desde "top" hacia abajo hasta el suelo de la isla (end stone, columna de purpur y base de ladrillo); si debajo solo hay vacio en 70 bloques no se pone.
- `reground`: 1.0.4: alarga hasta el suelo los pilares de soporte de la plataforma y de la escalera (esquinas y laterales cada 8 pasos) que quedaron colgando porque el relieve de debajo cambio (reinicio, Set of Fools, Chaos Prison, regeneracion).
- `clearOld`: Quita llegadas anteriores (plataformas y puentes de versiones viejas) sin tocar el end stone de la isla.
- `isStair`: Bloques de la plataforma y la escalera.
- `load`: Al cargar el mundo: recuerda donde acaba la escalera guardada.

### BossOrb

DPB mod 1.0.34: orbe del jefe de las oleadas 5 (warden) y 7 (wither). Al empezar la oleada el cofre deja caer un punto del color del jefe encima del pincho central; el alma de cada mob de la raid que muere vuela hasta el y lo hace mas grande y brillante; muerta toda la oleada, raid/bs_sum lo hace estallar y suelta al jefe. Lo dibuja vfx.client.BossOrbFx (VfxPayload.RAIDFX, count 4; life = modo: 0 fuera, 1 caida, 2 estado, 3 alma, 4 a punto de estallar). DPB mod 1.0.42: en el modo 4 x2/y2/z2 = punto del suelo al que baja desde el pincho (land); alli estalla y sale el jefe. Ejecutor: servidor (RaidChest.tick y LivingDeathEvent). Forzar: /dpb skip wave hasta la 5 o la 7.

- `tick`: DPB mod 1.0.34: cada tick de la raid: empieza al comenzar la oleada 5/7, manda el estado cada 10 ticks y se apaga cuando el jefe ya esta invocado o se corta la raid / ejecutor: servidor (RaidChest.tick) / forzar: /dpb skip wave
- `land`: DPB mod 1.0.42: punto del suelo donde cae el orbe (10 bloques del pincho, hacia el jugador mas cercano) y marcador dke.rbland para raid/bs_sum (explosion y jefe alli) / ejecutor: servidor (tick, $rbt 1) / forzar: /dpb skip wave hasta la 5 o la 7 y matar la oleada
- `onDeath`: DPB mod 1.0.34: un mob de la raid (dke.raider) muere: su alma vuela al orbe / ejecutor: servidor (LivingDeathEvent) / forzar: matar un mob en la oleada 5 o 7

### CenterSpike

El portal de salida (sustituye al podio de vanilla, lo llama EndDragonFightMixin.spawnExitPortal): pincho de bedrock en el centro con la punta a {@link IslandLayout#SPIKE_HEIGHT} bloques sobre el portal (y80 con el portal en y64, donde queda el huevo), anillo de portal entre radio 3,5 y 6 y borde de bedrock hasta 7,5. Las funciones cuentan con esta forma: el ojo de inicio y la invocacion se colocan con "over motion_blocking" en el centro.

- `spikeRadius`: Radio del pincho a una altura h sobre el portal: ancho abajo y fino arriba (punta de 1 bloque).
- `border`: Borde de la fuente: anillo de ladrillo (flavolite de BetterEnd o ladrillo de piedra) a ras del suelo entre el borde de bedrock y el jardin, con end stone debajo y aire encima: sin escalones ni tierra a la vista.

### ChestAttacks

DPB mod 1.0.20: ataques propios del cofre de ender de la raid (dpb.island.RaidChest), solo contra jugadores (nunca contra los mobs de la raid): - LASER: el mismo laser de barrido que la torre que invoca un cristal (f1/lc_*), pero desde el cofre: se da la vuelta con la boca abierta hacia abajo, carga 1 s y el haz sube de 90 grados (abajo) hasta -10 (un poco por encima del horizonte) hacia donde estaba el jugador; dano 16 (f1/cph) en el haz y 4,5 bloques alrededor del impacto (sin fuego de bloque: no quema a los mobs). - ESPADAS: 5 espadas de luz lanzadas en parabola hacia el jugador (la primera justo a el, las demas alrededor); 10 de dano (minecraft:player_attack) al tocarlo y se quedan clavadas 5 s (Fx.STUCK). Todo lo dibuja vfx.client.ChestFx (Fx.CLASER y Fx.SWORD). Ejecutor: servidor (RaidChest.tick). DPB mod 1.0.21: el laser se llama CHEST BEAM: verde, mucho mas grueso, barre de abajo hasta casi la vertical hacia arriba (90 a -80 grados) sin cortarse fuera de la isla, y el cofre se queda quieto mientras dispara. Las espadas se llaman SPIKES: 10, una cada 2 s, mas lentas (vuelo de 2 s), dibujadas con la espada de oro del juego. Forzar: /dpbhook chest laser|spikes|eye|feye

- `laserYaw`: Giro y elevacion del laser (grados de Minecraft) para dibujar el cofre mirando por donde dispara.
- `laser`: Un tick del laser (t desde 0). false = terminado.
- `swords`: DPB mod 1.0.21: un tick de SPIKES (t desde 0): 10 espadas, una cada 2 s. false = terminado (las espadas siguen solas).
- `tick`: Vuelo, golpe y clavado de las espadas. Ejecutor: servidor (RaidChest.tick, con la raid en curso).
- `rain`: DPB mod 1.0.45: RANDOM RAIN: el cofre (estado RAIN, boca abajo) sube RAIN_RISE ticks y suelta 2 objetos por tick durante RAIN_TIME ticks alrededor del jugador mas cercano (4 de cada 10 cerca de el); cada objeto hace 2 de dano (f1/cph). Hasta 3 veces cae un totem o una manzana dorada/encantada que el
- `drop`: DPB mod 1.0.47: caen mas lentos (G_RAIN; los especiales a la mitad) y unos se dejan caer y otros salen lanzados hacia fuera / ejecutor: servidor (rain) / forzar: /dpbhook chest rain
- `tornado`: DPB mod 1.0.45: TORNADO HOLD: un tornado pequeno sale bajo el cofre y persigue por el suelo al jugador mas cercano (0,3 bloques/tick, 8 s como mucho); si lo alcanza lo sube unos 10 bloques en T_HOLD ticks (2 de dano, f1/cph) y lo suelta con caida lenta 4 s (para que la caida no haga mas dano). false
- `axe`: DPB mod 1.0.45: BUMERANXE: hacha que vuela en curva hasta donde estaba el jugador (AXE_OUT ticks) y vuelve al cofre por el otro lado. Si toca a un jugador lo engancha y lo arrastra hasta el cofre, que lo muerde (10 de dano, f1/cph) y lo escupe. DPB mod 1.0.47: lanza AXES hachas seguidas (una cada AX
- `support`: DPB mod 1.0.45: LITTLE SUPPORT: marca un circulo de radio 6 bajo el jugador mas cercano; a los 5 s cura del todo a los mobs de la raid (dke.raider) que esten dentro (orbe BURST verde en cada uno). false = terminado / ejecutor: servidor (RaidChest.attack) / forzar: /dpbhook chest support

### CrackFlares

DPB mod 1.0.15: LLAMARADAS de las grietas con Dragon Blood, solo durante la raid: cada 1,5-4 s sale una al azar: vertical, de una grieta a otra, o en arco a lo largo de la misma grieta. Dibujo: BattleFx (FLARE). La vertical y la caida prenden 4 s a quien las toque. Forzar: /dpbhook island damage 6 con la raid en marcha (/dpb skip wave).

- `Burn`: punto que quema: posicion, tick (del servidor) en que empieza y acaba, alto.
- `burn`: DPB mod 1.0.30: quema a quien este en esa columna de llamarada (la usan las grietas del Final Roar) / ejecutor: IslandBreak
- `surface`: Superficie de la sangre de dragon en esa columna; null si ya no hay o esta tapada.

### CrackFloor

DPB mod 1.0.22: SUELO INVISIBLE de las grietas para los mobs de la raid (tag dke.raider) durante Set of Fools ($p1s dke.compat >= 1): si un mob esta sobre una columna de grieta (IslandData.cracks) a la altura del suelo original o hasta 3 bloques por debajo, se queda encima de ese suelo como si lo pisara (sin caer ni recibir dano de caida). No hay bloques: el jugador cae igual. Ejecutor: servidor (tick del End, DragonPrimeBattle). Forzar: /dpbhook island damage 7 y una oleada.

### EndCrystals

DPB mod 1.0.39: cristales del End en Java (sustituye a crystals/end_crystal_tick, crystals/end_crystal_1s, crystals/regenerate, tick_1s_entities/direct_end_crystal y el marcado de tag_entities; sin los tipos de cristal del DKE, que iban con las variantes). - Cada tick: los cristales con base (ShowBottom) de la guarida llevan dke.entity/dke.ticking; en Set of Fools con $p1h 1 baja el dke.time de los cristales dke.end_crystal que no estan cargando (dke.charging), como antes. - Cada segundo: baja $dke.regen_cd; cada cristal con base tiene su marcador dke.crystal (punto de regeneracion); un marcador sin cristal cuenta dke.time y, fuera de Chaos Prison, monologo, Set of Fools y Prime ($dke.f1, $seq, $p1s, $p3) y sin $dke.regen_cd, regenera el cristal (1 % por segundo entre 5 y 14 s, seguro a los 15 s; como mucho 2 veces por marcador, dke.state). Las torres de DPB siguen regenerando con f1/regen_one, f1/a13_regen_one y compat/seq_regen_one. Ejecutor: servidor (onServerTick, solo con jugadores en el End). Forzar: romper un cristal con base fuera de esas fases.

- `regenerate`: Regenera el cristal del marcador (antes crystals/regenerate + regenerate/end_crystal_effects).

### FireTrail

Estelas cortas de fuego morado (fuego magico de Illager Invasion; fuego de almas si no esta): la ponen los laseres de Chaos Prison y los pilares de la invocacion de Prime (/dpbhook fire) y se apaga sola a los pocos ticks (cualquier fuego que quede en su sitio o se haya extendido a su lado, aunque haya cambiado de tipo).

- `put`: Fuego en pos (o justo encima si esta ocupado) durante ticks, si hay suelo firme debajo.
- `tick`: Cada tick (DragonPrimeBattle): apaga las que ya cumplieron.

### Garden

ISLA JARDIN (antes dke:isl/* en comandos). La isla central cambia con la pelea: <ul> <li>{@link Mode#GREEN}: el pasto, las flores y el glowstone se extienden desde el centro (0,5 bloques por tick) y al final vuelven camino, estanques, adornos, arboles, cristales, raices y animales.</li> <li>{@link Mode#DAMAGE}: cada oleada de la raid deja el jardin mas destrozado (nivel 1..7): manchas quemadas que crecen, zonas arrasadas a end stone, valles estrechos llenos de lava morada.</li> <li>{@link Mode#BARREN}: Chaos Prison: todo vuelve a end stone desde el centro (grietas cerradas), con un terremoto.</li> <li>{@link Mode#RESET}: limpia toda la isla (troncos, hojas, agua, adornos) y empieza un GREEN como la primera vez.</li> </ul> Puntuaciones que leen las funciones: {@code $st dke.isl} (1 mientras trabaja), {@code $gr dke.isl} (1 = verde).

- `startFast`: 1.0.2g: jardin de vuelta deprisa (muerte del dragon): sin espera y 8 veces mas rapido.
- `damage`: Deterioro de la raid: nivel 1..7 (la oleada que empieza - 1; 7 = raid superada).
- `lavaRing`: 1.0.2i: anillo junto a la fuente (radio RIM..RIM+1.8). 1.0.6: a ras del suelo (antes 1 bloque mas abajo: se veia un escalon), con lava morada desde la Chaos Prison o ladrillo de end stone antes; y el escalon hundido de fuera (RIM+1.8..RIM+3.6) se tapa con ladrillo de end stone.
- `breakRing`: 1.0.14: raid: el anillo de la fuente se rompe en trozos cada vez mayores (ruido fijo por mundo, asi lo roto sigue roto) y siempre donde llega una grieta; cada hueco queda lleno de lava morada a ras del suelo, que cae hacia las grietas. Lo que aun no se ha roto no se toca ni se rehace. Forzar: /dpbho
- `finishNow`: DPB mod 1.0.34: termina el cambio de la isla en curso en este mismo tick (sin espera ni animacion) / ejecutor: IslandService.reset / forzar: /dpb reset island
- `tick`: Llamado cada tick del servidor (seccion island, DragonPrimeBattle).
- `done`: DPB mod 1.0.34: cierre de un cambio de la isla (antes dentro de tick) / ejecutor: tick, finishNow / forzar: /dpb reset island
- `healStart`: 1.0.4: empieza a rellenar los huecos de la isla arrasada (lo llama tambien /dpbhook island heal).
- `healTick`: 1.0.4: 12 filas por tick: cada columna de la isla cuyo suelo quedo por debajo del relieve guardado del jardin (o, donde no hay relieve, como alrededor de las torres, de la media del relieve cercano) se rellena de end stone hasta esa altura. 1.0.5: ademas tapa hoyos y surcos sueltos: si el suelo esta
- `setOfFools`: Empieza Set of Fools: los animales se van en una nube y el agua se vuelve cristal azul.
- `recordRelief`: 1.0.2j: guarda la altura del suelo del jardin de cada columna (agua y caminos cuentan como suelo; pilares y escalera no se guardan). Con esto la isla arrasada se rehace con el mismo relieve del jardin pero solo de end stone.
- `relief`: 1.0.2j: altura guardada del jardin en (x, z) o Integer.MIN_VALUE.

### GardenFeatures

Elementos del jardin que se ponen al terminar el suelo: camino, estanques, farolas y bancos, arboles pequenos, cristales, raices, islotes flotantes y animales. Bloques de BetterEnd (o vanilla) segun {@link Palette}. Todo mide el suelo columna a columna y se adapta al relieve.

- `nearArrival`: Escalera de llegada.
- `blocked`: Sitio libre para poner algo: fuera de pilares, llegada, camino, estanques y del centro.
- `gardenTop`: Suelo del jardin bajo (x, z): y del bloque de suelo o MIN_VALUE.
- `pickPonds`: Elige 2 sitios llanos dentro del anillo de pilares (el mas llano de 40 intentos cada uno).
- `buildPond`: Estanque eliptico lleno hasta el borde (el agua queda a ras de la orilla), 2 de fondo en el medio y orillas en pendiente suave (1 bloque cada 2) hasta el terreno de alrededor.
- `lamp`: Farola: base de muro de piedra, poste y farol arriba.
- `trees`: Arboles pequenos y separados (los de BetterEnd son enormes): tronco de 4-6 con algo de inclinacion, copa redondeada de radio 2-3 con la madera y las hojas de la zona y, en algunas zonas, flores o lianas colgando.
- `crystals`: Grupos de cristales de colores que asoman del suelo como rocas (3-6 puntas inclinadas).
- `islets`: Islotes con pradera y cristales flotando lejos de la isla (radio 165-235), y cristales sueltos en el aire. Siempre los mismos para un mundo (semilla fija): al reiniciar se reconstruyen en el mismo sitio.
- `animals`: Fauna del jardin: solo con BetterEnd, unas pocas libelulas y polillas de seda (nada de animales del overworld).
- `fish`: Peces del End en los estanques (BetterEnd).
- `plantAt`: Plantas de las orillas y prados (usadas por Garden al poner el suelo).

### IslandBreak

DPB mod 1.0.18: THE FINAL ROAR rompe la isla poco a poco. Fracturas secas (sin Dragon Blood) que nacen en un punto al azar y corren en zigzag hacia los dos lados con ramas, arrancando trozos de suelo; cada vez mas seguidas y mas largas durante el minuto, y en la segunda mitad tambien crateres. Es dano de superficie (2-5 bloques). Las columnas rotas se guardan en {@link IslandData#broken} y {@link #restore} las rellena (muerte del dragon, derrota o cualquier cambio de la isla). DPB mod 1.0.27: ademas, unas pocas grietas grandes desde el centro hacia fuera (greatCrack) y pedazos grandes del borde que se agrietan, tiemblan 3 s (tiempo para saltar) y caen enteros al vacio inclinandose hacia fuera (edge -> vfx.client.IsleFall). Forzar: /dpb skip roar; /dpbhook island greatcrack | edgefall

- `tick`: DPB mod 1.0.27: + grietas grandes (h 120/380/640/900) y bordes que caen desde h 220 / ejecutor: FinalRoar / forzar: /dpb skip roar
- `advance`: Avanza las fracturas abiertas.
- `allowed`: 1.0.27: edge = pedazo del borde (sin limite de radio).
- `fracture`: Fractura nueva: dos brazos opuestos en zigzag con ramas cortas.
- `crater`: El suelo revienta: crater irregular y fracturas cortas alrededor.
- `bleed`: DPB mod 1.0.30: llena de sangre de dragon el fondo de esa columna de grieta / ejecutor: advance (grietas con blood) / forzar: /dpb skip roar
- `bloodFlares`: DPB mod 1.0.30: la sangre de las grietas del Final Roar salpica mucho y suelta llamaradas (verticales o en arco hacia otra sangre) que queman / ejecutor: advance (cada tick) / forzar: /dpb skip roar y esperar a que se abran grietas
- `restore`: Rellena de golpe todo lo que rompio el Final Roar. No hace nada si no hay nada roto.
- `greatCrack`: DPB mod 1.0.27: grieta grande que nace junto a la fuente y corre hacia fuera, ancha y honda, con un estallido y temblor / ejecutor: FinalRoar (h 120, 380, 640, 900) / forzar: /dpbhook island greatcrack
- `edgeAt`: Distancia del borde de la isla en el angulo a (ultima columna con suelo), o -1.
- `edgeStart`: DPB mod 1.0.27: elige un pedazo del borde (arco de 10-22 bloques, 6-14 de fondo, corte irregular) y abre su linea de corte; a los WARN ticks cae entero (fallTick -> drop) / ejecutor: FinalRoar / forzar: /dpbhook island edgefall
- `fallTick`: Bordes agrietados: retumban, sueltan polvo por la grieta, tiemblan a quien este cerca y al acabar la espera caen.
- `drop`: Quita el pedazo de golpe (se guarda para restore) y manda sus bloques visibles al cliente, que lo deja caer.

### IslandData

Estado de la isla guardado en el mundo (data/dpb_island.dat del End): la llegada, los estanques, los adornos y las grietas, para poder quitarlos (Chaos Prison) y volver a ponerlos igual (al morir el dragon).

### IslandLayout

Medidas de la isla central y utilidades de terreno compartidas por los pilares, el pincho y el jardin. Todas las alturas se buscan columna a columna (nada de rellenos a una altura fija): asi lo construido sigue el relieve.

- `isGround`: Bloques naturales del suelo de la isla (end stone y lo que pone el jardin encima).
- `isSoft`: Bloques que se atraviesan al buscar el suelo (aire, plantas, nieve, hojas sueltas).
- `groundY`: Y del bloque de suelo natural mas alto de la columna (ignora pilares, troncos y construcciones), o {@link Integer#MIN_VALUE} si la columna no tiene isla. Busca de {@code fromY} hacia abajo.
- `topSolidY`: Suelo visible: primer bloque solido bajo el cielo (el que tapa el sol), sin contar plantas ni hojas.

### IslandService

Operaciones grandes de la isla (antes /end_island del mod BEI DPB + dke:isl/reset): reiniciar la isla entera y crear el dragon con sus pilares al final de la invocacion.

- `reset`: Reinicio completo (dke:isl/reset, force/end_reset y la primera entrada al End): quita el dragon, deja el combate listo para la invocacion, pone el pincho con el portal apagado y rehace relieve, pilares enteros, llegada y jardin (Garden RESET).
- `noFight`: 1.0.4: quita los dragones y marca el combate como terminado (sin portal nuevo ni huevo): espera a las perlas.
- `summon`: Final de la invocacion (dke:si/finish): pilares rotos de YUNG con cristales y dragon nuevo del combate de vanilla.
- `portal`: Portal central: siempre en el centro a y64 (el relieve del reinicio deja el centro a esa altura).
- `placeExitPortal`: Lo llama EndDragonFightMixin en vez del podio de vanilla.

### Palette

Bloques del jardin. Con BetterEnd instalado se usa una mezcla de sus praderas (cada zona con su musgo, plantas, arbol pequeno y camino); sin BetterEnd, cada zona usa su equivalente de vanilla. Se resuelve una sola vez, cuando el registro de bloques ya esta cerrado (primer uso en el servidor).

- `Zone`: Una pradera: suelo, camino, plantas (mas comunes primero), madera y hojas de su arbol pequeno.
- `isGardenGround`: Suelo del jardin (no end stone): lo que BARREN devuelve a end stone.
- `zoneAt`: Zona de la columna: 5 sectores alrededor del centro deformados por ruido, con un borde difuminado (puntos de una y otra zona mezclados) para que las praderas se fundan entre si.

### Pillars

Los 10 pilares del End: las estructuras de YUNG's Better End Island (YUNGNICKYOUNG, LGPLv3; ficheros sin cambios en data/dpb/structure/yung) colocadas con la misma logica que su BetterSpikeFeature, pero en el anillo de radio {@link IslandLayout#PILLAR_RING}. Igual que en YUNG: <ul> <li>isla tranquila (generacion y reinicio): pilar entero {@code pillar_initial_N}, sin cristal;</li> <li>pelea (invocacion): pilar roto {@code pillar_broken_N} o con jaula {@code pillar_guarded_N} (20 %), con cristal;</li> <li>la parte de abajo {@code pillar_bottom_N} atraviesa la isla; el giro de cada pilar es fijo por semilla.</li> </ul> SpikeFeatureMixin hace que vanilla (y BetterEnd) usen estos pilares en todo el juego.

- `spikesFor`: Misma tirada que vanilla/YUNG (alturas 76..103, grosor, jaulas) en el anillo de radio 64.
- `variant`: Variante de YUNG 1..9 segun la altura del pilar.
- `crystalOffset`: Altura del cristal sobre {@link #TOP_Y} para cada variante (EndSpikeMixin de YUNG).
- `place`: Coloca un pilar. {@code calm} = pilar entero sin cristal; si no, roto/con jaula y con cristal (con {@code beamTarget} y {@code invulnerable} como pida el combate).
- `outward`: 1.0.2g: giro de los pilares rotos/con jaula: en todas las piezas de YUNG la punta rota se inclina hacia +X; se elige el giro que la deja mirando hacia fuera del centro (como si la explosion viniera de dentro).
- `fixCages`: DPB mod 1.0.43: rehace la jaula de barrotes de las torres que la tienen (pillar_guarded_N): busca barrotes alrededor del cristal, los quita todos y vuelve a poner los de la plantilla con el mismo giro (outward) y con sus conexiones bien calculadas. Arregla barrotes sueltos, flotando o mal girados tr
- `placeAll`: Pone los 10 pilares (tras {@link #clearAll}).
- `wreckPlan`: DPB mod 1.0.27: torres que revientan una a una en los ticks "at" (desde ahora) con el tipo "kinds", en el orden de la tirada "seed": el cliente saca el mismo orden (Collections.shuffle con Random(seed)) para enfocar cada torre en su plano. Ejecutor: servidor (DeathBroadcast al morir el dragon) / for
- `wreckAll`: DPB mod 1.0.18: explosion en el aire sobre el centro (al morir el dragon): onda y destello, y a los 6 ticks las torres revientan hacia fuera, una por tick en orden al azar / ejecutor: servidor / forzar: /dpbhook island wreck
- `wreckRush`: DPB mod 1.0.28: las torres que quedan en la cola revientan una por tick (al saltar la muerte) / ejecutor: servidor (DeathBroadcast.skip) / forzar: saltar la cinematica de muerte
- `wreckTick`: Llamado cada tick (Garden.tick): revienta la siguiente torre de la cola.
- `Part`: Parte de la torre que se mueve como un bloque: desde yLo hasta yHi (relativos al suelo), girada hacia fuera.
- `wreck`: DPB mod 1.0.18: una torre revienta por una explosion que viene del centro. kind 0: se inclina hacia fuera como la torre de Pisa y pierde la punta; 1: se parte y la parte de arriba queda tirada en el suelo hacia fuera; 2: queda un munon y el resto sale en pedazos. En todas, trozos que se quedan flota
- `place`: Coloca una parte girada: para cada hueco de destino se busca de donde viene (giro inverso), asi no quedan agujeros. Coordenadas locales: a = hacia fuera, y = sobre el suelo, b = de lado. Solo pone bloques en aire o plantas.
- `clearWreck`: 1.0.18: quita los bloques que dejaron las torres destrozadas (los guardados) antes de poner pilares nuevos.
- `isPillarJunk`: Material de pilares (los de YUNG, vanilla y versiones anteriores de DPB).
- `clearAll`: Quita los pilares del anillo actual (y, con {@code oldRings}, los de vanilla a radio 42 y BEI DPB a 54) y sus cristales: por encima del suelo queda aire y dentro de la isla vuelve el end stone.

### ProjectileSweep

DPB mod 1.0.2h: quita los proyectiles que se quedan quietos en el aire (bolas de fuego, del dragon, calaveras, balas de shulker, proyectiles lanzados): si un proyectil con mas de 10 s de vida no se ha movido nada en 5 s, desaparece con un poco de humo. Las flechas no se tocan (clavadas tambien estan quietas). Cada segundo, solo en el End.

### RaidChest

DPB mod 1.0.13: cofre de ender de la raid de Set of Fools. Vuela como un hada por toda la isla (curvas, paradas cortas, sube y baja con el terreno y rodea torres y pincho) mientras la raid esta en curso ($rd dke.raid 1). Al empezar cada oleada frena y abre la tapa hasta que sale el ultimo mob de la cola ($rq): las chispas de invocacion nacen dentro (raid/so_go). Con la raid superada ($rd 2) tiembla y se rompe. Es un item_display vacio (no se le puede golpear) con el tag dke.rchest; lo dibuja dpb.vfx.client.ChestFairy. Ejecutor: servidor (DragonPrimeBattle). Forzar: /function dke:force/wave_skip (siguiente oleada) y /function dke:force/raid_skip (muerte del cofre) DPB mod 1.0.20: tambien invoca al warden y al wither ($rbs dke.raid, raid/bs_sum) y ataca cada 10 s (contados solo mientras no invoca ni ataca): EYE DASH y FURIOUS EYE DASH (dke:rc/eye, antes de Prime), LASER y ESPADAS (dpb.island.ChestAttacks). Sigue volando mientras invoca y ataca. Forzar un ataque: /dpbhook chest eye|feye|laser|swords

- `onJoin`: Uno guardado con el mundo (se cerro a mitad de la raid) no vuelve: se crea otro.
- `start`: DPB mod 1.0.20: empieza un ataque (which 0 = al azar, sin repetir el anterior; el eye dash no si ya hay uno en marcha). Ejecutor: servidor. Forzar: /dpbhook chest eye|feye|laser|swords
- `attack`: DPB mod 1.0.20: un tick del ataque en curso; al acabar cierra la tapa y vuelve a contar 10 s. Ejecutor: servidor.
- `eyeBusy`: DPB mod 1.0.21: el EYE SPIN DASH sigue siendo ataque del cofre hasta que alguna rueda (dke.edh.w) empieza a moverse (estado dke.edh 4 carrera o mas) o ya no queda ojo ni rueda; tope de 30 s. Ejecutor: servidor (attack).
- `force`: DPB mod 1.0.21: /dpbhook chest <ataque> (spikes; swords tambien vale).
- `pick`: Nuevo destino al azar en la isla, con camino despejado (sin torres ni pincho por medio).
- `hitStart`: DPB mod 1.0.42: aparece el orbe dorado (OrbFx STAR) en un punto al azar de la isla, a 14-40 bloques del centro / ejecutor: servidor (tick, al empezar el descanso) / forzar: /dpb skip wave hasta acabar la 3 o la 5
- `hitTick`: DPB mod 1.0.42: carga el orbe y vuela en arco hasta el cofre; true = le acaba de dar (golpe pequeno: sale hacia arriba y cae con fisica, fall) / ejecutor: servidor (tick) / forzar: /dpb skip wave hasta acabar la 3 o la 5
- `fall`: DPB mod 1.0.34: caida con gravedad hasta el suelo (rebota un poco) durante el descanso / ejecutor: servidor (tick) / forzar: /dpb skip wave DPB mod 1.0.42: rebota mas (0.45) tras el golpe del orbe
- `die`: DPB mod 1.0.47: FINAL DE LA RAID (wither muerto, $rd 2): de las grietas de Dragon Blood salen a la vez llamaradas largas hacia el centro (y una del propio cofre) que llegan en FIN_GO ticks y forman el ojo de ender (finale: $rfx dke.raid 2 -> p1s/s1 llama a p1s/to_s2: outro de la raid y ojo). El cofr
- `eye`: DPB mod 1.0.47: el ojo de ender del centro (donde lo pone p1s/eye_at).
- `flares`: DPB mod 1.0.47: llamaradas del final: una por cada tramo de grieta (FIN_FLARES sectores alrededor del centro) y la del cofre; ent 1 en el paquete = llamarada larga que converge (BattleFx: sin charco, cola larga) / ejecutor: servidor (die)
- `finale`: DPB mod 1.0.47: las llamaradas llegan al centro: estallido y aviso a las funciones ($rfx 2: outro y ojo, p1s/s1) / ejecutor: servidor (die) / forzar: /dpb skip raid
- `shatter`: DPB mod 1.0.47: el cofre se rompe en el suelo: estado BREAK (ChestFairy: pedazos del modelo) y trozos de obsidiana (DebrisPayload) / ejecutor: servidor (die)

### Relics

DPB mod 1.0.42: reliquias de la raid (item_display dke.rbr: fragmento de eco del warden dke.rbrw y estrella del wither dke.rbrt, las crea raid/bs_relic). Antes subian con raid/bs_rtick, que solo corria dentro del tick de la raid o de la etapa 2 de Set of Fools (a veces se quedaban quietas); ahora suben aqui cada tick: 30 bloques en 160 ticks (frenando) y luego flotan. Cada 40 ticks les manda el aura (vfx.Orbs): fragmento = BUBBLE cian (orbe 6 de "orb recurso"), estrella = VORTEX morado (orbe 13 de "orb recurso 2"). Las que ya usa la intro de Chaos Prison (dke.p1orb) no se mueven, pero siguen con aura. Ejecutor: servidor (DragonPrimeBattle, tick del End). Forzar: execute at @p summon marker run function dke:raid/bs_relic {it:"minecraft:echo_shard",c:4235519,s:3.5,k:"w"}

### TempBlocks

DPB mod 1.0.6: bloques temporales de los ataques (magma de las ruedas de EYE DASH, lava de los discos/shurikens de FURIOUS DISK). Antes las funciones guardaban el bloque con clone en y=2 y un marcador lo devolvia; si el marcador moria (fin del ataque, reset) el magma se quedaba para siempre. Aqui el mod recuerda el bloque original y lo devuelve a su tiempo (15 s) o al momento con {@link #restoreAll} (reset de la isla, /dpb reset, force/end_reset, fin de la pelea). Uso desde las funciones: /dpbhook tempblock <pos> <bloque> <ticks>, /dpbhook tempblock clear.

- `put`: Pone b en pos durante ticks; si ya hay uno temporal ahi solo renueva el tiempo.
- `restoreAll`: Devuelve ya todos los bloques originales.

### Terrain

Relieve de la isla central en el reinicio. Primero se mide el suelo natural de cada columna ({@link #survey}); luego {@link #plan} calcula la altura buscada y {@link #apply} la construye columna a columna (repartido en ticks por Garden): <ul> <li>centro (hasta radio 16) siempre en y{@value IslandLayout#CENTER_Y};</li> <li>junto a cada pilar, suelo en y{@value Pillars#TOP_Y} para que la base de YUNG quede a ras;</li> <li>resto: el relieve natural suavizado (media de un cuadrado de 25x25), que se va mezclando con el centro.</li> </ul> La silueta de la isla no cambia: solo se tocan columnas que ya tienen suelo (y los huecos del centro).

### TowerBloom

Chaos Prison, el dragon se libera (dke:compat/phase_free -> /dpbhook island bloom): las torres de obsidiana se corrompen, una por tick: vetas de obsidiana llorosa por toda la superficie, intrusiones y puntas del cristal de colores de BetterEnd (aurora; amatista sin BetterEnd) que salen de la torre, y un campo de cristales como rocas alrededor de la base (como los del jardin). {@link Pillars#clearAll} lo quita con los pilares.

- `isBloom`: Bloques que pone la corrupcion (para limpiarlos con los pilares).
- `tick`: Cada tick (DragonPrimeBattle): una torre.
- `veinsAndSurface`: Vetas de obsidiana llorosa (ruido en franjas finas) en cada bloque de la torre que da al aire; devuelve esa superficie.
- `intrusions`: Intrusiones de cristal a ras de la torre y puntas que salen de ella hacia fuera y algo hacia arriba.
- `field`: Campo de cristales como rocas alrededor de la base (radio 8-22), con esquirlas sueltas.
- `onIsland`: Fuera del portal central y de la escalera de llegada.
- `ground`: Suelo de la isla bajo (x,z) cerca de la base de la torre, o MIN_VALUE si no hay o esta lejos de esa altura.

### TowerFx

DPB mod 1.0.35: VFX y disparos de las torres de Chaos Prison. Lo dibuja vfx.client.TowerFx (VfxPayload.TOWERFX, count = efecto: 0 torre rota, 1 torre que se regenera, 2 carga de ataque, 3 ojo, 4 flecha nueva, 5 flecha que acierta, 6 llave de la jaula). - Torre rota: al romper un cristal del End, llamaradas 2D en la torre durante 15 s. - Regeneracion: las torres marcadas con dke.f1next (f1/next_pick) son las proximas en regenerarse (f1/p2); el progreso es $p2 dke.f1 / 400 y se manda cada 10 ticks. - Flechas de las torres: proyectiles del servidor que atraviesan bloques (/dpbhook tower shot); el cliente las simula igual. Ejecutor: servidor (onServerTick, EntityLeaveLevelEvent y /dpbhook tower). Forzar: /dpbhook tower broken|charge|regen|shot|eye.

- `tick`: DPB mod 1.0.35: cada tick: mueve las flechas y manda el estado de las torres que se regeneran / ejecutor: servidor (DragonPrimeBattle.onServerTick) / forzar: /dpbhook tower regen y /dpbhook tower shot
- `onLeave`: DPB mod 1.0.35: un cristal del End muere (no al quitarlo con discard) con un dragon en el End: llamaradas en su torre 15 s / ejecutor: servidor (EntityLeaveLevelEvent) / forzar: romper un cristal en la pelea, o /dpbhook tower broken
- `eye`: DPB mod 1.0.35: ojo de ender disparado por una torre (crystals/launcher/fire): el cliente lo dibuja girando, con aura y chispas mientras exista la entidad (su item_display va vacio) / ejecutor: servidor / forzar: /dpb attack cp/t3
- `key`: DPB mod 1.0.35: llave de la jaula (p1s/pk_spawn; kind 0 trial key naranja, 1 ominosa celeste): el cliente la dibuja girando, flotando y con brillo mientras exista su item_display vacio / ejecutor: servidor / forzar: entrar en la Chaos Prison
- `shot`: DPB mod 1.0.35: flecha de torre que atraviesa bloques: sale de pos hacia dir a speed bloques/tick, con gravedad grav y dano de flecha vanilla (techo de speed*dmg). Ejecutor: /dpbhook tower shot (funciones f1/hc_arrow, tb_arrow, x6t_drop2). Forzar: execute at @p rotated ~ 0 positioned ^ ^1 ^4 run dpb
- `aim`: DPB mod 1.0.51: punteria de las flechas: si hay un jugador a menos de 40 grados de dir (y a 2-120 bloques), sube o baja la flecha lo justo para que la gravedad y el rozamiento (0,99) la lleven a la altura de su pecho a esa distancia; el giro horizontal no se toca (los abanicos siguen abiertos). Ejec
- `skull`: DPB mod 1.0.51: calavera wither propia (sustituye a la vanilla de f1/sk_*, shoot_skull_*): sale de pos hacia dir a speed bloques/tick en linea recta, atraviesa bloques y vive 100 ticks; al tocar a un jugador hace lo de f1/sk_boom (8 de dano wither_skull del dragon, Wither II 10 s y 5 de explosion a 
- `clearShots`: Quita todas las flechas (f1/off, tb_end).

## dpb.mixin

### BetterEndOptionsMixin

Compatibilidad con BetterEnd (si esta instalado): la isla central es de DPB. Sin pilares, portal, spawn ni plataforma de obsidiana de BetterEnd, y altura de los pilares la de su definicion (no la guardada por BetterEnd).

### BlazeNoSmokeMixin

3.1.0: los blazes ya no sueltan el humo vanilla (LARGE_SMOKE de Blaze.aiStep en el cliente)

### BucketItemMixin

El agua o lava que vacia un jugador en la isla tambien desaparece al minuto (ArenaGuard).

### DisplayAccess

Para suavizar los item_display de las funciones que se mueven con tp cada tick (DragonPrimeBattle.onJoin).

### DragonHoldingPatternMixin

IA DEL DRAGON: la vuelta de espera la decide DragonBrain cuando la pelea de DPB controla al dragon.

### DragonLandingApproachMixin

IA DEL DRAGON: aproximacion para posarse en planeo hasta la punta del pincho (sin el tp al centro).

### EndDragonFightAccess

Acceso al estado privado del combate de vanilla (lo usa dpb.island.IslandService).

### EndDragonFightMixin

ISLA: el portal de salida es el pincho central de Dragon Prime Battle (dpb.island.CenterSpike), no el podio vanilla. BARRA: la barra vanilla del dragon nace con el nombre en la fuente invisible dke:blank (antes salia un "Ender Dragon" suelto hasta que las funciones le ponian nombre al dragon); la barra visible es dke:phase de las funciones.

### EndPortalBlockMixin

ISLA: al entrar al End se llega a la plataforma con puente (dpb.island.ArrivalPlatform) y no a la de obsidiana.

### SpikeFeatureMixin

ISLA: pilares de YUNG a radio 64 en todo el juego. Al generar el mundo, enteros y sin cristal; cuando el combate los vuelve a poner (reaparicion), rotos con cristal. Prioridad alta: va antes que el SpikeFeatureMixin de BetterEnd.

### WitherBossMixin

Los withers de la pelea (cualquier tag dke.*: raid, intro de Set of Fools) no muestran barra de jefe ni su nombre: nunca se anade a nadie a su barra. Va en startSeenByPlayer porque estos withers tienen NoAI y su IA no corre.

## dpb.mixin.client

### CameraAccess

DPB mod 1.0.2: mover la camara a mano (camara cinematografica de la invocacion, dpb.vfx.client.Cinema).

### CameraSetupMixin

DPB mod 1.0.2c: NeoForge lanza ComputeCameraAngles al principio de Camera.setup, antes de que vanilla ponga la camara en los ojos del jugador: la posicion de la camara cinematografica (Cinema) se aplica aqui, al final de setup.

### DragonRaysAccess

DPB mod 1.0.44: acceso a los rayos vanilla de la muerte del dragon (EnderDragonRenderer.renderRays, privado) / ejecutor: cliente (DragonSkins, muerte de Chaos Prison) / forzar: /dpbhook cpdeath start.

### DragonRendererMixin

Modelo y textura del dragon segun la fase (DragonSkins), sin ETF/EMF.

### EntityRenderDispatcherMixin

DPB mod 1.0.16: no dibuja la carga ignea de los proyectiles que son un atomo (dpb.vfx.Atoms).

### HurtingProjectileMixin

DPB mod 1.0.16: los proyectiles atomo no sueltan humo ni aliento de dragon (dpb.vfx.Atoms).

### LoopMusicMixin

Los temas en bucle de las funciones (playsound dke:music.*) los toca MusicLoops como bucle continuo.

### SoundChannelsMixin

Mas canales de streaming (vanilla: 8 como mucho). La musica de la pelea encadena pistas largas, intros y fundidos que se solapan; al llenarse los 8 canales el juego no arrancaba la pista nueva (cortes y bucles que no volvian a sonar).

### StopMusicMixin

DPB mod 1.0.14: MusicLoops se entera de cada stopsound (parar y relanzar un tema en el mismo tick ya no lo deja mudo).

### WaterColorMixin

El agua del End (estanques del jardin) es morada.

## dpb.qte

### EnderBladeQte

DPB mod 1.0.70: logica del QTE de ENDER BLADE en Java (antes ebl/q_tick, q_click, q_engage, q_wtime, q_wt, q_w_ok, q_w_retry, q_chk, q_s_ok, q_t_ok y las llamadas a /dpbqte de x_sq y x_q). Las funciones siguen haciendo la coreografia (hacha, espadas, golpes, castigo q_pen, limpieza q_done/q_rm) y el enlace jugador-hacha sigue en dke.ebqi y los tags dke.ebq.*. <pre> hacha clavada (dke.ebq, ebl/axe_s -> /dpbhook ebq axe): parpadea (ebl/q_axe), vive 140 ticks sin usar / 600 en uso clic derecho en su interaccion (dke.ebq.int) -> engage: 80 ticks para sacarla; QTE MASH W 12 en 60 ticks (freeze); fallo = reintento a los 3 ticks; se acaba el tiempo = ebl/q_pen; acierto = ebl/x_start (hacha voladora dke.ebx) tajo sorpresa (ebl/x_sq -> /dpbhook ebq slash): PRESS clic izquierdo 10 ticks -> tag dke.ebq.b (bloquea el tajo) lanzar el hacha (ebl/x_q -> /dpbhook ebq throw, solo con dke.ebq.b): PRESS clic izquierdo 10 ticks -> ebl/x_throw sin hacha (dke.ebqx) con su id -> ebl/q_done; $qte dke.compat 0 = sin QTE (aciertos automaticos donde los habia) </pre> Para cambiar los QTE: las recetas estan en mashSpec / slashSpec / throwSpec (QteSpec). Ejecutor: servidor (DragonPrimeBattle.onServerTick, onInteract y /dpbhook ebq). Forzar: /dpb attack ender

- `mashSpec`: DPB mod 1.0.70: QTE para sacar el hacha / ejecutor: engage y reintento / forzar: /dpb attack ender + clic derecho al hacha
- `slashSpec`: DPB mod 1.0.70: QTE del tajo sorpresa / ejecutor: slash / forzar: /dpb attack ender
- `throwSpec`: DPB mod 1.0.70: QTE para lanzar el hacha / ejecutor: throwAxe / forzar: /dpb attack ender
- `axe`: DPB mod 1.0.70: apunta una hacha clavada nueva / ejecutor: ebl/axe_s (/dpbhook ebq axe, como el hacha) / forzar: /dpb attack ender
- `slash`: DPB mod 1.0.70: tajo sorpresa: QTE a los jugadores enlazados con esta hacha voladora / ejecutor: ebl/x_sq (/dpbhook ebq slash, como el hacha dke.ebx) / forzar: /dpb attack ender
- `throwAxe`: DPB mod 1.0.70: QTE de lanzar a los jugadores enlazados que bloquearon / ejecutor: ebl/x_q (/dpbhook ebq throw, como el hacha dke.ebx) / forzar: /dpb attack ender
- `onInteract`: DPB mod 1.0.70: clic derecho a la interaccion de un hacha clavada = empieza el duelo / ejecutor: NeoForge (EntityInteract) / forzar: /dpb attack ender + clic derecho al hacha
- `tick`: DPB mod 1.0.70: cada tick: hachas clavadas, ventanas, reintentos y duelos sin hacha / ejecutor: DragonPrimeBattle.onServerTick / forzar: /dpb attack ender
- `engage`: DPB mod 1.0.70: empieza el duelo con un hacha (antes ebl/q_engage) / ejecutor: onInteract / forzar: clic derecho al hacha
- `pulled`: DPB mod 1.0.70: hacha sacada: ebl/x_start como el hacha clavada (antes ebl/q_w_ok) / ejecutor: mashSpec / forzar: acertar el QTE
- `retry`: DPB mod 1.0.70: QTE fallado: otro a los 3 ticks (antes ebl/q_w_retry) / ejecutor: mashSpec / forzar: fallar el QTE
- `thrown`: DPB mod 1.0.70: lanza las hachas voladoras de este jugador (antes ebl/q_t_ok) / ejecutor: throwSpec / forzar: acertar el QTE
- `fn`: ejecuta una funcion como 'as' en la posicion de 'at'

### Qte

DPB mod 1.0.31: QTE propio del mod (sustituye a qte_engine). El servidor lleva una sesion por jugador y decide el resultado; el cliente solo manda teclas (QteKeyPayload) y dibuja el estado (QtePayload -> vfx.client.QteHud). <pre> Tipos: press pulsar una de las teclas antes de que se acabe el tiempo mash pulsar target veces (con 2+ teclas, alternandolas en orden) hold mantener target ticks (al soltar el progreso baja 1 por tick) sequence pulsar las teclas en orden; otra tecla de la lista = fallo choice se elige al azar una de las teclas; esa = exito, otra de la lista = fallo Teclas: w a s d space shift mouse.left mouse.right (segun los controles del jugador) Opciones: freeze (no se mueve ni salta), protect (sin dano, salvo /kill), hard (tiempo x0,85 en dificil), strict (press/mash: tecla de otro QTE de la lista = fallo) Marcadores: dke.qte = progreso 0-100 mientras dura (-1 sin QTE); dke.qtr = ultimo resultado (1 exito, 2 fallo) </pre> Las funciones de exito/fallo se ejecutan como el jugador, en su posicion y su dimension (dke:none = nada). DPB mod 1.0.70: desde Java se usa QteSpec (acciones de Java, titulo, texto, color, cadenas, cancelacion); /dpbqte es una envoltura de QteSpec con funciones del jar. Ejecutor: servidor (DragonPrimeBattle.onServerTick, /dpbqte). Forzar: /dpbqte play @s mash w 60 12 dke:none dke:none

- `key`: DPB mod 1.0.31: indice de una tecla por su nombre (con alias) o -1 / ejecutor: /dpbqte / forzar: -
- `start`: DPB mod 1.0.31: empieza el QTE de un jugador con funciones del jar / ejecutor: /dpbqte play / forzar: /dpbqte play @s press mouse.left 10 0 dke:none dke:none
- `start`: DPB mod 1.0.70: empieza (o reemplaza sin resultado) el QTE de un jugador desde una receta / ejecutor: QteSpec.play / forzar: /dpbqte play
- `active`: DPB mod 1.0.70: si el jugador tiene un QTE en curso / ejecutor: codigo Java / forzar: /dpbqte play
- `stop`: DPB mod 1.0.31: corta el QTE de un jugador; runFail = ejecuta su funcion de fallo / ejecutor: /dpbqte stop / forzar: /dpbqte stop @s
- `protects`: DPB mod 1.0.31: si el jugador esta protegido por su QTE (opcion protect) / ejecutor: DragonPrimeBattle.onDamage / forzar: QTE con protect
- `input`: DPB mod 1.0.31: tecla del cliente: aplica la regla del tipo / ejecutor: servidor (QteKeyPayload) / forzar: pulsar durante un QTE
- `tick`: DPB mod 1.0.31: cada tick: tiempo, HOLD, progreso y paquete al cliente; jugador desconectado = se borra / ejecutor: servidor (DragonPrimeBattle.onServerTick) / forzar: /dpbqte play
- `finish`: DPB mod 1.0.70: acaba el QTE: con cadena, al acertar pasa al siguiente; el ok de la cabeza solo al acabar el ultimo, el fail en cuanto falla uno (cada eslabon puede tener ademas los suyos) / ejecutor: Qte.input/tick / forzar: QteSpec.then

### QteCommand

DPB mod 1.0.31: /dpbqte (QTE propio, ver Qte para tipos, teclas y opciones). <pre> /dpbqte play &lt;jugadores&gt; &lt;tipo&gt; &lt;teclas&gt; &lt;ticks&gt; &lt;objetivo&gt; &lt;funcion_exito&gt; &lt;funcion_fallo&gt; [opciones] teclas: una ("w", mouse.left) o varias entre comillas o con + ("w,a,s,d" / w+a+s+d) objetivo: pulsaciones (mash) o ticks (hold); 0 = por defecto (10 / 40); en los demas tipos no se usa funciones: id de funcion o dke:none; opciones: freeze protect hard strict (separadas por espacios o comas) /dpbqte stop &lt;jugadores&gt; [fail] corta el QTE (con fail ejecuta la funcion de fallo) /dpbqte demo &lt;jugadores&gt; DPB mod 1.0.70: cadena de ejemplo hecha con QteSpec (secuencia, mash, hold) </pre> Ejecutor: funciones del mod. Forzar: /dpbqte play @s sequence w+a+s+d 80 0 dke:none dke:none freeze

- `register`: DPB mod 1.0.31: registra /dpbqte / ejecutor: DragonPrimeBattle.onCommands / forzar: /dpbqte
- `demo`: DPB mod 1.0.70: ejemplo de QteSpec: secuencia -> mash -> hold con titulos, textos y colores propios; dice el resultado en el chat del jugador / ejecutor: /dpbqte demo / forzar: /dpbqte demo @s

### QteKeyPayload

DPB mod 1.0.31: cliente -> servidor: teclas del QTE. down = mascara de Qte.KEYS pulsadas ahora; pressed = indice de la tecla que se acaba de pulsar (-1 si solo cambio la mascara). Solo se manda con un QTE en curso; el servidor decide el resultado. Forzar: pulsar teclas durante /dpbqte play.

### QtePayload

DPB mod 1.0.31: servidor -> cliente: estado del QTE de este jugador, cada tick mientras dura y una vez al acabar (lo dibuja vfx.client.QteHud). state: 0 nada, 1 en curso, 2 superado, 3 fallado. keys = indices de Qte.KEYS en orden; step = tecla actual (SEQUENCE) o correcta (CHOICE); prog/target = progreso (MASH pulsaciones, HOLD ticks); left/total = ticks. DPB mod 1.0.70: + title / hint ("" = por defecto / nada) y color (-1 = por defecto) de QteSpec. Forzar: /dpbqte play @s mash w 60 12 dke:none dke:none

### QteSpec

DPB mod 1.0.70: receta de un QTE para codigo Java (sin funciones del jar de por medio). Se crea con una fabrica, se ajusta encadenando y se lanza con {@link #play}. Ejemplos: <pre> QteSpec.mash(12, 60, "w").freeze().title("¡SACA EL HACHA!").ok(p -> ...).fail(p -> ...).play(player); QteSpec.press(10, "mouse.left").hint("Bloquea la espada").color(0xFF4A4A).ok(p -> p.addTag("x")).play(player); QteSpec.sequence(50, "w", "a", "s", "d").then(QteSpec.hold(30, 60, "space")).ok(p -> ...).play(player); // cadena </pre> Fabricas: press(ticks, teclas) / mash(pulsaciones, ticks, teclas) / hold(ticks_mantener, ticks, teclas) / sequence(ticks, teclas) / choice(ticks, teclas). Teclas: nombres de Qte.KEYS (y sus alias). Ajustes: freeze, protect, strict, hard (tiempo x0,85 en dificil), title (titulo del HUD), hint (texto bajo la barra), color (color del titulo y del borde de las teclas, 0xRRGGBB), ok / fail (al acertar / fallar), onTick (cada tick con el progreso 0-100), cancelIf (si se cumple, se corta sin resultado), then (QTE siguiente al acertar; el ok de la cadena se ejecuta al acabar el ultimo, el fail en cuanto falle cualquiera), fn (funciones del jar como ok / fail). Ejecutor: codigo Java del servidor (y /dpbqte play por debajo). Forzar: /dpbqte play @s mash w 60 12 dke:none dke:none

- `press`: DPB mod 1.0.70: fabricas de cada tipo / ejecutor: codigo Java / forzar: ver ejemplos de la cabecera
- `raw`: DPB mod 1.0.70: receta con indices de tecla ya resueltos (la usa /dpbqte) / ejecutor: QteCommand / forzar: /dpbqte play
- `then`: DPB mod 1.0.70: encadena otro QTE al acertar este (se puede repetir: a.then(b).then(c)) / ejecutor: codigo Java / forzar: -
- `fn`: DPB mod 1.0.70: funciones del jar como resultado (dke:none o null = nada) / ejecutor: codigo Java, /dpbqte / forzar: /dpbqte play
- `play`: DPB mod 1.0.70: lanza el QTE (reemplaza sin resultado el que tuviera el jugador) / ejecutor: codigo Java / forzar: -
- `run`: DPB mod 1.0.70: accion que ejecuta una funcion del jar como el jugador, en su posicion / ejecutor: QteSpec.fn / forzar: -

## dpb.vfx

### Atoms

DPB mod 1.0.16: proyectiles del dragon que el cliente dibuja como un atomo (Fx.ATOM): ids de entidad. Sus mixins ocultan el modelo de la carga ignea (EntityRenderDispatcherMixin) y su estela de particulas (HurtingProjectileMixin).

### CineSkip

DPB mod 1.0.28: salto de cinematicas con clic izquierdo + derecho. El servidor mira cual hay en curso y se lo dice a los clientes del End (VfxPayload.CINESKIP, count = estado: 0 ninguna, 1 invocacion, 2 intro de Chaos Prison, 3 monologo, 4 intro tras el monologo, 5 muerte); el cliente (vfx.client.CineSkip) pinta el raton con "SKIP" y, al mantener los dos clics, manda SkipPayload. Cualquier jugador del End puede saltarla. Al saltar se manda count -1: el cliente apaga camara y VFX. Ejecutor: servidor (tick del End). Forzar: durante una cinematica, mantener los dos clics.

- `state`: Cinematica en curso (0 = ninguna).
- `tick`: DPB mod 1.0.28: avisa a los clientes del End de la cinematica en curso (al cambiar y cada segundo mientras dura, por si alguien entra tarde) / ejecutor: servidor (DragonPrimeBattle.onServerTick) / forzar: empezar una cinematica
- `request`: DPB mod 1.0.28: un jugador pidio saltar: se salta la cinematica en curso hasta su estado final / ejecutor: servidor (SkipPayload) / forzar: mantener los dos clics en una cinematica

### DeathBroadcast

DPB mod 1.0.2h: cuando el dragon empieza a morir (dragonDeathTime 1) todos los jugadores del End ven la misma muerte cinematografica (paquete DEATHCINE, aunque esten lejos) y se colocan repartidos en un anillo a 25 bloques de la fuente central, mirando al centro (antes podian quedar todos encima de la fuente).

- `dying`: DPB mod 1.0.28: esta en curso la camara de muerte (hasta que todos pasan al suelo) / ejecutor: servidor (CineSkip) / forzar: matar al dragon
- `skip`: DPB mod 1.0.28: se salta la camara de muerte: el dragon acaba de morir ya, las torres que falten revientan seguidas, los jugadores pasan al suelo y la lluvia de experiencia empieza enseguida / ejecutor: servidor (CineSkip) / forzar: mantener los dos clics durante la muerte
- `guard`: 1.0.6: tras la muerte, si un jugador se acerca a la fuente (radio 10) o cae hacia el portal, se le saca a 30 bloques en su lado, sobre suelo firme. Asi nadie cae al portal (creditos) al acabar la pelea.
- `rain`: 1.0.2i: 5 orbes por tick desde el cielo (y 150) repartidos por toda la isla (radio 75), hasta 500 niveles en total.
- `spread`: 1.0.2h: reparte a los jugadores (no espectadores) en un anillo de 25 bloques alrededor de (0, 0), en el suelo.
- `toGround`: DPB mod 1.0.18: con la pantalla en blanco cada jugador pasa a un sitio firme a 40 bloques de la fuente, tumbado mirando al cielo; ahi se queda hasta que se va el blanco (hold) / ejecutor: servidor / forzar: matar al dragon
- `safeSpot`: 1.0.5: primer sitio con suelo firme y 2 de aire encima a "r" bloques del centro, probando angulos alrededor de "a".
- `hold`: 1.0.3: mientras dura la muerte cada jugador queda clavado en su sitio del anillo de 25 bloques (si se mueve, cae o le empujan, vuelve al instante; puede mirar alrededor); asi al irse la pantalla blanca nadie esta cerca del portal. Un jugador que llegue tarde se pone en el anillo por su lado.

### DebrisPayload

DPB mod 1.0.18: trozos de bloque que salen volando, solo visuales (IslandBreak, Pillars -> vfx.client.Debris).

### DragonAura

Aura del dragon de la pelea: rosa claro cuando se libera en Chaos Prison, mas grande y con estela en Prime / Final Roar. El servidor la renueva cada 5 ticks (vida 10); {@link #boost} la intensifica un momento (embestidas, picados fuertes).

- `boost`: Destello del aura durante "ticks" ticks.

### Fx

DPB mod 1.0.16: efectos de combate (VfxPayload.BATTLEFX; los dibuja vfx.client.BattleFx). Desde las funciones: /dpbvfx fx <nombre> <desde> <hasta> <color> <tamano> <vida>; con "execute as <entidad>" los de ENTITY la siguen.

### IsleFallPayload

DPB mod 1.0.27: pedazo del borde de la isla que se suelta en el Final Roar (IslandBreak.edge -> vfx.client.IsleFall). Solo visual: los bloques ya se quitaron en el servidor. pivot = bisagra (lado de dentro, abajo); (ox, oz) = hacia fuera; rel[i] = posicion del bloque respecto a la bisagra empaquetada ((dx+128)<<16 | (dy+128)<<8 | (dz+128)); state[i] = id del estado. Forzar: /dpbhook island edgefall

### Orbs

DPB mod 1.0.42: lado del servidor de los orbes (VfxPayload.ORBFX, los dibuja vfx.client.OrbFx). Ejecutor: servidor (RaidChest, island.Relics, /dpbvfx orb). Forzar: /dpbvfx orb <clave> <estilo> <pos> <color> <tamano> <vida> <intensidad>.

- `send`: DPB mod 1.0.42: crea o mueve el orbe "key" (follow != null: lo sigue, a pos.y - su y de altura); life < 0 = hasta apagarlo / ejecutor: servidor
- `off`: DPB mod 1.0.42: apaga el orbe "key" (se desvanece en 10 ticks) / ejecutor: servidor

### RoutePayload

DPB mod 1.0.17: rutas del DEATHSTRIKE (dpb.ai.dragon.DeathRoutes -> vfx.client.DeathVfx). kind 0 = marca completa del laser id (0 rojo, 1 negro) con un punto por bloque; 1 = haz desde top hasta el punto progress de su ruta; 2 = quitar todo.

### ShapePayload

DPB mod 1.0.24: figura de VFX de un golpe (/dpbvfx shape -> vfx.client.AttackFx.shape): muchos puntos con el mismo estilo, color y tamano en un solo paquete. data = 8 floats por punto (x y z absolutos, dx dy dz, velocidad, cantidad), como "particle".

### SkipPayload

DPB mod 1.0.28: cliente -> servidor: el jugador mantuvo los dos clics para saltar la cinematica en curso (lo atiende CineSkip). Forzar: durante una cinematica, mantener clic izquierdo + derecho.

### SpinTracker

Aros de /dpbvfx spin. Los marcadores de las funciones (centro de los discos, ruedas del eye dash) no llegan al cliente, asi que el servidor manda cada tick la posicion y el giro de cada entidad seguida mientras le quede vida.

- `grow`: DPB mod 1.0.20: tamano de la rueda segun su estado (dke.edh 1 formandose, 2 cargando 96 ticks; luego entera): crece mientras le llegan los orbes de colores. Ejecutor: servidor (tick). Forzar: /function dke:force/eye_dash

### VfxCommand

Efectos visuales al estilo Fancy VFX (renderizados por el mod en el cliente, sin particulas vanilla): /dpbvfx trail <entidades> <color> <ancho> <largo> <orbe> estela brillante pegada a la entidad (+ orbe de luz en la cabeza) /dpbvfx untrail <entidades> /dpbvfx beam <desde> <hasta> <color> <ancho> <vida> /dpbvfx beamto <desde> <entidad> <color> <ancho> <vida> rayo hasta la posicion de una entidad (p. ej. un marcador) /dpbvfx shells <pos> <color> <cantidad> <velocidad> <vida> casquillos rectangulares que salen despedidos, caen, rebotan en el suelo y desaparecen /dpbvfx sprite <pos> <textura> <color> <fotogramas> <tam_ini> <tam_fin> <vida> <modo> textura = assets/dpb_ai/textures/vfx/<textura>.png (fotogramas en tira vertical, puede venir del resourcepack); modo: face (de cara a la camara), flat (plano en el suelo), face_alpha / flat_alpha (mezcla normal en vez de aditiva), dir / dir_alpha (2.3.0: fijo en el mundo, perpendicular al giro del ejecutor y de cara a quien lo mira de frente; giro al azar) /dpbvfx impact <pos> <color> <tamano> <vida> (2.4.0) impacto 3D: rayos gruesos que se estrechan, en cono contra el giro del ejecutor (hacia quien dispara) + rayitas que salen despedidas; se ve desde cualquier lado /dpbvfx muzzle <pos> <color> <tamano> <vida> (2.5.0) fogonazo 3D de arma: lenguas de fuego en cono hacia el giro del ejecutor /dpbvfx comet <entidad> <tamano> (2.5.0; 2.6.0: textura de gota drop/drop_head) bola de fuego + humo negro + rayitas; se quita sola al morir la entidad /dpbvfx blastwave <pos> <tamano> (2.5.0) explosion: destello plano, 3 ondas, bolitas, humo negro, chispas, llamitas en el suelo /dpbvfx snowto <desde> <entidad> <cantidad> <vida> (3.0.0) bolitas de nieve pixeladas que caen despacio a lo largo de un rayo /dpbvfx aura <entidades> <textura> <color> <tamano> <vida> (3.1.0) aura animada (textura en tira, suave) que sigue a la entidad /dpbvfx sonic <entidades> <tamano> (3.1.0) proyectil sonoro: bola cian pixelada + linea blanca + ondas sculk /dpbvfx sonicburst <pos> <tamano> (3.1.0) estrella cian + ondas + rayitas (disparo e impacto de SONIC) /dpbvfx snowfall <entidades> <vida> (3.1.0) nevada suave que cae debajo de la entidad /dpbvfx firering <centro> <radio> <alto> <color> <vida> (DPB 1.0) muro de llamas estiradas alrededor del centro (anillo de fuego de Set of Fools); mandarlo cada segundo con vida algo mayor lo mantiene encendido y al dejar de mandarlo se apaga /dpbvfx spin <entidades> <disk|wheel|tornado|tornado_warn|eye|eyewheel> <radio> <color> <vida> (DPB 1.0; 1.0.20: eye y eyewheel del eye dash) aro brillante que gira con la entidad, estelas y chispas; tornado = embudo de cintas que giran, escombros y polvo (radio = el de captura); tornado_warn = aviso en el suelo /dpbvfx lightbeam <entidades> <color> <ancho> <abajo> <arriba> <vida> (DPB 1.0) haz de luz que sigue a la entidad, sacude la camara cerca /dpbvfx auraboost <dragon> <ticks> (DPB 1.0) intensifica el aura del dragon un momento (picados fuertes) /dpbvfx laser <entidad> <pos> <color> <ancho> <vida> (DPB 1.0) laser desde la entidad; el final persigue el punto con retraso /dpbvfx sigil <pos> <color> <radio> <vida> (DPB 1.0) inscripcion pixelada en el suelo con resplandor (aparicion de los mobs de la raid) /dpbvfx raid shot <desde> <hasta> <color> | fall <desde> <hasta> <color> | hit <pos> <color> <tamano> (1.0.12) aparicion de los mobs de la raid: chispa que vuela a 8 bloques por tick, rayo que cae en 4 ticks e impacto en el suelo /dpbvfx flash <pos> <color> <tamano> <vida> /dpbvfx ring <pos> <color> <tamano> <vida> /dpbvfx smoke <pos> <color> <tamano> <cantidad> <vida> /dpbvfx sparks <pos> <color> <cantidad> <velocidad> <vida> /dpbvfx burst <pos> <color> <tamano> explosion: destello + anillo + humo + chispas /dpbvfx puff <estilo> <pos> <dx> <dy> <dz> <velocidad> <cantidad> <tamano> <color> (DPB mod 1.0.23) sustituto de "particle" con sprites del mod, misma dispersion/velocidad/cantidad (cantidad 0 = una con direccion dx dy dz * velocidad). Estilos: glow (polvo), spark, star, flame, soul, smoke, shard (trozos de bloque que caen), portal, flash, boom, sonic. color: RRGGBB o [r,g,b] (0..1). /dpbvfx shape <estilo> <tamano> <suelo 0|1|2> <color> <x,y,z[,dx,dy,dz,vel,n]>... (DPB mod 1.0.24) figura entera de un golpe (lo genera kit/tools/gen_shape.py desde las lineas "particle"): puntos relativos a la posicion de ejecucion; suelo 1/2 = la y del punto se mide desde la superficie (como "positioned over motion_blocking" / "_no_leaves"). /dpbvfx lines <spear|drop|mark|hex|ring|implode|blast|wave|nova|tbeam|xcut|sqboom|inkx|charge|crown|zap|atom|uiring|flare|eye> <pos> <a> <b> <color> <vida> (DPB mod 1.0.28) VFX de lineas de GOLDEN SPEAR, FISSION y el laser de TRU.E (vfx.client.AttackLines) /dpbvfx orb <clave> <star|bubble|vortex|wisp|burst|off> <pos> <color> <tamano> <vida> <intensidad> (DPB mod 1.0.42) orbe de vfx.client.OrbFx en la posicion; si se ejecuta "as" una entidad la sigue (pos.y - su y = altura). vida 0 = siempre; off lo apaga color: hex RRGGBB (con o sin #). vida y largo en ticks.

- `shape`: DPB mod 1.0.24: /dpbvfx shape: lee "color x,y,z[,dx,dy,dz,vel,n] ...", pasa los puntos a coordenadas del mundo (con suelo, la y va sobre el heightmap) y manda un ShapePayload. Ejecutor: el del ataque. Forzar: ver la cabecera.
- `puffColor`: DPB mod 1.0.23: color de puff: RRGGBB o [r,g,b] con valores 0..1 (como el dust vanilla).
- `grid`: Oleada de ENDER GRID; last = la ultima del ataque (su huella dura el doble).
- `fireTrail`: 1.0.2g: estela de fuego de /dpbvfx firetrail con su tamano.
- `raidLine`: 1.0.12: /dpbvfx raid shot|fall <desde> <hasta> <color>.
- `diveWave`: 1.0.4: /dpbvfx divewave: dibujo en todo el End y, con dano > 0, la onda que golpea (solo las grandes, radio >= 14).
- `comet`: 1.0.5: /dpbvfx comet <entidades> <tam> [color]: bola de fuego con cola corta del ancho del proyectil.
- `dsLine`: 1.0.6: DEATHSTRIKE: linea / marca de suelo / laser (estilo en tex).

### VfxPayload

Un efecto visual que el servidor manda a los clientes. kind: 1 estela en entidad, 2 quitar estela, 3 rayo, 4 destello, 5 anillo, 6 humo, 7 chispas, 8 explosion (combo), 9 sprite (textura propia animada), 10 casquillos (rebotan en los bloques), 11 impacto 3D (2.4.0), 12 fogonazo 3D, 13 cometa en entidad, 14 explosion en ondas (2.5.0), 20 muro de llamas en anillo, 21 rayos de luz saliendo de una entidad, 22 temblor de camara, 23 espiral de pilares de The Final Roar, 24 musica del jardin (size 1 suena, 0 se funde), 25 zona de impacto en el suelo (size radio o medio ancho X, size2 medio ancho Z), 26 marco brillante de una caja o un plano (x,y,z a x2,y2,z2), 27 cuadricula de Ender Grid que cae, 28 camara cinematografica (ent = a quien enfocar, life = ticks), 29 jaula de la Chaos Prison pegada a una entidad; 1.0.2: 28 con count 1 = camara que sigue a la entidad (life enfoque, size vuelta, size2 distancia, speed bajada) y count 2 = vuelve ya; 38 figura de la invocacion (tex nombre, size escala, count 1 = silueta rellena), 39 ojo de fuego, 40 onda expansiva (y2 = suelo); SHAKE: count 0 se apaga, 1 crece, 2 terremoto lento (DPB 1.0)

## dpb.vfx.client

### AttackFx

DPB mod 1.0.23: efectos de ataques que antes eran particulas vanilla (VfxPayload.BATTLEFX con count >= Fx.SEAL; BattleFx se los pasa). - SEAL: sello en el suelo (poligono de b.x lados, 0 = circulo; giro inicial b.y grados, giro b.z grados/tick; radio size) que gira y se cierra acelerando hasta el centro en life ticks; sigue el relieve. BLAST: lzr/run. - ORB: esfera de energia en la boca del dragon que la ejecuta (^ ^1 ^-6 con su giro): crece y absorbe rayos de luz durante life. - CRACK: grietas brillantes que se ramifican desde el centro por el suelo (radio size) y laten; en los ultimos 12 ticks se encogen hasta el centro. FURIOUS BLAST: fbl/impact. Ejecutor: cliente. Forzar: /dpbvfx fx seal|orb ... o /dpb attack blast

- `tail`: ticks extra para apagarse tras life
- `flat`: Cinta plana tumbada en el suelo (normal hacia arriba) de a a b, coordenadas relativas a la camara.
- `ground`: Punto del suelo (bloque solido mas alto) en x,z + alto, en coordenadas del mundo.
- `crackGeo`: Tramos {x0,z0,x1,z1,grosor,distancia al centro} de grietas ramificadas, en bloques desde el centro.
- `puff`: DPB mod 1.0.23: /dpbvfx puff: misma dispersion (gaussiana dx dy dz), velocidad y cantidad que "particle", con sprites del mod. Estilos (dpb.vfx.VfxCommand.PUFFS): 0 glow, 1 spark, 2 star, 3 flame, 4 soul, 5 smoke, 6 shard, 7 portal, 8 flash, 9 boom, 10 sonic. Ejecutor: cliente. Forzar: /dpbvfx puff 
- `shape`: DPB mod 1.0.24: figura de /dpbvfx shape: un puff por punto (8 floats: x y z dx dy dz velocidad cantidad). Ejecutor: cliente. Forzar: /dpbvfx shape glow 1 1 FF00FF 0,0.2,0 1,0.2,0
- `puffAt`: DPB mod 1.0.24: cuerpo comun de puff y shape (antes dentro de puff). Ejecutor: cliente. Forzar: /dpbvfx puff ...

### AttackLines

DPB mod 1.0.28: VFX de lineas (sin particulas ni sprites sueltos) para GOLDEN SPEAR, FISSION / FURIOUS FISSION y el laser de TRU.E. Llega por /dpbvfx lines <tipo> <pos> <a> <b> <color> <vida> (VfxPayload.LINES, count = tipo, ent = clave para refrescar). Tipos: spear (lanza dorada: a = largo, b 0 en el aire / 1 clavada; eje = giro del ejecutor), drop (columna de luz de la caida e impacto), mark (marca en el suelo), hex (prisma hexagonal: a = apotema, b = media altura; 0 = solo el contorno), ring (circulo en el suelo de radio a), implode (lineas que convergen), blast (explosion de rayos y ondas), wave (onda expansiva), nova (supernova), tbeam (laser de TRU.E: el servidor busca el choque; colores complementarios de Duo). DPB mod 1.0.32: xcut (X gigante de UGLY IMPACT: a = largo de cada tajo, plano vertical de lado a lado del ejecutor) y sqboom (onda expansiva cuadrada que explota: a = medio lado, alineada con el giro del ejecutor). DPB mod 1.0.33: inkx (X dibujada a pincel de UGLY IMPACT: a = largo de cada trazo), charge (carga de FISSION: a = escala, vida = duracion de la carga), crown (corona de CORONA SHOTGUN: a = radio), zap (impacto electrico de un tridente: a = tamano), atom (atomo del disparo de la Chaos Prison: a = tamano) y uiring (aviso de UGLY IMPACT: a = radio, b = radio final del anillo que se cierra). En todos: color = principal; el segundo color es su complementario (Duo.comp). Sin sprites de particulas pixeladas. Ejecutor: cliente. Forzar: /dpb attack golden_spear, ender_fission, furious_fission; el laser en la Chaos Prison (TRU.E).

- `init`: DPB mod 1.0.28: se apunta al repartidor del cliente / ejecutor: cliente (Intro.init) / forzar: -
- `add`: DPB mod 1.0.28: alta o refresco (misma clave y tipo: se mueve con interpolacion y se alarga la vida) / ejecutor: cliente (ClientVfx.onPayloads) / forzar: /dpbvfx lines ...
- `flareAt`: DPB mod 1.0.68: llamarada pequena puesta desde el cliente (rastro del laser grueso de los rayos de la jaula) / ejecutor: cliente (ClientVfx.fireTrailTick) / forzar: /dpb attack cp/a34 o un rayo de la jaula que toque al jugador
- `flareEmbers`: DPB mod 1.0.34: brasas redondas que salen disparadas al nacer la llamarada / ejecutor: cliente (add) / forzar: /dpbvfx lines flare ~ ~ ~ 7 1.2 ff5a00 16
- `flare`: DPB mod 1.0.34 (1.0.45: lenguas 3D): LLAMARADA (lines flare): a = alto, b = ancho. Columna de lenguas de fuego que se retuercen hacia arriba, nucleo blanco, halo y onda en el suelo; sube en 4 ticks y se apaga al final. Sin particulas cuadradas / ejecutor: cliente / forzar: /dpbvfx lines flare ~ ~ ~ 
- `line`: Linea con halo: cinta suave ancha (glow) y nucleo fino (px). Puntos en el mundo.
- `circle`: Circulo horizontal de segmentos de linea.
- `loop`: Circulo en el plano (e1, e2).
- `spear`: DPB mod 1.0.28: lanza dorada de lineas: punta en piramide invertida (vertice en p, base de 1,5x1,5 a 1,6) y mango hasta "a" bloques por el eje d; pulsos de luz que corren hacia la punta; clavada (b 1) late mas / ejecutor: cliente / forzar: /dpb attack golden_spear
- `drop`: DPB mod 1.0.28: caida de la lanza: columna de luz del cielo al suelo que se estrecha, impacto con rayas por el suelo, anillos planos y chispas en linea que suben (14 ticks) / ejecutor: cliente / forzar: /dpb attack golden_spear
- `mark`: DPB mod 1.0.28: marca dorada donde caera la lanza: circulo que late, cruz que gira y 4 flechas hacia dentro / ejecutor: cliente / forzar: /dpb attack golden_spear
- `hex`: DPB mod 1.0.28: prisma hexagonal de FISSION de lineas (piso, techo y 6 aristas) con rayos azules que suben por las aristas; b 0 = solo el contorno (anillo que sube de FURIOUS FISSION) con nodos blancos / ejecutor: cliente / forzar: /dpb attack ender_fission
- `ring`: DPB mod 1.0.28: circulo en el suelo (cuenta atras de FISSION, que se cierra) / ejecutor: cliente / forzar: /dpb attack ender_fission
- `implode`: DPB mod 1.0.28: lineas que convergen al centro desde una esfera de radio a / ejecutor: cliente / forzar: /dpb attack ender_fission
- `blast`: DPB mod 1.0.28: explosion de lineas: destello, rayos en todas direcciones que salen y frenan, 3 ondas planas y un aro vertical (a = tamano) / ejecutor: cliente / forzar: /dpb attack ender_fission
- `wave`: DPB mod 1.0.28: onda expansiva de FURIOUS FISSION: anillos horizontales y dos aros verticales que se abren hasta a, con rayas por el suelo / ejecutor: cliente / forzar: /dpb attack furious_fission
- `nova`: DPB mod 1.0.28: supernova de la ultima FURIOUS FISSION (46 ticks, como los marcadores de antes): nucleo que crece y cambia de blanco a naranja y violeta, 60 fragmentos de colores con estela que salen y frenan, 3 anillos de choque inclinados y 2 chorros arriba y abajo / ejecutor: cliente / forzar: /d
- `pdome`: DPB mod 1.0.44: explosion de la intro de Prime (capturas/prime explosion intro.png): cupula violeta que se hincha hasta radio a con el borde electrico (zigzag que tiembla), meridianos tenues, 3 orbitas rosas que la cruzan, nucleo de anillo naranja con pinchos y chispas que salen disparadas; se apaga
- `square`: DPB mod 1.0.32: cuadrado de lado 2r en el plano (e1, e2).
- `axes`: DPB mod 1.0.32: ejes horizontales del giro d: {delante, izquierda}.
- `xcut`: DPB mod 1.0.32: X gigante del choque de UGLY IMPACT: 2 tajos de lineas que se abren desde el centro en 4 ticks (blanco que pasa al color), tajos finos paralelos con retraso, destello en las puntas y chispas que saltan de los cortes; se apaga en el ultimo 40 % de la vida / ejecutor: cliente / forzar:
- `sqboom`: DPB mod 1.0.32: onda expansiva cuadrada de UGLY IMPACT que simula una explosion: destello, 3 cuadrados en el suelo que se abren hasta a con retraso, muro cuadrado que sube y cae, columna de fuego en el centro, rayos de metralla que acaban en el borde del cuadrado y esquinas que estallan / ejecutor: 
- `bolt`: Rayo quebrado de a a b (n tramos, desvio j) con la semilla dada.
- `inkx`: DPB mod 1.0.33: X de UGLY IMPACT DIBUJADA A PINCEL: dos trazos a mano (el primero de arriba-izquierda a abajo-derecha en 6 ticks, el segundo cruzado empezando en el tick 4), curvos y con temblor de la mano, grosor que aprieta al empezar y acaba en punta, cerdas secas (lineas finas con huecos), punta
- `charge`: DPB mod 1.0.33: CARGA de FISSION (toda la vida = la carga): nucleo que crece y tiembla cada vez mas, rayas de energia que caen al centro cada vez mas deprisa, 3 orbitas inclinadas que giran y se cierran, chispas quebradas que saltan del nucleo y, en el ultimo 15 %, parpadeo blanco antes de la explos
- `eye`: DPB mod 1.0.33: CORONA de CORONA SHOTGUN sobre el dragon: aro que gira, 6 puntas de lineas (triangulos) que suben y bajan, arcos electricos de punta a punta en el color complementario y un segundo aro que late / ejecutor: cliente / forzar: /dpb attack corona_shotgun DPB mod 1.0.34: AURA DEL OJO del 
- `zap`: DPB mod 1.0.33: IMPACTO ELECTRICO de un tridente de CORONA SHOTGUN: destello, rayos quebrados por el suelo y hacia arriba, 2 aros que se abren y chispas en linea / ejecutor: cliente / forzar: /dpb attack corona_shotgun
- `atom`: DPB mod 1.0.33: ATOMO del disparo de la Chaos Prison (sustituye al ojo de ender): nucleo de 3 esferas de luz que giran, 3 orbitas elipticas en planos distintos que rotan y un electron por orbita con estela / ejecutor: cliente (se refresca cada tick con la misma clave y se mueve interpolado) / forzar
- `uiring`: DPB mod 1.0.33: AVISO de UGLY IMPACT (toda la espera): anillo pegado al relieve (radio a) con marcas que giran, anillo interior que se cierra de a a b, 8 flechas hacia dentro y, en el ultimo 20 %, parpadeo blanco (momento de esquivar) / ejecutor: cliente / forzar: /dpb attack ugly_impact
- `tbeam`: DPB mod 1.0.28: laser de TRU.E de p a d (el choque lo calcula el servidor): halo y cuerpo de una pareja complementaria de Duo, nucleo blanco, helice de dos hebras (un color cada una), pulsos que corren y estallido en el choque / ejecutor: cliente / forzar: el ataque laser de TRU.E en la Chaos Prison

### BattleFx

DPB mod 1.0.15: efectos de combate sin particulas vanilla (VfxPayload.BATTLEFX, count = efecto). Se dibujan con la edad, sin estado por chispa. FLARE: llamarada de una grieta: a = salida, b = llegada, size = alto, life = ticks de viaje (0 = vertical). DPB mod 1.0.16: el resto de efectos estan descritos en dpb.vfx.Fx.

- `flame`: Fuego morado suelto que crea otro efecto del cliente (discos y ruedas).
- `axes`: Dos ejes unitarios perpendiculares a n.
- `band`: Anillo plano (banda de ancho w) en el plano p.
- `wave`: Tres anillos paralelos al plano del ojo que se abren 1 bloque por tick (el dano lo lleva dpb.ai.dragon.PlaneWave).
- `sonic`: Disco de choque delante de la entidad, perpendicular a su direccion, y cono de anillos que se quedan atras.
- `atom`: Nucleo de protones y neutrones, 3 orbitas con sus electrones y estela.
- `charge`: Chispas y rayas que caen en espiral hacia el centro, cada vez mas y mas rapido, y un nucleo que crece.
- `mine`: Aura del ghast desde que aparece hasta que dispara: latidos cada vez mas seguidos y, los ultimos 40 ticks, zona en el suelo.
- `mark`: Marca del suelo: circulo fijo, anillo que se cierra hasta el impacto y columna de luz.
- `slam`: Impacto: destello, columna, anillos, cascotes y fuego morado.
- `arc`: Arco de anillo horizontal (desde "from", "sweep" radianes).
- `sculkMark`: El circulo se traza en el suelo durante el 80 % de la vida; al cerrarse destella y sale el laser.
- `sculkBeam`: Laser que sale del suelo hacia arriba con ondas del warden que suben muy rapido pegadas a el.
- `prison`: Secuencia de p1s/pk_seq (mismos tiempos): 18-35 las llaves cargan, 35-45 dos tajos en X, 45 la jaula revienta y la X se apaga hasta el 61. a = centro del dragon; b = hacia donde mira la X.
- `slash`: Tajo: hoja ancha en el medio y afilada en las puntas, con filo blanco.
- `fire`: Color de una llama segun lo quemada que esta (0 recien salida, 1 apagandose).
- `ember`: Cuadrado de fuego de cara a la camara con su halo.
- `flareTick`: DPB mod 1.0.45: lava de las llamaradas: brasas rectangulares que suben y salpicaduras en la boca; el arco, al caer, deja un charco que burbujea (revientan burbujas con salpicadura) y se enfria / ejecutor: cliente (onTick) / forzar: /dpbhook island damage 6 con la raid en marcha
- `trail`: DPB mod 1.0.47: RASTRO de las llamaradas: cuadrados de fuego (particula k 8, pixel) que se quedan atras y caen despacio y un poco de humo pequeno / ejecutor: cliente (flareTick) / forzar: /dpbhook island damage 6 con la raid en marcha
- `pools`: DPB mod 1.0.47: CHARCOS DE DRAGON BLOOD (solo dibujo, no hacen dano) bajo la llamarada mientras esta activa: en la boca y, en los arcos, bajo el camino (al suelo del cliente) / ejecutor: cliente (add) / forzar: /dpbhook island damage 6 con la raid en marcha
- `flameSprite`: DPB mod 1.0.47: LLAMA ANIMADA (flame_anim.png, 16 fotogramas) de pie (eje vertical, de cara a la camara en horizontal): lenguas de fuego que ondulan como en fire.jpg / ejecutor: cliente (flare, ClientVfx.ringDraw) / forzar: llamaradas o anillo de SoF
- `puddle`: DPB mod 1.0.45: charco de lava irregular (3 manchas) con borde que brilla, centro caliente que late y que se enfria a oscuro / ejecutor: cliente (flare) / forzar: /dpbhook island damage 6 con la raid en marcha
- `arc`: Punto de la parabola de a a b que sube h por encima de la linea recta.

### BlackHoles

DPB mod 1.0.6: AGUJERO NEGRO (sustituye al tornado; servidor: dpb.ai.dragon.BlackHole). Estilo de pixeles como el resto: horizonte negro con anillo de fotones, disco de acrecion morado inclinado que gira (mas rapido cerca del centro) y cae en espiral, dos brazos de espiral, lineas de energia que vienen desde lejos curvandose hacia dentro, particulas de portal de vanilla que llegan desde 30 bloques y la atraccion del jugador local (cada vez mas fuerte cuanto mas cerca). Edad: 1..70 se forma, 71..370 activo, despues se cierra. 1.0.16: ondas en el suelo que se cierran desde el alcance (30 bloques) hacia el centro; todo sigue al nucleo, que se mueve.

- `sync`: Paquete del servidor: crea o sincroniza (edad) el agujero de esa posicion.
- `scale`: Escala 0..1: crece en el aviso y se encoge en los ultimos 20 ticks.
- `draw`: ---------- dibujo ----------
- `groundWaves`: 1.0.16: ondas del suelo: nacen en el borde del alcance (PULL) y se cierran hacia el centro, mas rapidas cuanto mas cerca, pegadas al terreno (altura del cliente en cada punto); el borde queda marcado con un anillo de rayas. En la formacion se ven mas lentas.
- `diskPass`: Puntos del disco, brazos de espiral y lineas; back = solo los que quedan detras del centro (vistos desde la camara).
- `line`: ---------- primitivas ----------
- `diamond`: Pixel girado 45 grados (rombo) de cara a la camara.

### BossOrbFx

DPB mod 1.0.34: orbe del jefe de las oleadas 5 y 7 (servidor: dpb.island.BossOrb). Un punto del color del jefe que el cofre deja caer encima del pincho; las almas de los mobs muertos vuelan hasta el (curva con estela) y lo hacen crecer y brillar; antes de soltar al jefe late cada vez mas rapido. DPB mod 1.0.42: 1,8 veces mas grande; antes de estallar baja del pincho al suelo (land). Ejecutor: cliente. Forzar: /dpb skip wave hasta la 5 o la 7.

- `handle`: DPB mod 1.0.34: paquete del servidor (life = modo: 0 fuera, 1 caida desde el cofre, 2 estado, 3 alma, 4 a punto de estallar)
- `soulAt`: posicion del alma: sube y entra en curva

### BouncingFx

DPB mod 1.0.36: lo visual de BILINEAR / TRILINEAR BOUNCING (servidor: dpb.ai.dragon.Bouncing; VfxPayload.BOUNCING, count = evento: 0 empieza (size = 0 bi, 1 tri; life = tick final), 1 rebote, 2 choque, 3 golpe a un jugador, 4 parado, 5 fin). Sustituye a las 1.763 funciones de particulas: matriz de lineas que suben por los planos (bi) o por las paredes y cruzan el techo (tri), paredes moradas translucidas del cubo, rejilla del suelo que se extiende en el aviso, pulsos rosas que recorren los planos, brillos en los cruces de la rejilla cada 10 ticks y chispas de rebotes, choques, golpes y final. Los marcos de luz y la estela de las bolas siguen siendo FRAME y COMET. Ejecutor: cliente. Forzar: /dpb attack bilinear_bouncing | trilinear_bouncing.

- `Sheet`: Un plano de matriz: origen (abajo, en el centro del ancho), eje del ancho U, eje de subida V, ancho, alto, desfase, periodo y desde que tick se ve.
- `handle`: DPB mod 1.0.36: paquete del servidor (count = evento) / ejecutor: cliente / forzar: /dpb attack bilinear_bouncing
- `onRender`: DPB mod 1.0.36: dibuja matriz, paredes, rejilla, pulsos, cruces y chispas / ejecutor: cliente (ClientHub) / forzar: /dpb attack bilinear_bouncing | trilinear_bouncing
- `matrix`: Colas de la matriz: 16 columnas por cada 20 bloques, 2 cabezas por columna que suben y vuelven a empezar.
- `heads`: Cabezas brillantes de la matriz.
- `grid`: Rejilla del suelo: en el aviso las lineas se extienden desde el centro hasta el borde y luego se apagan.
- `pulses`: Pulsos rosas que recorren los planos (van y vuelven a 3 bloques/tick) y brillos en los cruces de la rejilla cada 10 ticks.

### ChestFairy

DPB mod 1.0.13: dibujo del cofre de ender de la raid (dpb.island.RaidChest): el mismo cofre de la intro (IntroRelics) con halo y estela de brillos, que mira hacia donde vuela; la tapa se abre con luz dentro al invocar cada oleada y, al acabar la raid, tiembla con grietas de luz y se rompe en tapa, base, cierre y fragmentos. Forzar: /function dke:force/wave_skip y /function dke:force/raid_skip DPB mod 1.0.20: abierto tambien al lanzar (ojo, espadas); en el laser se da la vuelta con la boca hacia donde dispara. Forzar: /dpbhook chest laser

- `handle`: Paquete del servidor: cada 10 ticks y al cambiar de estado.
- `where`: DPB mod 1.0.20: posicion del cofre (para el hilo de luz de la invocacion de ChestFx); null si no hay.
- `open`: DPB mod 1.0.45: + RAIN (RANDOM RAIN, boca abajo) / ejecutor: cliente / forzar: /dpbhook chest rain DPB mod 1.0.47: + DIE (al final de la raid se queda abierto y vacio)
- `chest`: Cofre con la tapa girada "open" radianes sobre la bisagra de atras. color < 0 = con su textura.
- `draw`: die < 0: vivo; si no, ticks desde que empezo a morir. Todo lo demas sale de la edad.
- `chargeFx`: DPB mod 1.0.34: carga del cofre en el suelo: haces que entran desde lejos; ck de 0 a 1 DPB mod 1.0.42: haces dorados y blancos (como el orbe de la carga, OrbFx STAR); sin nucleo ni anillos del suelo / ejecutor: cliente (draw) / forzar: /dpb skip wave (descanso tras la 3 y la 5)
- `burst`: Destello con puntas y anillo; q de 0 a 1.
- `wreck`: El cofre ya roto: t = ticks desde que estalla.

### ChestFx

DPB mod 1.0.20: efectos del cofre de ender de la raid (VfxPayload.BATTLEFX con count = Fx.SUMMON..Fx.CLASER; BattleFx se los pasa): - SUMMON: invocacion lenta del warden/wither: esfera que crece con brillos rectangulares que entran hacia el centro, bloom en el medio y un hilo de luz desde el cofre (raid/bs_sum). - BOSSBOOM: explosion del color del jefe al aparecer. - SWORD: espada de luz lanzada en parabola (misma gravedad que dpb.island.ChestAttacks); se queda clavada Fx.STUCK ticks. - CLASER: laser del cofre (uno por cofre, se renueva cada tick) con impacto en el suelo. Forzar: /function dke:raid/bs_sum (con $rbs dke.raid 1 o 2) y /dpbhook chest swords|laser

- `birth`: DPB mod 1.0.34: explosion pequena al aparecer el cofre: destello, anillos, chispas redondas y trozos de cristal que se esparcen y caen / ejecutor: cliente (ChestFairy.handle con un cofre nuevo) / forzar: empezar la raid (/dpb skip wave)
- `birthDraw`: DPB mod 1.0.34: dibujo de la aparicion del cofre (birth): destello, 2 anillos y 22 trozos de cristal (rombos que giran y caen con gravedad, cara de color y filo blanco) / ejecutor: cliente / forzar: empezar la raid
- `shard`: DPB mod 1.0.34: rombo plano (trozo de cristal) en e con semiejes ax/ay / ejecutor: birthDraw.
- `sword`: DPB mod 1.0.21: SPIKE: espada de oro del juego (sprite 2D de 1 pixel de grosor, ItemSprite) con la punta por delante en su parabola, estela dorada; al caer se queda clavada (punta dentro) y brilla en el suelo. Forzar: /dpbhook chest spikes
- `item`: DPB mod 1.0.45: objeto del RANDOM RAIN: objeto del juego que cae dando vueltas con una estela corta; al llegar al suelo salta un poco de polvo y se hunde. Totem y manzanas: a media caida el cofre los atrapa con una linea verde y los vuelve a tragar / ejecutor: cliente / forzar: /dpbhook chest rain
- `tornado`: DPB mod 1.0.47: TORNADO HOLD rehecho (referencia: "tornado recursos", el tercero): embudo de energia azul y violeta con muchas vetas brillantes en espiral inclinadas, nucleo blanco rosado que baja hasta la base, rayos que saltan del borde, disco brillante con ondas en el suelo y corriente hasta el j
- `rad`: DPB mod 1.0.47: radio del embudo a la altura k (0 base, 1 arriba).
- `sway`: DPB mod 1.0.47: vaiven del eje del tornado (eje 0 = x, 1 = z).
- `axe`: DPB mod 1.0.45: BUMERANXE: hacha de hierro del juego que gira de canto en su vuelo con estela plateada y morada; con el jugador enganchado (color 1) una cadena de luz la une al cofre / ejecutor: cliente / forzar: /dpbhook chest axe
- `scorchTick`: DPB mod 1.0.47: RASTRO DEL CHEST BEAM: donde el haz toca el suelo queda una franja de energia verde (SCORCH_LIFE ticks) que palpita, con chispazos y motas que suben / ejecutor: cliente (onTick) / forzar: /dpbhook chest laser
- `flatStrip`: DPB mod 1.0.47: cinta plana sobre el suelo de a a b (bordes suaves con la textura glow).
- `support`: DPB mod 1.0.48: LITTLE SUPPORT con el aura verde lima de "especial recursos" (abajo a la izquierda del centro): circulo de runas en el suelo que gira (orb_runes, dos capas en sentidos contrarios), borde doble, anillos de energia que suben en espiral alrededor de la zona y motas; se va llenando en 5 
- `flatDisc`: DPB mod 1.0.48: cuadro plano en el suelo (centro x,y,z, medio lado hr, giro rot) con la textura del buffer.
- `laser`: DPB mod 1.0.21: CHEST BEAM: haz verde muy grueso (como la captura de referencia): halo verde y morado, dos hebras brillantes con el centro mas oscuro, llamas a los lados, rayos morados, motas de colores que corren por el haz, destellos blancos de 4 puntas y estallido en la boca del cofre. Forzar: /d
- `laserCore`: DPB mod 1.0.34: nucleo negro del CHEST BEAM: cinta negra que palpita y vetas morado oscuro que corren por dentro / ejecutor: cliente (onRender, con mezcla normal) / forzar: /dpbhook chest laser

### CineSkip

DPB mod 1.0.28: salto de cinematicas en el cliente. Mientras el servidor dice que hay una (VfxPayload.CINESKIP, count > 0) se pinta abajo a la derecha un raton pequeno con los dos botones pulsados y "SKIP"; al mantener clic izquierdo + derecho 10 ticks (la barra bajo el raton se llena) se manda SkipPayload; una camara de cine solo del cliente (Cinema) se corta aqui mismo. Con count -1 (ya saltada) se cortan camara y VFX de cine. Ejecutor: cliente. Forzar: durante una cinematica (invocacion, intro de Chaos Prison, monologo, muerte), mantener los dos clics.

- `init`: DPB mod 1.0.28: se apunta al repartidor del cliente / ejecutor: cliente (Intro.init) / forzar: -
- `handle`: DPB mod 1.0.28: estado que manda el servidor; -1 = se salto: corta camara y VFX de cine / ejecutor: cliente (ClientVfx.onPayloads) / forzar: saltar una cinematica
- `onGui`: DPB mod 1.0.28: raton con los dos botones pulsados y "SKIP" abajo a la derecha; la barra se llena al mantener / ejecutor: cliente / forzar: durante una cinematica

### Cinema

Camara cinematografica (DPB 1.0): franjas negras, la vista enfoca a una entidad siguiendola con suavidad, despues pasa por cada jugador cercano y vuelve poco a poco a la vista normal. 1.0.2g: mientras dura cualquier camara cinematografica el jugador no se puede mover ni atacar (onInput, onKey).

- `stopAll`: DPB mod 1.0.28: corta cualquier camara de cine (seguir, orbita, guion y paneo) / ejecutor: cliente (CineSkip) / forzar: saltar una cinematica
- `any`: 1.0.2g: hay alguna camara cinematografica en marcha (seguir, mirar o girar alrededor).
- `Shot`: Plano de cine: posicion de la camara, punto al que mira y giro (roll) en grados.
- `script`: DPB mod 1.0.27: camara movida por un guion durante "life" ticks (posicion, mirada y roll por frame, sin suavizado: cortes secos entre planos) / ejecutor: cliente (DeathCine) / forzar: matar al dragon
- `onInput`: 1.0.2g: sin moverse en las camaras cinematograficas.
- `onKey`: 1.0.2g: sin atacar ni usar objetos en las camaras cinematograficas.
- `orbitCut`: DPB mod 1.0.18: camara de muerte: desde el primer frame junto al dragon; acaba con la pantalla ya en blanco.
- `stopFollow`: Vuelve ya (se salto la animacion).
- `overridePos`: Posicion de la camara cinematografica para este fotograma (null = la normal).
- `overridePos`: DPB mod 1.0.27: con el tiempo del frame (la camara guionizada se calcula aqui, sin un frame de retraso).
- `onLayer`: 1.0.2d: en cualquier camara cinematografica se quita toda la interfaz (mira, barra, vida, chat, barras de jefe...); las franjas negras siguen (RenderGuiEvent.Post).
- `wanted`: Lo que se quiere mirar en este momento (null = la vista del jugador).
- `onGui`: Franjas negras arriba y abajo que entran y salen.

### ClientFluids

DPB mod 1.0.2g: lava morada como fluido en el cliente: textura quieta (16 px) y corriendo (32 px, encaja por los bordes: se ve como una sola superficie) y, con la camara dentro, niebla morada muy cerrada como la lava normal.

- `onExtensions`: 1.0.2g: texturas + niebla de inmersion (color y distancia de la lava vanilla, en morado).

### ClientHub

DPB mod 1.0.25: repartidor unico de los eventos de cliente de DPB (tick, render del mundo y GUI). Cada modulo de vfx.client se apunta aqui en vez de en el bus; el repartidor solo los llama en el End, 40 ticks despues de salir (para que apaguen musica y efectos) y 200 ticks despues de cada paquete de VFX (/dpbvfx fuera del End). Fuera de eso no se ejecuta nada de DPB en el cliente. Sin mundo (menu) llama una vez a los ticks para que vacien sus listas. Ejecutor: cliente. Forzar: entrar al End o mandar cualquier /dpbvfx.

- `tick`: DPB mod 1.0.25: apuntarse al tick / render / GUI del repartidor / ejecutor: init de cada modulo / forzar: arrancar el cliente
- `init`: DPB mod 1.0.25: registra los 3 unicos listeners de DPB en el bus / ejecutor: DragonPrimeBattle (solo cliente) / forzar: arrancar el cliente
- `live`: DPB mod 1.0.25: si DPB corre ahora en el cliente / ejecutor: cualquier modulo de cliente / forzar: entrar al End
- `ping`: DPB mod 1.0.25: llega un paquete de VFX: mantiene vivo el repartidor 200 ticks / ejecutor: handlers de red (hilo del cliente) / forzar: /dpbvfx
- `onTick`: DPB mod 1.0.25: decide si DPB corre este tick y llama a los ticks de los modulos / ejecutor: ClientTickEvent.Post / forzar: entrar al End
- `onRender`: DPB mod 1.0.25: render del mundo de los modulos, solo si DPB esta vivo / ejecutor: RenderLevelStageEvent / forzar: entrar al End
- `onGui`: DPB mod 1.0.25: capas de GUI de los modulos, solo si DPB esta vivo / ejecutor: RenderGuiEvent.Post / forzar: entrar al End

### ClientVfx

Efectos del lado del cliente (estilo Fancy VFX, codigo y texturas propios): estelas aditivas con degradado, orbes de luz, rayos, destellos, anillos, humo y chispas. Todo se dibuja en AFTER_PARTICLES con luz completa.

- `shaderPack`: 1.0.2g: hay un shaderpack de Iris en uso (por reflexion: Iris es opcional).
- `onGui`: 1.0.5: borde rojo que late (2 latidos por segundo, como un corazon) mientras te roban vida; se apaga en 10 ticks.
- `roarCol`: DPB mod 1.0.30: color del Final Roar que fluye suave por la paleta de los pilares (s cualquiera: es ciclico) / ejecutor: cliente
- `roarCenter`: DPB mod 1.0.30: posicion del dragon del Final Roar (encima del haz) o null si no hay haz / ejecutor: cliente (RoarFx)
- `debris`: 1.0.17: rutas del DEATHSTRIKE.
- `isleFall`: DPB mod 1.0.27: borde de la isla que cae (Final Roar).
- `shape`: DPB mod 1.0.24: figura de /dpbvfx shape (la dibuja AttackFx.shape). Ejecutor: cliente. Forzar: /dpbvfx shape ...
- `textureType`: 1.0.2i: textura cualquiera (p. ej. un item de otro mod) con transparencia normal y sin suavizar (pixel art).
- `shake`: 1.0.2g: temblor de camara desde el cliente (muerte cinematografica); no baja uno mas fuerte en marcha.
- `blastwave`: 2.5.0: explosion en ondas (referencia del usuario): destello plano blanco, 3 ondas blanca/amarilla/naranja escalonadas, bolitas que se abren, nubes de humo negro que suben, rayitas amarillas despedidas y llamitas en el suelo (sprite flame)
- `shellMove`: casquillo: gravedad, rebote en la cara de arriba de los bloques (45 %) y rozamiento; quieto cuando ya casi no bota
- `onRender`: ---------- dibujo ----------
- `onCamera`: DPB mod 1.0.25: temblores de camara; nada si el repartidor (ClientHub) esta parado, asi no se queda temblando fuera del End / ejecutor: ComputeCameraAngles / forzar: /dpbvfx shake
- `raysDraw`: DPB mod 1.0.27: luz del Final Roar (y de DEATHRAYS) compatible con shaders: haces suaves de cara a la camara con la textura glow (antes triangulos duros de px, que con un pack de Iris no se veian bien); con shaders se dibujan con transparencia normal en vez de aditiva. Alrededor del dragon: nucleo q
- `glowQuad`: 1.0.27: cuadro con la textura glow de cara a la camara (relativo a la camara).
- `raysTick`: DPB mod 1.0.27: motas de luz que caen en espiral hacia el dragon del Final Roar y chispas que salen de el.
- `dwGround`: Colores de la cola arrastrada: del frente (claro) al final (oscuro), tonos del End.
- `terrainY`: 1.0.5: altura del terreno natural (end stone, tierra, musgos) bajo (x, z) desde "top"; MIN_VALUE si no hay en 90 bloques.
- `dwRadius`: 1.0.2i: radio de la onda de dive en el tick t (misma velocidad que antes: frena al final).
- `diveWaveTick`: 1.0.2i: chispas que corren por el suelo sobre el frente de la onda (pocas).
- `diveWavesDraw`: 1.0.2i: onda expansiva de los dives al estilo de una shader (inspirada en las ondas del mod The Shooting Star, hecha aqui con capas de luz): un frente blanco muy fino, un halo exterior rosa, un borde interior cian y un relleno morado que se desvanece hacia dentro; todo pegado al relieve y emisivo.
- `band`: 1.0.2i: anillo plano entre r0 y r1 que sigue el suelo; la textura glow se lee de canto (v de vi a vo).
- `noGround`: 1.0.5: la columna no tiene terreno (fuera de la isla).
- `vfigData`: Puntos de una figura (dpb_vfig.txt del jar, tools/gen_vfig.py): por punto 7 floats = modo, x, y, z, color, tamano, nf (1 = solo fuera de FURIOUS). Se lee una vez.
- `vfigsDraw`: Pixeles emisivos (cuadrado + halo suave) en cada punto: los locales giran con el marcador como ^x ^y ^z de los comandos; los de suelo van pegados al bloque de su columna (planos, siguen el relieve).
- `vfigPoints`: 1.0.6: dibuja los puntos de un fotograma (antes dentro de vfigsDraw).
- `eyeLines`: 1.0.5: lineas de pixeles animadas del ojo de VIRTUE-H en el plano (inclinado) de la figura: dos anillos discontinuos que giran en sentidos contrarios, 8 radios que se cierran hacia el centro y la linea de mira hacia delante (hacia el jugador) que avanza a trozos.
- `eyeExtras`: 1.0.6: mas formas alrededor del ojo, sin perder el estilo de pixeles: rombos (pixel girado 45) en una orbita inclinada, cruces de 5 pixeles en los 4 puntos cardinales, estrellas de 4 puntas que titilan suave (seno, nunca apagado/encendido), lineas de energia que se cierran hacia el centro (carga) y 
- `pillarGround`: Suelo bajo la entidad (o la propia altura si no hay suelo cerca).
- `lightPillarTick`: 1.0.2h: guarda hacia donde se mueve el pilar y suelta chispas de corte justo delante, en el suelo (como un laser que va cortando): saltan hacia delante y arriba y caen; algunas blancas, el resto del color del pilar.
- `lightPillarsDraw`: 1.0.2h: haz de 500 bloques desde el suelo: halo ancho, cuerpo de color y nucleo blanco que late; brillo en el corte.
- `beamDress`: DPB mod 1.0.43: adorno de los laseres que orbitan (capturas/beams recursos.png, rayo TE.png): dos cintas en espiral que suben girando alrededor del haz (colores de la pareja Duo), anillos que nacen en el suelo y suben abriendose, y chispas de luz que trepan por el nucleo. x/z relativos a la camara, 
- `lpPos`: 1.0.2j: posicion del pilar: la entidad si el cliente la tiene; si no, la que mando el servidor (interpolada).
- `sm01`: 1.0.5: rampa suave 0..1.
- `spiralT`: Tick de la espiral (1.0.2g): pasado el minuto (rewind) los pilares vuelven atras 6 veces mas rapido.
- `liftDraw`: 1.0.2g: animacion del haz: anillos de luz que suben por dentro y las estrellas gemini pixeladas de las particulas abducidas (de cara a la camara; las particulas de Minecraft las suelta liftTick).
- `liftPlayer`: 1.0.2g: el jugador dentro del haz sube despacio hasta la altura del dragon y ahi flota; con WASD se mueve libre por el aire (como volando lento), con salto sube y agachado baja. Antes lo hacia el servidor y no dejaba moverse.
- `groundScan`: Recorre unas filas por fotograma (sin tirones) y apunta cada cara de bloque solido que da al aire.
- `groundDraw`: Capa de energia morada pegada a las caras de los bloques (suelo, laderas y paredes de las torres). Nace en el anillo brillante a R0 (borde del haz de elevacion, siempre marcado) y se extiende hacia fuera; dentro fluyen ondas y vetas.
- `edge`: Arista gruesa: dos cintas cruzadas (se ve desde cualquier lado), nucleo blanco y halo del color.
- `gridY`: Altura del plano como grid/wave/height: quieto arriba y luego cae acelerando hasta el suelo.
- `gridLines`: Coordenadas de la red: alineada (x, z) o girada 45 (u = (x+z)/r2, v = (x-z)/r2). Llama fn(xa, za, xb, zb) por linea.
- `ribbon`: Cinta horizontal de a a b a la altura y (halo del color y nucleo blanco).
- `gridDraw`: Red de luz alrededor de la camara: quieta arriba late; al caer deja estelas cada vez mas tenues; al tocar el suelo desaparece rapido y deja su huella (PRINTS: 1 s + 1 s de fundido; la ultima oleada 2 s + 2 s).
- `printsDraw`: Huellas de todas las oleadas: fijas y luego se desvanecen despacio.
- `gridLand`: Al tocar el suelo: deja la huella (la misma con la que ha caido) y suelta chispas en los cruces cercanos.
- `gridPrint`: 1.0.5: huella de la red sobre el relieve alrededor del jugador (trozos de 0,5 bloques; paredes en los escalones).
- `gridSparks`: Chispas en los cruces de la red a menos de 16 bloques del jugador.
- `sigilsDraw`: Circulo magico pixelado en el suelo: anillo exterior e interior, 6 glifos que giran despacio entre ellos y un resplandor (aura) que sube del centro; aparece en 4 ticks, late y se apaga en los ultimos 12.
- `fireTrailTick`: Apunta donde pisa la entidad (un punto cada tick, 16 como maximo) y suelta alguna llama; true = quitarla.
- `trailAt`: DPB mod 1.0.66: rastro de aura sin entidad: lo alarga y le pone el punto del suelo que sigue (key propia, negativa) / ejecutor: cliente (CpLasers.onTick, 34 LASER) / forzar: /dpb attack cp/a34
- `fireTrailsDraw`: DPB mod 1.0.67: rastro de los rayos de la jaula y de los laseres que orbitan el dragon (34 LASER) = la misma aura de fuego morado de los pilares del Final Roar (referencia.png): cinta fire_wall animada paralela al camino, capa morada B04CFF y capa clara E89AFF mas baja, que baja y se apaga hacia la 
- `gRingY`: 1.0.2i: altura del suelo en la columna (cacheada por anillo); si no hay suelo cerca de su altura, la del anillo.
- `lasersDraw`: Halo azul, cuerpo y nucleo blanco que tiembla un poco, y un circulo pixelado en el suelo donde va a impactar.
- `dragonAuraTick`: Guarda la estela y suelta chispas; devuelve true cuando hay que quitarla.
- `parts`: Partes del modelo del dragon (o la entidad sola).
- `partCenter`: Centro de una parte del dragon (o de la entidad) interpolado.
- `dragonAurasDraw`: Resplandor por cada parte del modelo (2 capas que laten) + estela de cintas en Prime; el boost lo agranda y aviva.
- `auraTrail`: 1.0.2g: una estela (halo de color + nucleo claro) desde "head" por los puntos guardados, cada vez mas fina.
- `bodyCore`: 1.0.2g: centro del cuerpo del dragon (parte "body") interpolado.
- `wingTips`: 1.0.2g: puntas de las dos alas del dragon siguiendo el aleteo del modelo vanilla (EnderDragonRenderer: el ala gira (sin(flap) + 0.125) * 0.8 rad hacia abajo; mide ~7.7 bloques desde el cuerpo). Lado = de la parte del cuerpo a la del ala.
- `lightBeamsDraw`: 4 capas aditivas (halo ancho de color, cuerpo, nucleo blanco, hilo blanco) que laten; al nacer un destello mas ancho.
- `spinTick`: Chispas: en el disco salen tangentes del borde; en la rueda, del punto que toca el suelo hacia atras.
- `spinsDraw`: Aro de 2 capas, 3 arcos brillantes que giran rapido con estela que se apaga detras, y radios tenues.
- `spinExtras`: 1.0.6: mas animacion en discos (shurikens) y ruedas, en pixeles: 4 cuchillas curvas de pixeles que giran fuera del aro, eco del aro (anillo fantasma que se abre y se apaga), nucleo con brillo que late y rombos en el borde.
- `camAxes`: 1.0.6: ejes de la camara (para billboards fuera de render()).
- `tornadoTick`: Escombros que suben girando por el embudo y polvo que entra desde el anillo de captura.
- `tornadoDraw`: Embudo: 7 cintas helicoidales que suben girando (mas rapido abajo), anillo de captura en el suelo y nucleo palido.
- `boltLine`: 1.0.4: mini rayo de neon de a a b: zigzag fino (1 quiebro cada ~0,7 bloques) que tiembla al renovarse; sin ramas ni destello.
- `boltsDraw`: Nucleo blanco y halo de color (aditivo, sin luz del mundo = emisivo); parpadea los primeros ticks y se apaga.
- `cageDraw`: Cubo que gira despacio alrededor del dragon: aristas gruesas, barrotes en las 4 caras laterales y rejilla arriba y abajo, esquinas que laten y cadenas de energia de cada esquina hacia el centro. Todo geometria: sin particulas.
- `cageBeat`: DPB mod 1.0.35: latido de la jaula: base 40 % y dos golpes (fuerte y debil) cada 100 ticks hasta el 100 % / ejecutor: cliente (cageDraw) / forzar: entrar en la Chaos Prison
- `cageChain`: DPB mod 1.0.35: cadena de eslabones desde la esquina p hasta cerca del dragon (sustituye a las lineas de energia): eslabones ovalados alternos en planos perpendiculares que se deslizan hacia el dragon, con un poco de comba que se mece; mas tenues en los extremos. Ejecutor: cliente (cageDraw). Forzar
- `flat`: ---------- zonas de impacto ----------
- `zonesDraw`: Borde brillante que late, relleno que crece del centro al borde hasta el impacto y destello final.
- `ember`: DPB mod 1.0.34: brasa redonda (antes un trazo de pixeles) / ejecutor: cliente (anillo de fuego, Dragon Blood) / forzar: meterse en el End con la raid DPB mod 1.0.45: brasa de lava RECTANGULAR (k 21) que sube mucho mas (antes gota redonda baja) / ejecutor: cliente (Dragon Blood, anillo de fuego) / fo
- `lavaSplash`: DPB mod 1.0.45: BURBUJA DE LAVA que revienta (salpicadura): corona de gotas rectangulares que saltan hacia fuera y arriba, caen con gravedad, y un disco plano en la superficie / ejecutor: cliente (DragonBloodBlock.animateTick, BattleFx) / forzar: mirar una grieta de Dragon Blood
- `ringTick`: DPB mod 1.0.47: el suelo de cada tramo: si el chunk no esta cargado o no hay suelo, se usa el del ultimo tramo con suelo (o la altura del paquete): el muro ya no desaparece / ejecutor: cliente (onTick) / forzar: /dpbvfx firering 0 64 0 72 14 b04cff 200
- `ringDraw`: Dos capas de paneles tangentes al anillo: atras alta y tenue, delante mas baja y brillante; cada tramo con su fotograma.
- `ringFlames`: DPB mod 1.0.47: LLAMAS ANIMADAS del muro (flame_anim, 16 fotogramas): 2 filas de lenguas de pie a lo largo del anillo con olas de altura que lo recorren, base caliente casi blanca y banda de brillo en el suelo; solo las cercanas a la camara / ejecutor: cliente (ringDraw) / forzar: /dpbvfx firering 0
- `flareTick`: DPB mod 1.0.22: LLAMARADAS del anillo de Set of Fools: cada 2-4 s sale una del muro que cruza la isla en arco alto (40-55 bloques) girando sobre si misma y cae en el lado opuesto con un estallido de brasas. Solo visual. Ejecutor: cliente (ringTick). Forzar: aparecen solas con el anillo (/dpbvfx fire
- `promTick`: DPB mod 1.0.34: PROTUBERANCIAS SOLARES en el borde de la llama morada de Set of Fools: bucles de plasma con los dos pies en el muro (8-22 bloques de separacion), que crecen, se mantienen con plasma corriendo por ellos y se apagan; 1 de cada 3 entra en erupcion (la cima se suelta y sube soltando bras
- `promPos`: DPB mod 1.0.34: punto s (0..1) del bucle p; off = separacion lateral del filamento. Ejecutor: promTick/promDraw.
- `promDraw`: DPB mod 1.0.34: 5 filamentos trenzados (glow) por bucle, nucleo blanco y nudos de plasma que corren de un pie al otro.
- `flarePos`: 1.0.22: punto del arco de la llamarada en s (0 = sale del muro, 1 = cae al otro lado).
- `flareDraw`: DPB mod 1.0.45: llamarada del anillo en 3D: tubo de fuego retorcido (Flame3D) de la cola a la cabeza a lo largo del arco, que gira sobre si mismo, con brillo en la cabeza / ejecutor: cliente (ringDraw) / forzar: /dpbvfx firering 0 64 0 72 14 b04cff 200
- `ribbon`: Cinta de cara a la camara por una lista de puntos (0 = cabeza). taper: ancho sqrt(f) y alpha cbrt como Fancy VFX.

### CpDeath

DPB mod 1.0.44: muerte vanilla del dragon de Chaos Prison antes de que caiga el huevo (punto 21). El servidor (compat/egg_drop) manda CPDEATH con el dragon; aqui se pone su dragonDeathTime 1..200 cada tick (DragonSkins dibuja la disolucion y los rayos vanilla) y, en 180-200, las explosiones vanilla. El dragon del servidor sigue vivo (sube 0,1 por tick en compat/seq_dragon_hold). DeathCine no arranca con esta muerte (active). Ejecutor: cliente. Forzar: /execute as @e[type=ender_dragon,limit=1] run dpbhook cpdeath start.

- `handle`: DPB mod 1.0.44: empieza (count 1, ent = dragon) o corta (count 0) la muerte / ejecutor: cliente (ClientVfx.onPayloads)
- `active`: true = este dragon esta en la muerte de Chaos Prison (rayos en DragonSkins; DeathCine no se dispara).

### CpLasers

DPB mod 1.0.53: laseres de la Chaos Prison hechos desde cero (texturas propias cpl_* de kit/tools/gen_cplaser.py): 31 orbit (1.0.54) los laseres que giran (TRU.E a7/a13 y 34 LASER): linea roja fina cpl_line; al alcanzar a un jugador, laser grueso dorado de beams recursos (TexBeams.goldBeam) y estallido. servidor dice que cruza a un jugador (a 2, tex = punto del choque) se calienta: crece al laser grueso animado y estalla en el choque (destello, ondas y chispas); al dejar de tocarlo se enfria y vuelve a la linea. 32 dlaser el laser que dispara el dragon (cpn/lz_beam, a23): rojo grueso que sale de la boca y se alarga hasta el choque, con capas que corren en sentidos contrarios, latido, destellos en la boca y en el choque, ondas, chispas y charcos de lava morada solo donde choca (TexBeams.poolAt). 33 hzray (1.0.56) los 12 rayos de la jaula que giran alrededor del centro (tick_entities/hazards/thunder): la misma linea fina (con su color) y, al tocar a un jugador (columna de 3x3 en el servidor), el laser grueso dorado de beams recursos. Clave = ejecutor + b (0/1 para los 2 de TRU.E). Ejecutor: cliente. Forzar: /dpb attack cp/a4 (orbit) y /dpb attack cp/a23 (dlaser).

- `init`: DPB mod 1.0.53: se apunta al repartidor del cliente / ejecutor: cliente (Intro.init) / forzar: -
- `add`: DPB mod 1.0.53: alta o refresco de un laser (misma clave, tipo y b: se mueve con interpolacion y se alarga la vida) / ejecutor: cliente (AttackLines.add) / forzar: /dpbvfx lines orbit|dlaser ...
- `onTick`: DPB mod 1.0.53: un tick: calor de los orbit, chispas, ondas y charcos del dlaser donde choca / ejecutor: cliente / forzar: los ataques
- `cutSparks`: DPB mod 1.0.57: laser grueso encendido: orbit mientras toca; hzray hasta 4 s despues del ultimo toque / ejecutor: cliente / forzar: los ataques DPB mod 1.0.58: chispas pixeladas que saltan del corte del rayo en el suelo (hacia los lados y atras) y brasas que suben detras (las del pilar de luz de 1.0
- `trailBeam`: DPB mod 1.0.68: rayo que lleva el rastro ftKey: rayo de la jaula (su clave) o laser que orbita el dragon (-1000000 - clave) / ejecutor: cliente / forzar: -
- `trailHeat`: DPB mod 1.0.68: calor del laser grueso (0 linea fina, 1 grueso color fuego) para el rastro / ejecutor: cliente (ClientVfx) / forzar: -
- `trailFoot`: DPB mod 1.0.68: pie del laser tal como se dibuja este fotograma (para que el rastro salga pegado a el, no adelantado) / ejecutor: cliente (ClientVfx.fireTrailsDraw) / forzar: -
- `colorOf`: DPB mod 1.0.63: color del rayo de la jaula (para su aura de rastro); morado si no esta / ejecutor: cliente (ClientVfx.fireTrailsDraw) / forzar: -
- `groundOf`: DPB mod 1.0.59: pie del rayo de la jaula (para la llamarada si su entidad no esta en el cliente) / ejecutor: cliente (ClientVfx.fireTrailTick) / forzar: -
- `zap`: DPB mod 1.0.60: crea un rayito en zigzag que sale de la linea fina a una altura al azar (a veces con una rama) y dura 2-4 ticks / ejecutor: cliente (onTick) / forzar: automatico en Chaos Prison
- `zapsDraw`: DPB mod 1.0.60: dibuja los rayitos (brillo del color del rayo + nucleo blanco) pegados al pie actual del rayo / ejecutor: cliente / forzar: -
- `onRender`: DPB mod 1.0.53: dibuja los laseres y las ondas / ejecutor: cliente (despues de las particulas) / forzar: los ataques
- `orbit`: DPB mod 1.0.54: laser que gira (31), rehecho: una linea fina roja (textura cpl_line, como "beam recursos 3") con gotas que corren; al alcanzar a un jugador aparece el laser grueso dorado de "beams recursos" (TexBeams.goldBeam, con circulos magicos) y estalla en el choque; al dejar de tocarlo vuelve 
- `dlaser`: DPB mod 1.0.54: laser del dragon (32), rehecho como el rojo de "beam recursos 3" desde que sale: linea roja ancha con nucleo blanco y gotas que corren (cpl_line), halo rojo, rayas de salida en la boca (cpl_muzzle) y estrella en el choque (cpl_star); se alarga en 5 ticks. Las particulas del choque y 
- `strip`: DPB mod 1.0.53: cinta de cara a la camara de a a b; con tile > 0 la textura se repite cada tile bloques y corre scroll tiles (un trozo por tile); con tile 0, una sola pieza / ejecutor: cliente / forzar: cualquier laser de aqui.
- `board`: DPB mod 1.0.53: cuadro de cara a la camara (lado s, giro rot) / ejecutor: cliente / forzar: cualquier laser de aqui

### DeathCine

DPB mod 1.0.2g: MUERTE CINEMATOGRAFICA del dragon, toda en el cliente. DPB mod 1.0.29: rehecha (guion de 20 s, camara guionizada con Cinema.script): - 0-40 SIGUE AL DRAGON: la camara lo rodea de cerca mientras revienta por dentro. - 40-80 TORRES: 2 planos, cada uno a una torre que revienta (el servidor las rompe en el mismo orden y ticks: DeathBroadcast.TOWER_AT, Pillars.wreckPlan); las demas revientan en los planos siguientes. - 80-130 PLANO LEJANO acostado (roll) que se aleja despacio; ondas expansivas que llegan al borde de la isla. - 130-190 CENITAL: la isla vista desde arriba, la camara gira alrededor del dragon y baja hasta su altura. - 190-218 FRENADA: se aleja frenando; las ondas se paran y vuelven hacia dentro. - 218-356 AGUJERO NEGRO (7 s): el dragon se desploma en un agujero negro gigante que crece (horizonte, anillo de fotones, disco de acrecion morado, chorros de plasma, rayos cada vez mas seguidos, materia en espiral) con distorsion: Lens (postproceso propio) sin pack de shaders; con Iris, lente de geometria (anillo de Einstein) y el bloom del pack. - 356-400 EXPLOSION: el agujero se encoge y estalla; la camara se aleja a 1000 bloques mientras cientos de destellos, estelas a la velocidad de la luz y ondas consumen la isla; la luz alcanza la camara y todo queda blanco. - BLANCO: el servidor pone a cada jugador en el suelo mirando al cielo; suena Ascent y el blanco (con brillo en el mundo para el bloom de los shaders) se disuelve en 10 s mientras llueve la experiencia (DeathBroadcast). DPB mod 1.0.30: tomas de torres cercanas e inclinadas (y ya no se pierden si el cliente empieza antes del paquete), agujero negro casi entero en 1,3 s con el sonido del usuario (tono y volumen suben), sonidos propios (gen_sfx.sh), las ondas vuelven a salir al estallar, destello blanco del golpe final y blanco final uniforme (cubo, sin disco redondo) que se va a la vez que la pantalla. Ejecutor: cliente (paquete DEATHCINE) / forzar: matar al dragon (/dpb skip roar y golpearlo)

- `running`: DPB mod 1.0.30: true mientras dura la muerte (RoarFx quita su blanco) / ejecutor: cliente
- `start`: DPB mod 1.0.30: si el cliente ya la habia empezado al ver morir al dragon (antes de llegar el paquete) se quedaba sin torres y sin sus 2 tomas: ahora el paquete le pone las torres / ejecutor: cliente (paquete DEATHCINE) / forzar: matar al dragon
- `shot`: DPB mod 1.0.29: plano de la camara en el tiempo t (ver cabecera) / ejecutor: Cinema.script / forzar: matar al dragon
- `bhShot`: Agujero negro: casi a ras de suelo, mirandolo desde abajo, acercandose un poco y apartandose al final.
- `blastDist`: Distancia de la camara al nucleo durante la explosion (rapido al principio, frenando hasta FAR).
- `novaR`: Radio de la luz de la explosion: alcanza a la camara justo antes de acabar.
- `bhR`: Radio del horizonte: crece desde el colapso, se encoge antes de estallar.
- `white`: Blanco de la pantalla (0..1): la luz alcanza la camara, se queda y se disuelve en FLASH_OUT.
- `skip`: DPB mod 1.0.28: salta al final del guion de muerte: queda el blanco que se disuelve con el jugador ya en el suelo / ejecutor: cliente (CineSkip) / forzar: saltar la cinematica de muerte
- `sfx`: DPB mod 1.0.30: sonido propio dke:&lt;id&gt; (sounds.json) / ejecutor: cliente
- `onTick`: DPB mod 1.0.29: busca un dragon moribundo nuevo (si no llego el paquete) y avanza el guion: efectos y sonidos de cada parte / ejecutor: cliente / forzar: matar al dragon
- `dragonFx`: 1.0.2g: lo de siempre mientras el dragon sigue ahi: ondas, chispas, explosiones moradas y esquirlas de alma.
- `frag`: Trozo de la isla (2-6 bloques) que se desprende cerca del borde y sale despedido por la onda.
- `fragAt`: DPB mod 1.0.29: posicion de un trozo: desde el colapso cae al agujero negro acelerando y en espiral / ejecutor: cliente / forzar: matar al dragon
- `explode`: Explosion morada: destello, chispas, humo morado, particulas de Minecraft y un punado de estrellas gemini.
- `addType`: Brillo aditivo; con un pack de shaders, translucido (el aditivo se ve mal con Iris) y el pack le pone su bloom.
- `rays`: Rayos de luz que salen del centro: cada vez mas y mas largos, giran despacio, blancos en el centro y morados en la punta.
- `ring`: Anillo (textura ring) de radio r con normal n, centrado en o (relativo a la camara).
- `onRender`: DPB mod 1.0.29: todo lo de la muerte en el mundo (dragon, ondas, agujero negro, explosion, brillo del blanco); a mas de ~450 bloques se dibuja encogido hacia la camara (se ve igual y no lo recorta el plano lejano) / ejecutor: cliente / forzar: matar al dragon
- `lens`: DPB mod 1.0.29: distorsion de pantalla del agujero negro y de la onda de la explosion (Lens; sin pack de shaders) / ejecutor: cliente / forzar: matar al dragon
- `island`: Silueta de la isla vista de lejos (los chunks de verdad dejan de verse a mas distancia que la de renderizado).
- `waves`: Ondas: las del dragon, las grandes (hasta el borde de la isla; con el tiempo de ondas, que se frena y se invierte) y las que caen al agujero.
- `blackHole`: DPB mod 1.0.29: agujero negro gigante en 3 pasadas: (1) halo, chorros de plasma, rayos y la mitad trasera del disco y de la materia que cae; (2) horizonte negro; (3) mitad delantera, anillo de fotones y anillo de Einstein (la parte de atras del disco que la gravedad dobla por encima y por debajo) / 
- `disk`: Disco de acrecion: anillos que giran mas deprisa por dentro, blanco-rosa en el borde interior y morado oscuro fuera, con grumos.
- `einstein`: Anillo de Einstein: la parte trasera del disco vista por encima y por debajo del horizonte, doblada por la gravedad.
- `faceRing`: Anillo de cara a la camara (textura band): radio r y ancho w; si dir no es null, brilla mas en esa direccion y en la contraria (potencia pw).
- `jets`: Chorros de plasma por los dos polos: cada vez mas largos, con nudos que salen disparados y una funda morada.
- `bolts`: Rayos que salen del agujero: quebrados, nacen de golpe y se apagan en unos ticks.
- `spiral`: Materia que cae en espiral hacia el horizonte por el plano del disco (delante o detras segun la camara).
- `nova`: DPB mod 1.0.29: supernova del agujero negro: esfera de luz que llega hasta la camara, cientos de destellos, estelas a la velocidad de la luz, ondas en muchos planos y el disco de acrecion que sale disparado / ejecutor: cliente / forzar: matar al dragon
- `bloom`: DPB mod 1.0.30: ahora es un cubo blanco uniforme alrededor de la camara (sin el disco redondo que se quedaba al desvanecerse) con la misma curva que el blanco de la pantalla: todo se va a la vez; con shaders el pack le pone bloom al cielo / ejecutor: cliente
- `onBlocks`: DPB mod 1.0.27: bloques de verdad de los trozos de isla (girando), en la fase de entidades.
- `quad`: Cuadro de lado "s" centrado en o con ejes a y b.
- `seg4`: Cuadrilatero p0-p1 (borde interior, v=0) y p2-p3 (exterior, v=1): con la textura band queda una banda suave.
- `onGui`: DPB mod 1.0.29: pantalla: un instante oscuro antes de estallar, tinte morado mientras la luz se acerca, blanco total cuando alcanza la camara; se queda FLASH_HOLD y se disuelve en FLASH_OUT (10 s) con el jugador ya en el suelo / ejecutor: cliente / forzar: matar al dragon

### DeathVfx

DPB mod 1.0.6: efectos del DEATHSTRIKE. <ul> <li>Lasers: rojo casi rosa intenso (nucleo blanco-rosa, cuerpo rojo-rosa, halo ultravioleta, helice de pixeles) y negro (nucleo negro opaco con el mismo halo rojo/ultravioleta); chispas rojas y ultravioleta en el impacto.</li> <li>Marcas de suelo (1.0.17, Route): la ruta exacta de cada laser pegada al relieve; se borra por donde ya paso.</li> <li>Kanji 死 en el cielo dibujado trazo a trazo con lineas, dentro de dos anillos de runas que giran.</li> </ul>

- `pal`: DPB mod 1.0.28: el laser de barrido de la Chaos Prison (magenta) ya no es de un solo color: pareja complementaria de Duo que cambia cada 4 s / ejecutor: cliente / forzar: /dpb attack cp/all_a
- `line`: estilo: 0 cinta, 2 laser (+ 4 si es negro, + 8 violeta, + 16 magenta); ent liga el laser a una entidad o ruta (interpolado)
- `surface`: 1.0.8: el laser llega hasta la superficie de verdad: desde poco antes del final del servidor avanza hasta el primer bloque solido o liquido (hasta 40 bloques mas); antes se cortaba en el aire sobre la fuente (parecia un techo invisible).
- `impactTick`: DPB mod 1.0.30: impacto del laser contra la superficie (todos los laseres de DeathVfx: DEATHSTRIKE, GHASTMINE, barridos de las torres): deja una quemadura fundida que se enfria por donde pasa, ondas planas cada 5 ticks, trozos del color del bloque tocado y chispas que saltan en abanico / ejecutor: c
- `scorchDraw`: DPB mod 1.0.30: dibuja las marcas de impacto: brillo fundido (blanco -> color del laser -> brasa) y ondas planas / ejecutor: cliente (draw)
- `flat`: Cuadro horizontal centrado en c (textura glow: disco suave).
- `rune`: Runa al azar (2-4 trazos entre los puntos de una rejilla de 3x3).
- `planeLine`: Linea plana dentro del plano de normal n.
- `ribbon`: Cinta que mira a la camara alrededor de su eje.
- `ringFlat`: Anillo plano de pixeles (horizontal).
- `pixelHit`: 1.0.17: impacto pixelado: celdas de 0,3 bloques pegadas a la rejilla del mundo que saltan de color 10 veces por segundo, con una onda cuadrada que sale del centro.

### Debris

DPB mod 1.0.18: trozos de bloque de verdad (con su textura) que saltan, giran, rebotan una vez y encogen al final: grietas del Final Roar y torres que revientan al morir el dragon. Solo visual, con tope de piezas.

### DragonSkins

Modelos y texturas del dragon por fase, sin ETF/EMF (DPB 1.0). Lee lo que ya trae el resourcepack (carpeta optifine): <ul> <li>"... Prison" (Chaos Prison): modelo dragon2.jem (Ender Dragon Reborn) con dragon2.png.</li> <li>"... Prime" / "... Roar": modelo vanilla con dragon3.png (Better Enderdragon).</li> </ul> El .jem se convierte a ModelPart con las reglas de OptiFine: cada parte raiz cuelga del pivote de la parte vanilla que sustituye (asi la animacion vanilla la mueve), translate y cajas con los ejes de invertAxis invertidos, hijos relativos.

- `render`: Sustituye EnderDragonRenderer.render (todas las fases: las alas siempre con volumen); false = que dibuje el vanilla.
- `primeModel`: Modelo vanilla con las membranas de las alas de 1 pixel de grosor (en vanilla son planos sin grosor).
- `wing`: Ala vanilla (hueso + membrana) con la membrana gruesa; la punta igual, como hija.

### Duo

DPB mod 1.0.28: parejas de colores complementarios para los laseres, pilares y jaula de la Chaos Prison (y el laser de TRU.E): en vez de un solo morado, cada efecto pasa despacio de una pareja a otra y usa los dos colores a la vez. Ejecutor: cliente. Forzar: /dpb attack cp/all_a (Chaos Prison) o mirar la jaula en la fase 1.

- `at`: DPB mod 1.0.28: color k (0 o 1) de la pareja en la posicion x (una unidad por pareja, con la mitad del tiempo quieta) / ejecutor: cliente / forzar: ver cabecera
- `pal4`: DPB mod 1.0.28: paleta de 4 (principal, medio, nucleo, halo) para DeathVfx con la pareja en x / ejecutor: cliente / forzar: ver cabecera
- `comp`: DPB mod 1.0.33: complementario de c (tono girado 180 grados, misma saturacion y brillo) / ejecutor: cliente (AttackLines) / forzar: cualquier /dpbvfx lines de los ataques nuevos (inkx, charge, crown, zap, atom, uiring)

### EndAtmosphere

Ambiente del End (DPB 1.0): niebla morada (1.0.2g: solo en la raid y la Chaos Prison, se apaga despacio al liberarse el dragon: fog), agua morada por dentro y, en el jardin tranquilo (sin dragon), particulas sueltas.

- `fog`: 1.0.2g: la niebla morada va hacia "to" en "ticks" ticks (lo mandan las funciones con /dpbvfx fog).
- `onFog`: Neblina suave: empieza a un tercio de la distancia de vision.
- `onRenderMob`: Los mobs de efecto invisibles no dibujan nada (ni el aura de creeper cargado, ni el contorno del brillo del shulker del ojo de los descansos).

### ExplosiveCompat

DPB mod 1.0.2h: explosiones del mod Explosive Enhancement (MIT) si esta instalado (su API publica ExplosiveApi, por reflexion: no hace falta para compilar ni para jugar). Sin el mod, explosion vanilla grande.

- `boom`: 1.0.2h: explosion de potencia "power" (4 = TNT) en el cliente, visible desde lejos.

### EyeWheel

DPB mod 1.0.21: la rueda es un engranaje 3D y el ojo es el ojo de ender del juego (ItemSprite). DPB mod 1.0.20: EYE DASH del cofre de ender sin bloques: ojo de ender de luz (dpbvfx spin ... eye) y rueda de luz (dpbvfx spin ... eyewheel) con aro, 4 cuadrados que giran (los que antes eran de obsidiana), radios y el ojo en el centro. Mientras carga, orbes de todos los colores vuelan hacia la rueda y la hacen crecer hasta su tamano (grow de 0 a 1, lo manda dpb.vfx.SpinTracker). Todo sale de la edad: sin estado por orbe. Lo llama ClientVfx.spinsDraw. Forzar: /dpbhook chest eye (o feye)

- `eye`: DPB mod 1.0.21: ojo de ender del juego (sprite 2D de 1 pixel de grosor, ItemSprite) con halo verde y 4 estrellitas que lo rodean. Ejecutor: cliente (spin eye y centro de la rueda). Forzar: /dpbhook chest eye
- `wheel`: DPB mod 1.0.21: rueda = engranaje 3D vertical en su rumbo (dos caras dentadas con grosor, aristas entre ellas, buje y radios) que gira; grow: 0..0.15 se forma (los dientes llegan volando), 0.15..1 carga y crece con los orbes, 1 entera. Ejecutor: cliente (spin eyewheel). Forzar: /dpbhook chest eye|fe

### Flame3D

DPB mod 1.0.45: LLAMAS EN 3D (como la rueda del eye spin dash: geometria de verdad, no sprites de cara a la camara). Una lengua es un tubo retorcido (anillos a lo largo de un camino que se mece) en 3 capas aditivas: color, caliente y nucleo blanco; cada cara brilla segun mira a la camara, asi el tubo se ve redondo y con volumen desde cualquier lado. La usan AttackLines (lines flare), TowerFx (torres), ClientVfx (llamaradas del anillo) y BattleFx (Dragon Blood). Se dibuja en un buffer aditivo (ClientVfx.spriteType("glow", false, true)).

- `tube`: DPB mod 1.0.45: tubo a lo largo de p con radio r; color de hot (base) a col (mitad) a dark (punta); se apaga en la punta y aparece en la base / ejecutor: cliente (dibujo) / forzar: /dpbvfx lines flare ~ ~ ~ 7 1.2 ff5a00 16
- `tongue`: DPB mod 1.0.45: lengua de fuego: sale de base hacia dir (len de largo, w de ancho), se mece y palpita; 3 capas (color, caliente y nucleo blanco) / ejecutor: cliente / forzar: /dpbvfx lines flare ~ ~ ~ 7 1.2 ff5a00 16
- `layers`: DPB mod 1.0.45: las 3 capas de una lengua sobre un camino cualquiera (TowerFx, BattleFx).
- `shape`: Perfil de la lengua: base algo estrecha, ancha al 12 % y punta fina.

### GardenMusic

Musica del jardin tranquilo (DPB 1.0): ascent en bucle. Entra con fundido; poco antes de acabar arranca otra copia que entra mientras la anterior se funde, asi el bucle no se nota. Al apagarse (empieza la invocacion) o salir del End se funde a silencio.

- `once`: DPB mod 1.0.29: Ascent una vez (con fundido) desde el blanco final de la muerte del dragon, aunque el servidor no haya encendido el ambiente; si luego lo enciende sigue en bucle, si no se apaga sola al acabar la pista / ejecutor: cliente (DeathCine) / forzar: matar al dragon

### GlassCeiling

DPB mod 1.0.10: techo de cristal invisible que el huevo rompe al explotar en el cielo (/dpbvfx figure <ent> ceiling <radio> 0 <vida>, desde si/boom). Las grietas se extienden desde el golpe, el techo se parte en trozos que caen girando por la isla y al tocar el suelo se hacen anicos que rebotan y se apagan. Solo visual: ni dano ni bloques. Todo el movimiento se calcula con el tiempo (sin estado por trozo). 1.0.11: mas grande, con menos trozos y mayores, y bloom en los contornos. 1.0.12: efecto de cine 3D: cada contorno se separa en rojo y celeste, con hilo blanco donde coinciden. Forzar: /function dke:force/summon_intro

- `Shard`: Triangulo de cristal: c = centro respecto al golpe, v = esquinas respecto al centro, land = ticks de caida hasta el suelo.
- `stopAll`: DPB mod 1.0.28: quita el techo de cristal / ejecutor: cliente (CineSkip) / forzar: saltar la invocacion
- `build`: Telarana de grietas: anillos con esquinas movidas al azar; cada celda son 2 trozos. Ademas, esquirlas pequenas.
- `crumbs`: Anicos del trozo i: saltan al romperse contra el suelo, rebotan una vez y se apagan.
- `bloom`: Halo de un borde: luz en la linea que se degrada a los lados hasta nada (2 capas: resplandor ancho y otro mas junto).

### Intro

DPB mod 1.0.2d: invocacion del dragon dibujada por el mod (antes miles de comandos de particulas por jugador). Todo va en un plano de frente a la camara, pegado al huevo dke.si.e (con su posicion de respaldo si el cliente aun no lo tiene): - ojo del vacio (void_eye.png: iris redondo, pupila de estrella, corona que se degrada) con halo suave; - circulo arcano (estilo circulos de transmutacion / Evangelion): anillo principal y anillo interior con bandas de letras que giran despacio en sentidos contrarios, estrella interior que se transmuta (pentagrama, hexagrama, heptagrama, octagrama), 3 circulos menores que orbitan y aparecen/crecen/se encogen con simbolos que cambian, y circulos pequenos por fuera con su propio ciclo. Nada palpita: solo gira, crece y se encoge; - alas (1.0.9: de plumas, las dibuja IntroFx) que salen cuando el circulo se cierra y suben dejando estelas en las puntas, con un cilindro de luz; los dragones del inicio, la luz del huevo y las esferas tambien estan en IntroFx; - onda de la explosion: anillos concentricos hasta el horizonte con ondas de eco detras.

- `stopAll`: DPB mod 1.0.28: apaga ojo, alas, figuras y estela de la invocacion / ejecutor: cliente (CineSkip) / forzar: saltar la invocacion
- `eye`: "at" = posicion de la entidad al mandar el paquete (en el cliente puede no existir aun).
- `figure`: /dpbvfx figure: "wing" = alas ("scale" = tamano, "life" ticks); 1.0.9: "dragons" = 2 dragones del inicio, "eggfx" = luz bajo el huevo y esferas; 1.0.10: "ceiling" = techo de cristal de radio "scale"; 1.0.11: "rays" = rayos de luz del suelo en un radio "scale".
- `prison`: Sigilo de Chaos Prison: mira al jugador local (horizontal) y no gira con la camara.
- `onGui`: Fogonazo de la explosion: la pantalla se llena de luz (como mirar al sol) y se apaga en medio segundo.
- `cycle`: Envolvente de un elemento que vive en ciclos de "period" ticks: crece al empezar y se encoge al acabar.
- `drawPrisonEyes`: 1.0.2i: los ojos van dentro de los circulitos de las 5 puntas de la estrella del sigilo de Chaos Prison y giran con ella (mismos calculos que drawPrison): aparecen con los circulitos y se van con el sigilo.
- `drawEye`: pass 0 lineas y halo, 1 runas (banda principal), 2 letras (anillo interior y circulos menores), 3 simbolos, 4 ojo. Cuando salen las alas todo el circulo se cierra hacia el centro y el ojo queda pequeno como corazon de las alas.
- `cLine`: Linea de luz de color: brillo ancho del color + nucleo casi blanco.
- `poly`: Poligono que se dibuja solo: "f" 0..1 es la parte ya trazada (lado a lado). step 2 = estrella {n/2}.
- `arc`: Circulo que se traza desde arriba como una aguja de reloj.
- `drawPrison`: Sigilo de la prision (intro de Chaos Prison), de frente al jugador. Se traza solo (aro, pentagono, estrella de 5 puntas, circulos, X de la prision), gira despacio y cada vez mas rapido; en los ultimos 24 ticks late, se ilumina y se cierra hacia el centro; al acabar, fogonazo. pass 0 lineas, 1 runas,
- `wingWorld`: Punta del dedo mas alto de un ala en el mundo (para la estela), en el plano de frente a la camara.
- `drawTrails`: Estelas de las puntas de las alas al subir: dos hilos de luz que se apagan despues.
- `ribbon`: Cinta 3D de "a" a "b" (relativas a la camara) de cara a la camara.
- `drawPillar`: Cilindro de luz tenue (radio 6) hasta el cielo: aparece suave al subir y se apaga despues de la explosion.
- `flare`: 1.0.2h: destello de estrella en el centro de la explosion (idea de los destellos del mod The Shooting Star, hecho aqui): nucleo blanco, halo morado y 8 rayos finos (4 largos en cruz, 4 cortos en diagonal) que giran muy despacio y se apagan en ~2 s.
- `annulus`: Anillo horizontal de radio r y ancho w; la textura glow se lee de canto (v a lo ancho) para dar bordes suaves.
- `bill`: Rectangulo w x h de frente a la camara (l = izquierda, u = arriba), centrado en (x,y,z), franja v0..v1.

### IntroFx

DPB mod 1.0.9: partes nuevas de la intro de la invocacion, con las siluetas de los dibujos del usuario (texturas intro_*.png, generadas por kit/tools/gen_intro.py: cada etapa dibujada se interpola con la siguiente): - "dragons" (1.0.10: t-28 a 41, 70 ticks; en lugar de la espiral de particulas): 2 dragones de luz, uno a cada lado, que brotan del suelo, se forman por etapas y vuelan en arco al punto negro del centro, donde sale el huevo; - "eggfx" (t42-341): resplandor celeste, naranja, verde y amarillo (1.0.28: en el hueco del portal, con lineas largas que suben) y 2 esferas sin estela que caen en espiral (t178) y lo orbitan; - alas de plumas (1.0.11: redibujadas pluma a pluma; intro_wing_hi = ala abierta en alta resolucion): crecen por fotogramas, climax con venas y bordes de color, haces de luz como el sol entre las nubes, y gran aletazo al subir. 1.0.28: salen encogidas, se estiran en el climax y un solo aletazo las sube. - "rays" (1.0.11: t-28 a 341): rayos finos de colores que brotan del suelo por toda la isla. 1.0.12: al subir, las alas se separan en rojo y celeste (cine 3D); huevo, llaves y cofre en IntroRelics. Forzar: /function dke:force/summon_intro

- `onGui`: Climax de las alas: la escena se ilumina un instante (mas suave que el fogonazo de la explosion).
- `stopAll`: DPB mod 1.0.28: apaga dragones de luz, luz del hueco y rayos del suelo / ejecutor: cliente (CineSkip) / forzar: saltar la invocacion
- `dragons`: at = punta del pincho; 1.0.11: salen a los lados del pincho, centrados en el tal como lo ve el jugador local (17 bloques; si esta muy cerca, 11).
- `face`: Ejes {izquierda, arriba} de un plano de frente a la camara en o (relativo a ella); k 0 = vertical, 1 = mira del todo.
- `quad`: Rectangulo con esquinas (x0,y0) arriba-izquierda del dibujo y (x1,y1) abajo-derecha.
- `cell`: Un fotograma del dragon con la base en el origen del plano.
- `strip`: Cinta continua por los puntos (en el mundo), de cara a la camara; mul = ancho de la textura / ancho del cuerpo.
- `wind`: Lineas finas de viento que suben girando alrededor del cuerpo mientras se forma.
- `dragonSparks`: Chispas blancas: se condensan en el cuerpo al formarse y estallan cuando los dragones llegan al centro.
- `egg`: DPB mod 1.0.28: guarda el huevo y busca el hueco del portal bajando por la columna del anillo (el cuenco de bedrock); si no lo encuentra, 16 bloques bajo la punta / ejecutor: cliente (paquete "eggfx" de si/eye_on) / forzar: function dke:force/summon_intro
- `drawEgg`: DPB mod 1.0.28: la luz ya no esta en la punta de bedrock: sale del hueco del portal. Anillo de colores que palpita en el hueco, columna de luz suave alrededor del pincho, lineas largas que suben del anillo, ondas que se abren por el suelo y chispas (holeSparks) / ejecutor: cliente (IntroFx.onRender,
- `holeSparks`: DPB mod 1.0.28: chispas que suben del hueco del portal mientras esta la luz. DPB mod 1.0.34: en abanico y solo hasta un poco por encima del huevo (vida = altura / velocidad) / ejecutor: cliente (IntroFx.onTick) / forzar: function dke:force/summon_intro
- `orb`: Sitio de la esfera i respecto al huevo en el momento t: espiral que baja y se cierra hasta la orbita.
- `hue`: Color que recorre HUES: una unidad de x por color, con la mitad del tiempo quieto en cada uno.
- `rays`: "rays" (t-28 a 341): rayos finos que brotan del suelo en un radio r, suben un poco y se apagan.
- `shaft`: 1.0.12: rayo vertical de low a top: rectangulo del mismo ancho (2*w) de abajo a arriba y bordes limpios; solo se apaga hacia la punta.
- `shaft`: DPB mod 1.0.34: haz inclinado: (ox, oz) = desplazamiento horizontal por bloque de altura (abanico) / ejecutor: drawEgg / forzar: function dke:force/summon_intro
- `fold`: DPB mod 1.0.28: alas encogidas desde que aparecen hasta el climax (t276), donde se estiran de golpe en 6 ticks / ejecutor: cliente (drawWings, tip) / forzar: function dke:force/summon_intro
- `bend`: Punto del dibujo del ala (pixeles desde la raiz: x hacia fuera, y hacia arriba) doblado por el aleteo: la punta gira mas. DPB mod 1.0.28: fd = pliegue: el ala se encoge pegada al cuerpo con las puntas hacia abajo / ejecutor: cliente / forzar: summon_intro
- `tip`: Punta alta del ala en bloques {hacia fuera, hacia arriba} (para las estelas de la subida).
- `wingCell`: Un fotograma o capa del ala en malla de 10x10. r -1: entera; -2: solo una banda de luz que corre de la raiz a las puntas; si no, se revela desde la raiz.
- `pulse`: Pulso de las venas: banda estrecha que sale de la raiz cada 1,4 s.
- `wingAxes`: Plano de las alas (c = centro relativo a la camara): fijo al este; al subir se vuelve hacia quien mira desde abajo.
- `drawWings`: DPB mod 1.0.50: alas sin los ojos de 1.0.47-1.0.49 / ejecutor: cliente / forzar: function dke:force/summon_intro
- `sun`: Luz del climax, como el sol entre las nubes: brillo previo, haces en abanico hacia los lados y arriba, y resplandor que queda.
- `beam`: Haz de luz: nace estrecho en el centro, se abre y se apaga a lo lejos (3 tramos).
- `gusts`: Viento de cada golpe de alas: lineas blancas y magenta que salen hacia abajo y hacia fuera.

### IntroRelics

DPB mod 1.0.12: lo que sube con las alas en la invocacion (t320-341): el huevo, las 2 llaves de Chaos Prison (naranja y celeste) girando a sus lados y un cofre de ender debajo. Las llaves y el cofre aparecen con un destello antes del gran aletazo, suben dejando estela y desaparecen en la explosion que rompe el techo. Efecto de cine 3D (split): copia roja a un lado, celeste al otro y blanco donde coinciden. El huevo del servidor se vuelve aire en t327 (si/p2) y lo dibuja esta clase, porque las alas suben 100 bloques mas que la entidad. Sin renderizador de bloques ni items (Sodium/Iris): cajas propias con las texturas de Minecraft, ordenadas de lejos a cerca. Forzar: /function dke:force/summon_intro

- `split`: Separacion de las copias roja y celeste, en bloques: crece al subir y da un tiron fuerte justo antes de la explosion.
- `egg`: Capa del huevo (models/block/dragon_egg.json).
- `chest`: Caja de modelo de entidad con su despliegue de textura de 64x64 (u, v).
- `basis`: Ejes {x, y, z} de un objeto en el plano de las alas (z hacia quien mira), girado yaw e inclinado pitch para que se vea la tapa.
- `box`: Una caja con ejes e, centrada en c (relativo a la camara); solo las caras que miran a la camara. color < 0: con su textura; si no, silueta lisa.
- `stack`: Cajas apiladas en el eje y, de la mas lejana a la camara a la mas cercana (no se escribe profundidad).
- `key`: Llave i de cara a la camara, derecha, con un balanceo pequeno.
- `risen`: Subida de la entidad mas la extra del mod en el tick w de las alas.
- `spot`: Sitio de cada cosa respecto al huevo: 0 y 1 llaves (dan vueltas a su alrededor), 2 cofre.
- `draw`: at = entidad del huevo; l, u = izquierda y arriba de la camara. Se llama despues de las alas.

### IsleFall

DPB mod 1.0.27: pedazos del borde de la isla que caen en el Final Roar (IsleFallPayload, desde IslandBreak.edge). El pedazo se inclina hacia fuera sobre su bisagra, se suelta, cae al vacio girando y se va partiendo: los bloques se separan poco a poco y sueltan trozos y polvo. Todo se calcula con el tiempo en cada frame (movimiento suave). Solo visual. Forzar: /dpbhook island edgefall

- `add`: DPB mod 1.0.27: nuevo pedazo que cae / ejecutor: cliente (paquete islefall) / forzar: /dpbhook island edgefall
- `angle`: Posicion de la bisagra y giro del pedazo en el tiempo t.
- `energy`: DPB mod 1.0.30: capa de energia del Final Roar sobre la cara de arriba de un bloque que cae (coords del bloque) / ejecutor: cliente (render)

### ItemSprite

DPB mod 1.0.21: objetos de Minecraft dibujados como en la mano: sprite 2D con 1 pixel de grosor y a plena luz (el ojo de ender del EYE SPIN DASH y la espada de oro de los SPIKES del cofre). Lo usan EyeWheel y ChestFx. Forzar: /dpbhook chest eye|spikes

- `draw`: Dibuja st en c (relativo a la camara), girado con rot y de size bloques de lado.
- `billboard`: Mirando a la camara (como un objeto lanzado).
- `along`: Espada (su punta va en diagonal arriba-derecha en la textura) con la punta hacia dir y la cara lo mas de frente posible a la camara.

### LavaGlow

DPB mod 1.0.2h: BORDE LUMINOSO de la lava morada: donde la superficie de lava toca tierra se dibuja una franja de luz sobre la lava y un velo que sube un poco (como en la referencia del usuario). Cada segundo busca la lava cercana (secciones de chunk que la tienen, 3 chunks alrededor) y guarda los bordes; el dibujo es ligero.

- `wall`: 1.0.2i: el brillo solo va donde la lava toca un bloque solido de verdad (no en caidas al aire).
- `onTick`: 1.0.2h: cada 20 ticks recoge los bordes de la lava morada cerca del jugador (solo en el End).
- `onRender`: 1.0.2h: franja de luz sobre la lava pegada al borde (0,45 de ancho) + velo vertical de 0,7 que se desvanece hacia arriba.

### Lens

DPB mod 1.0.29: distorsion de pantalla (lente gravitatoria y onda de choque) con un postproceso propio (assets/dpb_ai/shaders/post/dpb_lens.json). Solo sin pack de shaders: con Iris + pack se salta (Iris cambia el pipeline) y queda la version de geometria que dibuja quien la pide (DeathCine). Cada frame hay que pedirla con set(); si no, se apaga. Si el shader falla al cargar se desactiva para toda la partida y no pasa nada mas. Ejecutor: cliente (DeathCine, agujero negro y explosion final). Forzar: matar al dragon.

- `init`: DPB mod 1.0.29: se apunta al repartidor del cliente / ejecutor: cliente (Intro.init) / forzar: -
- `set`: DPB mod 1.0.29: pide la lente este frame: centro en el mundo, radio del horizonte (bloques), fuerza 0..1, remolino, y una onda de radio waveR (bloques) con fuerza waveA / ejecutor: cliente (DeathCine.onRender) / forzar: matar al dragon
- `screenDist`: Distancia en pantalla (en alto de pantalla, con el ancho corregido) entre dos puntos en clip.

### MusicLoops

Temas en bucle (DPB 1.0). Las funciones relanzaban cada tema con playsound al pasar su duracion; si el stream tardaba en abrirse, el bucle quedaba con un hueco o empezaba tarde. Ahora el primer playsound abre el tema como bucle del motor de sonido (sin cortes) y los relanzamientos mientras sigue sonando se ignoran. stopsound lo para como siempre; /dpbvfx musicfade lo apaga poco a poco.

- `play`: true = lo gestiona MusicLoops (no hace falta el sonido normal).
- `stopped`: 1.0.14: llega un stopsound (id o src null = todos). El motor sigue dando por activo un tema parado hasta el tick siguiente: si en el mismo tick llegaba su playsound se ignoraba y la musica se quedaba cortada (entrada a Prime). Se olvida ya aqui.
- `onTick`: 1.0.14: un tiron largo (al aparecer Prime) vacia el stream y Minecraft suelta el canal: el tema quedaba mudo hasta el siguiente relanzamiento (minutos). Cada segundo se vuelve a abrir el que deberia sonar y no suena.
- `fade`: Apaga el tema "path" (dke) bajando el volumen en "ticks" ticks.

### OrbFx

DPB mod 1.0.42: orbes de energia dibujados por el mod (texturas orb_* de kit/tools/gen_orb.py, blanco tenido con el color). Estilos (count del paquete ORBFX): 1 STAR (estallido dorado con halo de arcoiris y chispas), 2 BUBBLE (esfera con borde brillante y anillo fino), 3 VORTEX (remolino de capas que giran con lenguas en el borde), 4 WISP (esfera con lenguas de energia que suben), 10 BURST (explosion de un golpe). Cada orbe tiene una clave (tex del paquete): otro paquete con la misma clave lo mueve o lo cambia; life 0 lo apaga. ent >= 0 = sigue a esa entidad (size2 = altura sobre ella). Lo usan: island.RaidChest (orbe que golpea al cofre), island.Relics (aura del fragmento y la estrella), el ojo del final de Set of Fools y ChestFairy (carga del cofre, draw directo). Ejecutor: cliente. Forzar: /dpbvfx orb <clave> <estilo> ...

- `handle`: DPB mod 1.0.42: paquete del servidor: crea, mueve, cambia o apaga (life 0) el orbe de esa clave / ejecutor: cliente
- `spr`: Cuadro de frente a la camara girado "rot" radianes.
- `wisp`: Lengua (orb_wisp) que sale del centro hacia el angulo "an" (en el plano de la pantalla), con base en r0.
- `draw`: DPB mod 1.0.42: dibuja un orbe. c = centro relativo a la camara; k = intensidad 0..1 (carga); fade = 0..1; life = vida total (para BURST). Ejecutor: cliente (OrbFx, ChestFairy). Forzar: /dpbvfx orb.

### PixelShots

DPB mod 1.0.5: proyectiles pixelados de los blazes de Crystal Raid (estilo de la referencia del usuario, colores por blaze): cabeza de cuadrados emisivos por capas con halo, cola de pixeles/chispas y explosion propia al impactar. Estilos: 0 FIRE BLAST (naranja), 1 BLUE SWIFT (azul, alargado), 2 SPLIT WAVE (media luna azul), 3 PINK SPARKS (rosa, destellos de 4 puntas), 4 EMBER SHOT (brasa pequena). Todo con el render propio (VfxBuffers): se ve con shaders (Iris).

- `shot`: Pegado a una entidad (ent != 0) o un fotograma suelto en (x, y, z) mirando a (dx, dy, dz).
- `hit`: Explosion/impacto del estilo en (x, y, z).
- `tick`: Cada tick: sigue a su entidad, calcula la direccion y suelta la cola.
- `side`: Vector lateral (perpendicular a d, horizontal si se puede).
- `draw`: Cabezas: capas de cuadrados emisivos (px) con halo suave (glow).

### QteHud

DPB mod 1.0.31: QTE en el cliente. Recibe el estado del servidor (QtePayload), lee las teclas del jugador segun sus controles (adelante, izquierda, atras, derecha, saltar, agacharse, atacar, usar) y las manda (QteKeyPayload); los clics del raton que pide el QTE se consumen (no pegan ni usan objetos). Dibuja en el centro-abajo: titulo, teclas (pulsan al tocarlas; en secuencia las hechas en verde y la actual brillando; hold se llena), contador de mash, barra de tiempo y el resultado (verde que crece / rojo que tiembla) con sonidos propios. DPB mod 1.0.70: titulo, texto bajo la barra (hint) y color propios de QteSpec. Ejecutor: cliente. Forzar: /dpbqte play @s mash w 60 12 dke:none dke:none

- `init`: DPB mod 1.0.31: se apunta al repartidor y a las entradas / ejecutor: DragonPrimeBattle (cliente) / forzar: arrancar el cliente
- `handle`: DPB mod 1.0.31: estado del servidor; al empezar suena y lee las teclas ya pulsadas; al acabar, sonido y animacion / ejecutor: cliente (red) / forzar: /dpbqte play
- `onKey`: DPB mod 1.0.31: tecla del teclado durante un QTE / ejecutor: cliente (InputEvent.Key) / forzar: pulsar W en /dpbqte play
- `onMouse`: DPB mod 1.0.31: clic durante un QTE; si el QTE usa ese boton, se consume / ejecutor: cliente (InputEvent.MouseButton.Pre) / forzar: clic en /dpbqte play @s press mouse.left 40 0 dke:none dke:none
- `onGui`: DPB mod 1.0.70: dibujo del QTE (+ titulo/hint/color de QteSpec) / ejecutor: cliente (RenderGuiEvent.Post) / forzar: /dpbqte play
- `mouse`: raton de 10x16 con el boton pedido encendido

### RaidFx

DPB mod 1.0.12: aparicion de los mobs de la raid sin particulas vanilla (/dpbvfx raid shot|fall|hit, desde raid/so_vfx, sp_go y sp_hit): la chispa que sale del cofre de ender (1.0.13; antes de la punta del pincho) y vuela a 8 bloques por tick, el rayo que cae sobre el sitio del mob (columna con nucleo blanco, halo y espiral) y el impacto (destello, ondas en el suelo y fragmentos de luz). Todo se calcula con la edad, sin estado por chispa. Forzar: /function dke:force/wave_skip

### RoarFx

DPB mod 1.0.30: THE FINAL ROAR: a quien se acerca al dragon suspendido (para el golpe final) se le pone la vista cada vez mas blanca; muy cerca baja un poco para que vea al dragon en el ultimo momento. Al empezar la muerte este blanco se quita y DeathCine pone a todos el mismo destello que se va en 10 ticks (los que solo aguantaban lo ven casi instantaneo). Ejecutor: cliente / forzar: /dpb skip roar y acercarse volando por el haz al dragon

- `tick`: DPB mod 1.0.30: blanco segun la distancia al dragon: nada a 34 bloques, 0,85 a 10, 0,55 pegado / ejecutor: cliente (tick)

### ShockFall

DPB mod 1.0.13: impacto hacia abajo de la onda expansiva de la invocacion (explosion del huevo, si/sw): chorros de luz en cono desde el centro, una lluvia de fragmentos que suelta el frente de la onda al pasar y 3 anillos de choque que bajan abriendose. Al llegar a la isla cada uno estalla contra el suelo (destello, onda y esquirlas). Solo visual. Todo sale de la edad, sin estado por fragmento. Forzar: /function dke:force/summon_intro

- `Drop`: a -> b: caida (respecto al mundo); born = tick en que sale; fall = ticks que tarda; solid = toca suelo.
- `ease`: Parte del camino recorrida: sale lanzado y acelera.

### TeLaser

DPB mod 1.0.57: laser TRU.E de la Chaos Prison, hecho desde cero (lines 34 "telaser", desde true_ending:boss/laser/init; ataques a4, a7 y a13). Referencias: capturas/rayo TE.png y rastro rayo TE.png. - Fluido: no espera a los paquetes del servidor; en cada fotograma sale del dragon con su posicion y su giro interpolados (la misma cuenta que la funcion: ^-3 ^ ^-5 con el giro horizontal y el haz hacia yaw-180 (b 0) o yaw (b 1)) y el choque se calcula en el cliente. El paquete solo dice que el laser sigue vivo (y sirve de respaldo si no se ve al dragon). - Haz magenta: brillo ancho, cuerpo con vetas que corren hacia fuera (tel_body, 2 capas en sentidos contrarios), nucleo blanco que parpadea (tel_core) y 2 filamentos en helice que giran; se alarga en 6 ticks; orbe en la boca (tel_orb + destello). - Choque: destello de 8 puntas (tel_star), nubes de humo rosa que crecen y suben (tel_smoke), chispas, trozos que caen y brasas. - Rastro: el punto de choque deja en el suelo una quemadura magenta con linea blanca (tel_burn) que se enfria y se apaga en 4 s. Clave = dragon (ejecutor) + b. Ejecutor: cliente. Forzar: /dpb attack cp/a7.

- `init`: DPB mod 1.0.57: se apunta al repartidor del cliente / ejecutor: cliente (Intro.init) / forzar: -
- `add`: DPB mod 1.0.57: alta o refresco (misma clave y b: alarga la vida) / ejecutor: cliente (AttackLines.add) / forzar: /dpbvfx lines telaser ...
- `ends`: DPB mod 1.0.57: boca y final del haz en este instante (pt = fraccion del tick) / ejecutor: cliente / forzar: -
- `onTick`: DPB mod 1.0.57: un tick: humo, chispas, trozos y rastro en el choque; envejece todo / ejecutor: cliente / forzar: los ataques
- `onRender`: DPB mod 1.0.57: dibuja el rastro, los haces, el choque y el humo / ejecutor: cliente (despues de las particulas) / forzar: los ataques
- `beam`: DPB mod 1.0.57: el haz (a = boca, b = final, hit = choque o null) / ejecutor: cliente / forzar: /dpb attack cp/a7
- `burns`: DPB mod 1.0.57: rastro quemado en el suelo (cinta plana por los puntos de cada laser) / ejecutor: cliente / forzar: /dpb attack cp/a7
- `strip`: cinta de cara a la camara en mosaico (tile 0 = una sola pieza) que corre con scroll

### TexBeams

DPB mod 1.0.51: rayos con textura (al estilo de capturas/beams recursos.png; texturas de kit/tools/gen_beam.py) y VFX de la Chaos Prison. Llegan por /dpbvfx lines (VfxPayload.LINES, count = tipo; AttackLines los pasa aqui): 21 rbeam laser 14 (rojo fino con bloom), siempre fino: los 2 laseres que giran alrededor del dragon (true_ending:boss/laser/init). 22 hbeam laser 16 (naranja ancho con vetas y circulo magico) que deja un rastro de charcos de lava morada donde choca (cpn/lz_beam, a23). DPB mod 1.0.52: antes el 11 en helice (y el 16 salia en rbeam al tocar a un jugador). 23 lava un charco de lava morada en el suelo (a = tamano, vida = ticks). 24 sboom sonic boom con la textura vanilla del warden: anillos cada bloque de p hacia el giro del ejecutor, a = largo. 25 aim mira de fijado del sonic boom del dragon (1.0.53): de p a la entidad que lo ejecuta; a = ticks hasta quedar fija. 26 cbeam rayo violeta de carga de una torre al dragon (a11: f1/rod_go). 27 pbeam rayo violeta vertical del cielo al suelo que sigue al ejecutor (rayos del dragon cargado, f1/bm_tick) y deja charcos. 28 rods anillo de 24 varas del End (objetos 3D) que brotan del suelo: a = radio, b = giro (grados) (Java PrisonAttacks.rods). 29 cross cruz de aviso en el suelo de brazos a (a17: f1/x4d_init): se ilumina desde las puntas hacia el centro. 30 tnt TNT animada que sigue al ejecutor (item_display vacio del disparo pasivo, f1/eye_fire): da vueltas, parpadea en blanco como la TNT encendida, brillo rojo, estela y humo; al desaparecer la entidad, estallido. Ejecutor: cliente. Forzar: execute as @p at @s anchored eyes run dpbvfx lines rbeam ^ ^ ^1 64 0 FFFFFF 20 (y el resto igual).

- `init`: DPB mod 1.0.51: se apunta al repartidor del cliente / ejecutor: cliente (Intro.init) / forzar: -
- `add`: DPB mod 1.0.51: alta o refresco (misma clave, tipo y b: se mueve con interpolacion y se alarga la vida) / ejecutor: cliente (AttackLines.add) / forzar: /dpbvfx lines rbeam|hbeam|lava|sboom|aim|cbeam|pbeam|rods|cross ...
- `tntTick`: DPB mod 1.0.51: la TNT sigue a su entidad: estela, humo y chispas rojas; si la entidad se va, estalla y se quita / ejecutor: cliente / forzar: /dpb attack cp/a19 (o esperar al disparo pasivo de la Chaos Prison)
- `tnt`: DPB mod 1.0.51: dibujo de la TNT (bloque 3D que da vueltas, parpadeo blanco, brillo rojo y estela) / ejecutor: cliente / forzar: lo de tntTick
- `poolAt`: DPB mod 1.0.51: charco de lava morada pegado al suelo bajo p (solo si hay suelo cerca) / ejecutor: cliente / forzar: dpbvfx lines lava
- `rbeam`: DPB mod 1.0.52: laser de TRU.E (los 2 que giran alrededor del dragon): siempre el 14, rojo fino con bloom / ejecutor: cliente / forzar: la fase laser de TRU.E (/dpb attack cp/a4)
- `goldBeam`: DPB mod 1.0.54: laser grueso dorado de "beams recursos" (cinta que late, circulo magico en la boca y en el choque); desde 1.0.54 lo usa CpLasers cuando un laser que gira alcanza a un jugador / ejecutor: cliente / forzar: /dpb attack cp/a7
- `goldBeam`: DPB mod 1.0.63: sigils = circulos magicos de los extremos (los rayos de la jaula van sin ellos) / ejecutor: cliente / forzar: /dpb attack cp/a23
- `texBeam`: DPB mod 1.0.51: cinta de cara a la camara de a a b con la textura repetida cada "tile" bloques y desplazada "scroll" tiles (sin depender del modo de repeticion de la textura: un trozo por tile) / ejecutor: cliente / forzar: cualquier rayo de aqui.
- `sigil`: DPB mod 1.0.51: circulo magico perpendicular al rayo (dn), girando / ejecutor: cliente / forzar: laser 16
- `sboom`: DPB mod 1.0.51: sonic boom como el del warden (textura vanilla sonic_boom_0..15, un anillo por bloque) + nucleo cian / ejecutor: cliente / forzar: execute as @p at @s anchored eyes run dpbvfx lines sboom ^ ^ ^2 40 0 2EE6FF 16
- `aim`: DPB mod 1.0.53: mira de fijado del sonic boom del dragon (rehecha). Mientras sigue al jugador (a = ticks hasta fijar: 40 en a9, 60 en a10): 4 esquinas de cara a la camara que se cierran y giran hacia el pecho del jugador, anillo en el suelo que encoge y linea fina a trazos del dragon al jugador. Fij
- `rods`: DPB mod 1.0.51: 24 varas del End (objeto 3D, x2,4) que brotan del suelo, giran, brillan y se hunden / ejecutor: cliente / forzar: /dpbhook cpx rods
- `cross`: DPB mod 1.0.51: cruz de aviso de a17 en el suelo (brazos a): bandas rojas que laten, borde blanco y, al final, se encienden de las puntas al centro (como se cierran los colmillos) / ejecutor: cliente / forzar: /dpb attack cp/a17

### TowerFx

DPB mod 1.0.35: VFX de las torres de Chaos Prison (servidor: dpb.island.TowerFx; VfxPayload.TOWERFX, count = efecto). 0 torre rota: llamaradas 2D (lengua de color, capa clara y nucleo blanco) que salen de las caras de la torre en varias direcciones, tamanos y colores durante 15 s. 1 torre que se va a regenerar: capa de color (35 %) solo en las caras visibles de su obsidiana, en franjas de degradado complementario que suben despacio; cubre la torre desde abajo segun el progreso, con motas que la orbitan. 2 carga de ataque: llamaradas de colores alrededor del cristal. 3 ojo de ender de torre: el objeto girando y latiendo, aura, aro, estela y chispas (sigue a su item_display vacio). 4/5 flechas de torre: el cliente simula la flecha (atraviesa bloques), girando sobre su eje con estela; 5 = acierta. 6 llaves de la jaula: trial key / ominosa girando sobre si mismas, flotando y latiendo, con brillo, motas y chispas. Ejecutor: cliente. Forzar: /dpbhook tower broken|regen|charge|shot y /dpb attack cp/t3 (ojos), cp/t23 o cp/t30 (flechas).

- `Face`: Cara visible de un bloque de la torre: centro de la cara y direccion (Direction.ordinal).
- `handle`: DPB mod 1.0.35: paquete del servidor (count = efecto) / ejecutor: cliente / forzar: /dpbhook tower ...
- `skullBoom`: DPB mod 1.0.51: choque de la calavera: humo negro, chispas moradas y fogonazo / ejecutor: cliente / forzar: /dpb attack cp/a14
- `scan`: DPB mod 1.0.35: caras visibles de la obsidiana de la torre bajo (x, z): caja de 25x25 desde el suelo de las torres hasta el cristal / ejecutor: cliente (handle) / forzar: /dpbhook tower regen encima de una torre
- `regenDraw`: DPB mod 1.0.43: la torre que se va a regenerar solo lleva un anillo de luz que la rodea y sube despacio desde la base hasta el cristal segun el progreso (sin capa sobre la obsidiana ni motas) / ejecutor: cliente (onRender) / forzar: /dpbhook tower regen encima de una torre
- `quadFace`: Cara de 1x1 centrada en (x,y,z) (relativa a la camara), separada un poco hacia fuera.
- `flameAt`: Punto s (0..1) del eje de la llamarada: sale recta y se curva hacia arriba; ondula con el tiempo.
- `flame3d`: DPB mod 1.0.45: lengua de fuego en 3D (tubo retorcido de Flame3D sobre el eje flameAt, sustituye a la cinta por fotogramas) / ejecutor: cliente / forzar: /dpbhook tower broken encima de una torre
- `eyeGlow`: DPB mod 1.0.35: aura, aro que gira y estela del ojo de torre / ejecutor: cliente / forzar: /dpb attack cp/t3

### VfxBuffers

DPB mod 1.0.2h: buffers propios de los efectos. Con Iris el buffer del juego (renderBuffers) lo agrupa Iris y lo dibuja mas tarde, antes de que la shader pinte el cielo: los efectos solo se veian delante de bloques y nada en el aire. Aqui cada tipo tiene su buffer y se dibuja en el mismo momento (flush al acabar cada etapa).

- `flush`: 1.0.2h: dibuja todo lo pendiente (al final de cada render de efectos).
- `getBuffer`: 1.0.2h: cada RenderType nuevo recibe su propio buffer fijo (se pueden mezclar tipos sin cortar lotes).

