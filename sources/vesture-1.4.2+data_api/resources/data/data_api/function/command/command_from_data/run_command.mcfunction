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
$data modify storage data_api:temp MACRO.command set from entity @s ArmorItems[3].components."minecraft:custom_data".$(tag).run_command
 
# Function
execute as @e[tag=temp.data_api.operator] at @s run function data_api:command/macro/_ with storage data_api:temp MACRO

# Close
data remove storage data_api:temp MACRO
