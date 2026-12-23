execute as @e[type=#passable_leaves_a256m:entities,tag=!global.ignore,tag=!ignore.passable_leaves] at @s if entity @a[limit=1,distance=..32] run function passable_leaves_a256m:tick_entity_pre
