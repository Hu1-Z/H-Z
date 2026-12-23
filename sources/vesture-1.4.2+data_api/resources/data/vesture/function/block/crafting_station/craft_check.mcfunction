#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
$execute if data storage vesture:store recipes[{display: {score: $(score)}}] run data modify storage vesture:private recipes.macro set from storage vesture:store recipes[{display: {score: $(score)}}]
$execute unless data storage vesture:store recipes[{display: {score: $(score)}}] run data modify storage vesture:private recipes.macro set from storage vesture:store recipes[{outputs: [{display: {score: $(score)}}]}]
$execute unless data storage vesture:store recipes[{display: {score: $(score)}}] run data modify storage vesture:private recipes.macro.output set from storage vesture:store recipes[{outputs: [{display: {score: $(score)}}]}].outputs[{display: {score: $(score)}}]

# Modify Data
function vesture:block/crafting_station/check_ingredients with storage vesture:private recipes.macro
execute as @s[tag=private.vesture.recipe_check] run scoreboard players set @p[tag=private.vesture.user] private.vesture.check 3

# Close
tag @e remove private.vesture.recipe_check