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
execute if block ~ ~ ~ #data_api:block_entities align xyz unless entity @e[tag=data.block, dx=0,dy=0,dz=0] unless entity @e[type=minecraft:marker, tag=block.data_api.block_entity, dx=0,dy=0,dz=0] positioned ~0.5 ~0.5 ~0.5 run function data_api:block/block_entities/summon

# If Block
execute as @e[type=minecraft:marker, tag=temp.data_api.init] at @s run function data_api:block/block_entities/list

# Close
tag @e remove temp.data_api.init
