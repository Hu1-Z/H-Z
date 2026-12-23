tag @s add passable_leaves_a256m.has_attributes
execute if score #temp main_score matches 1 run function passable_leaves_a256m:test_blocks/1_block
execute if score #temp main_score matches 2 run function passable_leaves_a256m:test_blocks/2_block

execute align y if entity @s[distance=..0.01] run scoreboard players set #temp main_score 0