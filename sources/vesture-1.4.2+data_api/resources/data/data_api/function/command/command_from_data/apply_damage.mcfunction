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
scoreboard objectives add temp.data_api.count dummy
$execute if data entity @s ArmorItems[3].components."minecraft:max_damage" run data modify entity @s ArmorItems[3].components."minecraft:custom_data".$(tag).apply_damage set from entity @s ArmorItems[3].components."minecraft:max_damage"

# Modify Score
$execute store result score *max_damage temp.data_api.count run data get entity @s ArmorItems[3].components."minecraft:custom_data".$(tag).apply_damage
execute store result score *damage temp.data_api.count run data get entity @s ArmorItems[3].components."minecraft:damage"
scoreboard players add *damage temp.data_api.count 1
execute if score *damage temp.data_api.count >= *max_damage temp.data_api.count run tag @s add ping.data_api.break

# Close
execute store result entity @s ArmorItems[3].components."minecraft:damage" int 1 run scoreboard players get *damage temp.data_api.count
tag @s add ping.data_api.update
scoreboard objectives remove temp.data_api.count
