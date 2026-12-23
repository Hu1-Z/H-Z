execute if entity @s[tag=passable_leaves_a256m.has_attributes] run function passable_leaves_a256m:test_blocks/remove_attributes
execute on vehicle run return 1
execute if entity @s[gamemode=spectator] run return 1
execute unless function passable_leaves_a256m:test_blocks/hitbox_0.3 run return 1
return run execute \
unless block ~0.3 ~-1 ~0.3 #minecraft:leaves \
unless block ~0.3 ~-1 ~-0.3 #minecraft:leaves \
unless block ~-0.3 ~-1 ~0.3 #minecraft:leaves \
unless block ~-0.3 ~-1 ~-0.3 #minecraft:leaves \
unless block ~ ~ ~ #minecraft:leaves \
unless block ~ ~0.9 ~ #minecraft:leaves \
unless block ~1 ~ ~ #minecraft:leaves \
unless block ~-1 ~ ~ #minecraft:leaves \
unless block ~ ~ ~1 #minecraft:leaves \
unless block ~ ~ ~-1 #minecraft:leaves \
unless block ~1 ~ ~1 #minecraft:leaves \
unless block ~1 ~ ~-1 #minecraft:leaves \
unless block ~-1 ~ ~1 #minecraft:leaves \
unless block ~-1 ~ ~-1 #minecraft:leaves \
unless block ~1 ~0.9 ~ #minecraft:leaves \
unless block ~-1 ~0.9 ~ #minecraft:leaves \
unless block ~ ~0.9 ~1 #minecraft:leaves \
unless block ~ ~0.9 ~-1 #minecraft:leaves \
unless block ~1 ~0.9 ~1 #minecraft:leaves \
unless block ~1 ~0.9 ~-1 #minecraft:leaves \
unless block ~-1 ~0.9 ~1 #minecraft:leaves \
unless block ~-1 ~0.9 ~-1 #minecraft:leaves anchored eyes positioned ^ ^ ^ \
unless block ~ ~0.18 ~ #minecraft:leaves \
unless block ~1 ~0.18 ~ #minecraft:leaves \
unless block ~-1 ~0.18 ~ #minecraft:leaves \
unless block ~ ~0.18 ~1 #minecraft:leaves \
unless block ~ ~0.18 ~-1 #minecraft:leaves \
unless block ~1 ~0.18 ~1 #minecraft:leaves \
unless block ~1 ~0.18 ~-1 #minecraft:leaves \
unless block ~-1 ~0.18 ~1 #minecraft:leaves \
unless block ~-1 ~0.18 ~-1 #minecraft:leaves