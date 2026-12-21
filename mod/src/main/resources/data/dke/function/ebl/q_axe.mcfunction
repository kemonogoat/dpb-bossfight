# DPB mod 1.0.70: solo el parpadeo (brillo y texto rojo/blanco); la cuenta, la vida y el clic estan en Java (dpb.qte.EnderBladeQte), que la llama cada 4 ticks / ejecutor: hacha dke.ebq / forzar: /dpb attack ender
# DPB mod 1.0.69: parte de ENDER BLADE (Prime)
# DPB mod 1.0.24: particulas vanilla cambiadas por VFX del mod (dpbvfx shape/puff, mismos puntos, dispersion y cantidad). Ejecutor: el de siempre. Forzar: el ataque de esta carpeta
# Ultimate v153: el hacha clavada ya esta en C (sin desfase -3,75 -4,74). Ejecutor: ver abajo. Forzar: /function dke:force/ender_blade
# Ultimate v150: el QTE empieza con clic derecho en la interaccion del hacha (ebl/q_click), no al acercarse; el texto parpadea con el brillo; al borrar el hacha se borran texto e interaccion (ebl/q_rm). Ejecutor: item_display dke.ebq. Forzar: /function dke:force/ender_blade, dejar que el hacha se clave
# Ultimate v149: el brillo alterna mas rapido: rojo/negro cada 4 ticks (antes 10). Ejecutor: item_display dke.ebq. Forzar: /function dke:force/ender_blade, dejar que el hacha se clave
# Ultimate v148: hacha clavada: brillo que alterna negro/rojo cada 10 ticks; un jugador a 3,5 bloques de la cabeza (C = hacha -3,75 -4,74) empieza el QTE (ebl/q_engage); sin usar desaparece a los 140 ticks. Ejecutor: item_display dke.ebq. Forzar: /function dke:force/ender_blade, dejar que el hacha se clave y acercarse
# seguridad: si el jugador se fue o murio, el hacha enlazada se borra a los 30 s
scoreboard players operation $m dke.ebx = @s dke.ebx
scoreboard players set $20 dke.ebx 8
scoreboard players operation $m dke.ebx %= $20 dke.ebx
execute if score $m dke.ebx matches 0 run data merge entity @s {Glowing:1b,glow_color_override:16711680}
scoreboard players operation $k dke.ebx = @s dke.ebqi
execute if score $m dke.ebx matches 0 as @e[type=minecraft:text_display,tag=dke.ebq.txt] if score @s dke.ebqi = $k dke.ebx run data merge entity @s {text:'{"text":"CLICK DERECHO!","color":"red","bold":true}'}
execute if score $m dke.ebx matches 4 as @e[type=minecraft:text_display,tag=dke.ebq.txt] if score @s dke.ebqi = $k dke.ebx run data merge entity @s {text:'{"text":"CLICK DERECHO!","color":"white","bold":true}'}
execute if score $m dke.ebx matches 4 run data merge entity @s {Glowing:1b,glow_color_override:1052688}
execute if score $m dke.ebx matches 0 run dpbvfx shape glow 1.5 0 [0.9,0.05,0.05] 0,0.5,0,0.6,0.4,0.6,0,8
