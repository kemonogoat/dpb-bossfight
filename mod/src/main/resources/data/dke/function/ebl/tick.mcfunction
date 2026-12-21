# DPB mod 1.0.69: parte de ENDER BLADE (Prime)
# DPB mod 1.0.70: el QTE del hacha (antes ebl/q_tick) va en Java (dpb.qte.EnderBladeQte.tick) / ejecutor: global / forzar: /dpb attack ender
# ENDER BLADE (v124). Llamada cada tick desde dke:p2/tick. Interruptor: $p2ebl dke.compat (1 = activo). Espera inicial $ecd, luego $epm milesimas por tick con el dragon quieto (bosstime 219..220).
execute if entity @e[type=minecraft:item_display,tag=dke.ebl.d,limit=1] run function dke:ebl/dtick
# Ultimate v143: hachas voladoras del QTE (dke.ebx). Ejecutor: global. Forzar: /function dke:force/ender_blade
execute if entity @e[type=minecraft:item_display,tag=dke.ebx,limit=1] run function dke:ebl/x_tick
# Ultimate v145: animacion de espadas bloqueadas (dke.ebl.sb). Ejecutor: global. Forzar: /function dke:force/ender_blade
execute as @e[type=minecraft:item_display,tag=dke.ebl.sb] at @s run function dke:ebl/sb_one
execute unless score $ecd dke.ebl matches 0.. run scoreboard players set $ecd dke.ebl 200
execute unless score $act dke.ebl matches 0..1 run scoreboard players set $act dke.ebl 0
execute if score $act dke.ebl matches 0 if score $ecd dke.ebl matches 1.. run scoreboard players remove $ecd dke.ebl 1
execute if score $act dke.ebl matches 1 run function dke:ebl/run
# v124 perro guardian: un ataque que pasa de 340 ticks (normal: 331) se corta a la fuerza, para que nunca se quede colgado $act=1
execute if score $act dke.ebl matches 1 if score $t dke.ebl matches 340.. run function dke:ebl/end
# v124 autocuracion: sin ataque propio activo, marca/inattack/marcadores huerfanos de ENDER BLADE se limpian (si no, el dragon queda con trueEnding_inattack y no vuelve a lanzar nada)
execute if score $act dke.ebl matches 0 as @e[type=minecraft:ender_dragon,tag=dke.ebl.mark] run function dke:ebl/unmark
execute if score $act dke.ebl matches 0 if entity @e[type=minecraft:marker,tag=dke.ebl.c,limit=1] run kill @e[type=minecraft:marker,tag=dke.ebl.c]
# v124: dragon de fase 2 quieto (219..220) con trueEnding_inattack y NINGUN ataque propio activo = etiqueta huerfana (TRU.E la quita siempre antes de llegar a 219): se limpia
execute if score $p2test dke.compat matches 1 unless score $act dke.ebl matches 1 unless score $act dke.gs matches 1 unless score $act dke.vrt matches 1 unless score $act dke.lzr matches 1 as @e[type=minecraft:ender_dragon,tag=dke.started,tag=!trueEnding_mirrordragon,tag=trueEnding_inattack,scores={dke.phase=3..4,dke.seq=0,trueEnding_bosstime=219..220}] run tag @s remove trueEnding_inattack
# Ultimate v123: MODO TEST: no se lanza solo (los force/* siguen). Activar: /function dke:test/on
execute unless score $test dke.compat matches 1 if score $p2ebl dke.compat matches 1 if score $alebl dke.sq matches 1 unless score $seq dke.compat matches 1 unless score $act dke.ds matches 1 if score $act dke.ebl matches 0 if score $ecd dke.ebl matches 0 unless score $act dke.gs matches 1 unless score $act dke.vrt matches 1 unless score $act dke.lzr matches 1 as @e[type=minecraft:ender_dragon,tag=dke.started,tag=!trueEnding_mirrordragon,tag=!trueEnding_inattack,scores={dke.phase=3..4,dke.seq=0,trueEnding_bosstime=219..220},limit=1] at @s run function dke:ebl/roll
