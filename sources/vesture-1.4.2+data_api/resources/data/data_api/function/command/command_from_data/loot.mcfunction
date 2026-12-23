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
$data modify storage data_api:temp MACRO set from entity @s ArmorItems[3].components."minecraft:custom_data".$(tag).loot

# Validate
execute unless data storage data_api:temp MACRO.loot run data modify storage data_api:temp MACRO set value {}
$execute unless data storage data_api:temp MACRO.loot run data modify storage data_api:temp MACRO.loot set from entity @s ArmorItems[3].components."minecraft:custom_data".$(tag).loot
execute unless data storage data_api:temp MACRO.type run data modify storage data_api:temp MACRO.type set value "spawn"
execute unless data storage data_api:temp MACRO.target run data modify storage data_api:temp MACRO.target set value "~ ~ ~"
execute unless data storage data_api:temp MACRO.channel run data modify storage data_api:temp MACRO.channel set value "loot"

# Close
execute as @e[tag=temp.data_api.operator] at @s run function data_api:command/macro/loot with storage data_api:temp MACRO
data remove storage data_api:temp MACRO
