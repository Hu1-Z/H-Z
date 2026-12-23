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
$data modify storage data_api:temp MACRO set from entity @s ArmorItems[3].components."minecraft:custom_data".$(tag).particle

# Validate
execute unless data storage data_api:temp MACRO.particle run data modify storage data_api:temp MACRO set value {}
$execute unless data storage data_api:temp MACRO.particle run data modify storage data_api:temp MACRO.particle set from entity @s ArmorItems[3].components."minecraft:custom_data".$(tag).particle
execute unless data storage data_api:temp MACRO.position run data modify storage data_api:temp MACRO.position set value "~ ~0.5 ~"
execute unless data storage data_api:temp MACRO.range run data modify storage data_api:temp MACRO.range set value "0.5 1 0.5"
execute unless data storage data_api:temp MACRO.speed run data modify storage data_api:temp MACRO.speed set value 0
execute unless data storage data_api:temp MACRO.count run data modify storage data_api:temp MACRO.count set value 25
execute unless data storage data_api:temp MACRO.type run data modify storage data_api:temp MACRO.type set value normal
execute unless data storage data_api:temp MACRO.target run data modify storage data_api:temp MACRO.target set value "@a"

# Close
execute as @e[tag=temp.data_api.operator] at @s run function data_api:command/macro/particle with storage data_api:temp MACRO
data remove storage data_api:temp MACRO
