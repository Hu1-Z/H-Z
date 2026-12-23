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


# Modify Scores
execute if score *mode temp.data_api.operation matches 0 run scoreboard players remove *output temp.data_api.operation 1
execute if score *mode temp.data_api.operation matches 1 run scoreboard players remove *output temp.data_api.operation 10
execute if score *mode temp.data_api.operation matches 2 run scoreboard players remove *output temp.data_api.operation 100
execute if score *mode temp.data_api.operation matches 3 run scoreboard players remove *output temp.data_api.operation 1000
execute if score *mode temp.data_api.operation matches 4 run scoreboard players remove *output temp.data_api.operation 10000

# Operation
scoreboard players operation *sqrt temp.data_api.operation = *output temp.data_api.operation
scoreboard players operation *sqrt temp.data_api.operation *= *sqrt temp.data_api.operation
scoreboard players operation *total temp.data_api.operation = *input temp.data_api.operation
scoreboard players operation *total temp.data_api.operation -= *sqrt temp.data_api.operation

# Close
scoreboard players remove *mode temp.data_api.operation 1
