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
scoreboard objectives remove debug.data_api.entities
scoreboard objectives add debug.data_api.entities dummy
playsound minecraft:block.note_block.bit player @s ~ ~ ~ 1 2

# Function
function data_api:command/debug/entities_list
execute as @e[tag=!temp.data_api.checked] run function data_api:command/debug/entities_macro {name:"other"}

# Close
scoreboard objectives setdisplay sidebar debug.data_api.entities
tag @e remove temp.data_api.checked
