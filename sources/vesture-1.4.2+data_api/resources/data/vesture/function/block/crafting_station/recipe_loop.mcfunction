#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
tag @s remove private.vesture.recipe_check
data modify storage vesture:private recipes.macro set from storage vesture:private recipes.array[0]

# Check Data
function vesture:block/crafting_station/check_ingredients with storage vesture:private recipes.macro
execute as @s[tag=private.vesture.recipe_check] run scoreboard players enable @p[tag=private.vesture.user] vesture.trigger
execute as @s[tag=private.vesture.recipe_check] run tag @s add private.vesture.feedback

# Tellraw
execute as @s[tag=private.vesture.recipe_check] run data modify storage vesture:private recipes.macro.tell set value {font: "minecraft:default", hover: "[\"? -> ?\"]", score: 0, value: "?"}
execute as @s[tag=private.vesture.recipe_check] if data storage vesture:private recipes.array[0].display run data modify storage vesture:private recipes.macro.tell merge from storage vesture:private recipes.array[0].display
execute as @s[tag=private.vesture.recipe_check] if data storage vesture:private recipes.array[0].outputs run function vesture:block/crafting_station/recipe_outputs_loop
execute as @s[tag=private.vesture.recipe_check] run function vesture:block/crafting_station/recipe_tell with storage vesture:private recipes.macro.tell
data remove storage vesture:private recipes.array[0]

# Close
execute if data storage vesture:private recipes.array[] run function vesture:block/crafting_station/recipe_loop