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
$data modify storage data_api:temp MACRO set from entity @s ArmorItems[3].components."minecraft:custom_data".$(tag).summon

# Modify Data
execute unless data storage data_api:temp MACRO.type run data modify storage data_api:temp MACRO set value {}
$execute unless data storage data_api:temp MACRO.type run data modify storage data_api:temp MACRO.type set from entity @s ArmorItems[3].components."minecraft:custom_data".$(tag).summon
execute unless data storage data_api:temp MACRO.position run data modify storage data_api:temp MACRO.position set value "~ ~ ~"
execute unless data storage data_api:temp MACRO.nbt run data modify storage data_api:temp MACRO.nbt set value "{}"
execute if data storage data_api:temp MACRO{copy_motion:true} run data modify storage data_api:temp MACRO.nbt.Motion set from entity @n[tag=temp.data_api.operator] Motion

# Function
execute as @e[tag=temp.data_api.operator] at @s run function data_api:command/macro/summon with storage data_api:temp MACRO
item modify entity @e[type=minecraft:item, tag=temp.data_api.player] contents data_api:set_count/remove_1

# Close
execute as @e[type=minecraft:item, tag=temp.data_api.player] if data entity @s Item.count run tag @s add init.STALL
data remove storage data_api:temp MACRO
