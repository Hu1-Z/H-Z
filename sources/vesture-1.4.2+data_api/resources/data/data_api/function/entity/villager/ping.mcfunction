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
execute unless entity @e[type=minecraft:villager, tag=ping.data_api.level] run tag @e[type=minecraft:villager, scores={entt.Villager=-1..}] add ping.data_api.level

# Modify Data
execute as @e[type=minecraft:villager, tag=ping.data_api.level, limit=10] at @s run function data_api:entity/villager/main
