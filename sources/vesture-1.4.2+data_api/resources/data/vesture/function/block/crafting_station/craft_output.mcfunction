#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
data modify storage data_api:temp DATA set from storage vesture:private recipes.macro.output
execute if data storage data_api:temp DATA.function run data modify storage data_api:temp DATA set from storage data_api:temp DATA.function

# Function
function data_api:command/get_item_from_data

# Modify Data
data modify storage vesture:private recipes.output set from storage data_api:temp DATA
data modify storage vesture:private recipes.output.Slot set value 1b
execute if data storage vesture:private recipes.output.id run scoreboard players set @p[tag=private.vesture.user] private.vesture.check 4
execute if data entity @s data.Items[1].components."minecraft:dyed_color" run data modify storage vesture:private recipes.output.components."minecraft:dyed_color" set from entity @s data.Items[1].components."minecraft:dyed_color"

# Close
data remove storage data_api:temp DATA