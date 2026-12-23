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

# Modify Data
$execute store result score *dummy temp.data_api.count run data get entity @s ArmorItems[3].components."minecraft:custom_data".$(tag).max_uses
scoreboard players remove *dummy temp.data_api.count 1
execute if score *dummy temp.data_api.count matches ..-1 run scoreboard players set *dummy temp.data_api.count 0
$execute store result entity @s ArmorItems[3].components."minecraft:custom_data".$(tag).max_uses int 1 run scoreboard players get *dummy temp.data_api.count

# Close
tag @s add ping.data_api.update
scoreboard objectives remove temp.data_api.count
