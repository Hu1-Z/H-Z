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
execute as @e[type=minecraft:interaction, tag=entity.data_api.interaction] if data entity @s attack run tag @s add temp.data_api.target

# If Entity
execute if entity @e[type=minecraft:interaction, tag=interact.minecraft.crafter,tag=temp.data_api.target] run function data_api:block/crafter/attack

# Close
execute as @e[type=minecraft:interaction, tag=temp.data_api.target] run data remove entity @s attack
tag @e[type=minecraft:interaction, tag=temp.data_api.target] remove temp.data_api.target
