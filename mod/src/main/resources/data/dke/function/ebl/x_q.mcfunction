# DPB mod 1.0.69: parte de ENDER BLADE (Prime)
# DPB mod 1.0.31: QTE propio del mod (/dpbqte) en vez de qte_engine; clic izquierdo 10 ticks (0,5 s) para lanzar el hacha. Ejecutor: el de siempre. Forzar: /function dke:force/ender_blade
# Ultimate v148: QTE de lanzar el hacha (clic izquierdo 0,5 s) al dueno, solo si bloqueo el tajo sorpresa. Ejecutor: hacha dke.ebx. Forzar: /function dke:force/ender_blade, dejar que el hacha se clave y acercarse
scoreboard players operation $k dke.ebx = @s dke.ebqi
# DPB mod 1.0.70: el QTE (clic izquierdo 10 ticks -> ebl/x_throw) lo lanza Java (dpb.qte.EnderBladeQte.throwAxe) / ejecutor: hacha dke.ebx / forzar: /dpb attack ender
dpbhook ebq throw
