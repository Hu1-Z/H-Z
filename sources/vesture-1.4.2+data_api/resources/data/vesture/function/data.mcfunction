#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Predicate (cobblemon)
execute if predicate cobblemon:tags/apricorns run data modify entity @s ArmorItems[3].components."minecraft:custom_data".tags append value "#cobblemon:apricorns"

# Predicate (minecraft)
execute if predicate minecraft:tags/azalea_flowers run data modify entity @s ArmorItems[3].components."minecraft:custom_data".tags append value "#minecraft:azalea_flowers"
execute if predicate minecraft:tags/cherry_flowers run data modify entity @s ArmorItems[3].components."minecraft:custom_data".tags append value "#minecraft:cherry_flowers"
execute if predicate minecraft:tags/has_dyed_color run data modify entity @s ArmorItems[3].components."minecraft:custom_data".tags append value "#minecraft:has_dyed_color"
execute if predicate minecraft:tags/ingots run data modify entity @s ArmorItems[3].components."minecraft:custom_data".tags append value "#minecraft:ingots"
execute if predicate minecraft:tags/pumpkins run data modify entity @s ArmorItems[3].components."minecraft:custom_data".tags append value "#minecraft:pumpkins"

# Predicate (vesture)
execute if predicate vesture:tags/flower_crafting_materials run data modify entity @s ArmorItems[3].components."minecraft:custom_data".tags append value "#vesture:flower_crafting_materials"
execute if predicate vesture:tags/light_crafting_materials run data modify entity @s ArmorItems[3].components."minecraft:custom_data".tags append value "#vesture:light_crafting_materials"
execute if predicate vesture:tags/lights run data modify entity @s ArmorItems[3].components."minecraft:custom_data".tags append value "#vesture:lights"
execute if predicate vesture:tags/glass_crafting_materials run data modify entity @s ArmorItems[3].components."minecraft:custom_data".tags append value "#vesture:glass_crafting_materials"
execute if predicate vesture:tags/standard_crafting_materials run data modify entity @s ArmorItems[3].components."minecraft:custom_data".tags append value "#vesture:standard_crafting_materials"