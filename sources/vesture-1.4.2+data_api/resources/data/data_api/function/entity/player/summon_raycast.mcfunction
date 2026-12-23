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


# Summon
execute if predicate data_api:flags/is_swimming run summon minecraft:marker ~ ~0.5 ~ {Tags:[temp.data_api.raycast]}
execute unless entity @e[type=minecraft:marker, tag=temp.data_api.raycast] if predicate data_api:flags/is_sneaking run summon minecraft:marker ~ ~1.28 ~ {Tags:[temp.data_api.raycast]}
execute unless entity @e[type=minecraft:marker, tag=temp.data_api.raycast] run summon minecraft:marker ~ ~1.6 ~ {Tags:[temp.data_api.raycast]}

# Close
data modify entity @n[tag=temp.data_api.raycast] Rotation set from entity @s Rotation
