
execute store result score #temp main_score run data get entity @s Motion[1] 100
execute if score #temp main_score matches ..0 if function passable_leaves_a256m:test_blocks/down/check_pp if function passable_leaves_a256m:test_blocks/down/check_pn if function passable_leaves_a256m:test_blocks/down/check_np if function passable_leaves_a256m:test_blocks/down/check_nn run return run function passable_leaves_a256m:test_blocks/down/after_jump
