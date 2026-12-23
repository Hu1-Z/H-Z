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


# Function
$function gamerule:_ {default:"true", function:"gamerule:data_api/block_entities", gamerule:"data_api/block_entities", name:"*blockEntities", objective:"data_api.Toggle", set:"$(set)"}

# Modify Data
execute if score *blockEntities data_api.Toggle matches 0 as @e[type=marker, tag=block.data_api.block_entity] at @s run function data_api:block/kill

# Close
data remove storage gamerule:temp MACRO
