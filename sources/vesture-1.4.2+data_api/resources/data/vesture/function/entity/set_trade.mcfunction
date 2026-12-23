#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
$data modify storage vesture:private set_data set value {buy: {count: $(buy)b, id: "minecraft:emerald"}, maxUses: 1, sell: {count: 1, id: "minecraft:barrier"}}

# Modify Data 
$data modify storage data_api:temp DATA set value $(sell)
function data_api:command/get_item_from_data
data modify storage vesture:private set_data.sell merge from storage data_api:temp DATA
$data modify storage vesture:private set_data.sell merge value $(merge)

# Close
data modify entity @s Offers.Recipes append from storage vesture:private set_data
data remove storage vesture:private set_data
data remove storage data_api:temp DATA