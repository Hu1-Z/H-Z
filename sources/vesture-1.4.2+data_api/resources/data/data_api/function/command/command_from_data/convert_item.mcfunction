#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#  This Datapack was generated for private distribution only  #
# ----------------------------------------------------------- #
#                         DATAPACK INFO                       #
# ----------------------------------------------------------- #
#     Author: GenMode                                         #
#     Twitter: @DatapackGen                                   #
#     URL: https://github.com/GenMode/Minecraft/wiki          #
#                                                             #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#


# Init
$data modify storage data_api:temp DATA set from entity @s ArmorItems[3].components."minecraft:custom_data".$(tag).convert_item
execute if entity @p[tag=temp.data_api.player] as @p[tag=temp.data_api.player] run function data_api:command/get_item_from_data
execute unless entity @p[tag=temp.data_api.player] run function data_api:command/get_item_from_data

# Modify Data
execute unless data storage data_api:temp DATA.id run data modify storage data_api:temp DATA.id set from entity @s ArmorItems[3].id
data modify storage data_api:temp DATA.count set from entity @s ArmorItems[3].count
data modify entity @s ArmorItems[3] set from storage data_api:temp DATA

# Close
data remove storage data_api:temp DATA
tag @s add ping.data_api.update
