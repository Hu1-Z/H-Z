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


# If Block
execute unless block ~ ~ ~ #data_api:raycast run function data_api:block/block_entities/set_all

# Close
execute if entity @s[distance=..6] if block ~ ~ ~ #data_api:raycast positioned ^ ^ ^0.1 run function data_api:block/block_entities/raycast_loop
