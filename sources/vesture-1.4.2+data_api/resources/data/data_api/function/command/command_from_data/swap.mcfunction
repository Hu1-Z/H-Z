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
scoreboard objectives add temp.data_api.number dummy
$execute store result score *total temp.data_api.number run data get entity @s ArmorItems[3].components."minecraft:custom_data".$(tag).swap
$execute store result score *value temp.data_api.number run data get entity @s ArmorItems[3].components."minecraft:custom_data".$(tag).swap_count

# Modify Score
execute if entity @p[tag=temp.data_api.player, predicate=data_api:flags/is_sneaking] run scoreboard players remove *value temp.data_api.number 1
execute if entity @p[tag=temp.data_api.player, predicate=!data_api:flags/is_sneaking] run scoreboard players add *value temp.data_api.number 1
scoreboard players remove *total temp.data_api.number 1
execute if score *value temp.data_api.number matches -1 run scoreboard players operation *value temp.data_api.number = *total temp.data_api.number
execute if score *value temp.data_api.number > *total temp.data_api.number run scoreboard players set *value temp.data_api.number 0

# Modify Data
$data modify storage data_api:temp ARRAY set from entity @s ArmorItems[3].components."minecraft:custom_data".$(tag).swap
$execute store result entity @s ArmorItems[3].components."minecraft:custom_data".$(tag).swap_count int 1 run scoreboard players get *value temp.data_api.number
$function data_api:command/command_from_data/swap_macro with entity @s ArmorItems[3].components."minecraft:custom_data".$(tag)

# Close
data remove storage data_api:temp ARRAY
scoreboard objectives remove temp.data_api.number
tag @s add ping.data_api.update
