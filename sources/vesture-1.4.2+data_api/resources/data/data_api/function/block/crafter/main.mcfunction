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


# If Entity
execute unless entity @p[distance=..6] if entity @n[type=minecraft:interaction, tag=entity.data_api.interaction, distance=..0.002] run kill @e[type=minecraft:interaction, tag=entity.data_api.interaction, distance=..0.002]
execute if entity @p[distance=..6] run function data_api:block/crafter/check with entity @s data.block