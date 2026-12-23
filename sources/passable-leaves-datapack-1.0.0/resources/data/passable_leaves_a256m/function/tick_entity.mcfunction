
execute store result score #temp main_score if block ~ ~0.3 ~ #minecraft:leaves
execute anchored eyes if block ^ ^ ^ #minecraft:leaves run scoreboard players add #temp main_score 1

execute unless score #temp main_score matches 0 run function passable_leaves_a256m:test_blocks/attributes_test

execute if score #temp main_score matches 0 unless function passable_leaves_a256m:test_blocks/chainmail_boots align y if entity @s[distance=..0.05] unless function passable_leaves_a256m:test_blocks/down/unless_leaves_feet run function passable_leaves_a256m:test_blocks/down/main

execute unless function passable_leaves_a256m:test_blocks/walls/no_leaves_around run function passable_leaves_a256m:test_blocks/walls/main

execute if entity @s[tag=passable_leaves_a256m.jump_strength_0] positioned as @s run function passable_leaves_a256m:test_blocks/down/after_jump2
