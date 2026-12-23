#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
tag @s add private.vesture.recipe_check
$execute unless data entity @s data{Items: $(ingredients)} run tag @s remove private.vesture.recipe_check

# If Slot
execute unless data storage vesture:private recipes.macro.ingredients[{Slot: 1b}] run tag @s[nbt={data: {Items: [{Slot: 1b}]}}] remove private.vesture.recipe_check
execute unless data storage vesture:private recipes.macro.ingredients[{Slot: 2b}] run tag @s[nbt={data: {Items: [{Slot: 2b}]}}] remove private.vesture.recipe_check
execute as @s[nbt={data: {Items: [{Slot: 1b}]}}] unless data storage vesture:private recipes.macro.ingredients[{Slot: 1b}].components."minecraft:custom_data" run tag @s[nbt=!{data: {Items: [{components: {"minecraft:custom_data": {has_temporary_data: true}}, Slot: 1b}]}}] remove private.vesture.recipe_check
execute as @s[nbt={data: {Items: [{Slot: 2b}]}}] unless data storage vesture:private recipes.macro.ingredients[{Slot: 2b}].components."minecraft:custom_data" run tag @s[nbt=!{data: {Items: [{components: {"minecraft:custom_data": {has_temporary_data: true}}, Slot: 2b}]}}] remove private.vesture.recipe_check

# If Predicate
execute if data storage vesture:private recipes.macro{predicate: false} run tag @s add private.vesture.recipe_check2
execute unless data storage vesture:private recipes.macro.predicate run tag @s add private.vesture.recipe_check2
execute as @s[tag=!private.vesture.recipe_check2] run function vesture:block/crafting_station/check_predicate with storage vesture:private recipes.macro
tag @s[tag=!private.vesture.recipe_check2] remove private.vesture.recipe_check

# Close
tag @s remove private.vesture.recipe_check2