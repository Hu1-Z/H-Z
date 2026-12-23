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


# Modify Score
execute unless score *blockEntites data_api.Toggle matches 0..1 run scoreboard players set *blockEntities data_api.Toggle 1
execute unless score *devMode data_api.Toggle matches 0..1 run scoreboard players set *devMode data_api.Toggle 0
execute unless score *loadText data_api.Toggle matches 0..1 run scoreboard players set *loadText data_api.Toggle 1
