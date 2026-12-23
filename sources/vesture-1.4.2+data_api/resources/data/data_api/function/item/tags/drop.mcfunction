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
execute if data entity @s Item.components."minecraft:custom_data".drop{on_ground:true} run tag @s[nbt=!{OnGround:true}] remove init.data_api.stall2

# If Data
execute as @s[tag=init.data_api.stall2] run function data_api:command/command_from_data/main {slot:"contents", tag:"drop"}

# Close
tag @s[tag=!init.data_api.stall2] add init.data_api.stall
