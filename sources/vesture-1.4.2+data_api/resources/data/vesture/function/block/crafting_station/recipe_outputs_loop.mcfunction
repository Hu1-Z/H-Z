#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
tag @s remove private.vesture.recipe_check
data modify storage vesture:private recipes.macro set from storage vesture:private recipes.array[0].outputs[0]

# Tellraw
data modify storage vesture:private recipes.macro.tell set value {font: "minecraft:default", hover: "[\"? -> ?\"]", score: 0, value: "?"}
execute if data storage vesture:private recipes.array[0].display run data modify storage vesture:private recipes.macro.tell merge from storage vesture:private recipes.array[0].display
execute if data storage vesture:private recipes.array[0].outputs[0].display run data modify storage vesture:private recipes.macro.tell merge from storage vesture:private recipes.array[0].outputs[0].display
function vesture:block/crafting_station/recipe_tell with storage vesture:private recipes.macro.tell

# Close
data remove storage vesture:private recipes.array[0].outputs[0]
execute if data storage vesture:private recipes.array[0].outputs[0] run function vesture:block/crafting_station/recipe_outputs_loop