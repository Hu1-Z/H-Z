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
execute if score *mode temp.data_api.operation matches 0 run scoreboard players add *output temp.data_api.operation 1
execute if score *mode temp.data_api.operation matches 1 run scoreboard players add *output temp.data_api.operation 10
execute if score *mode temp.data_api.operation matches 2 run scoreboard players add *output temp.data_api.operation 100
execute if score *mode temp.data_api.operation matches 3 run scoreboard players add *output temp.data_api.operation 1000
execute if score *mode temp.data_api.operation matches 4 run scoreboard players add *output temp.data_api.operation 10000

# Operations
scoreboard players operation *sqrt temp.data_api.operation = *output temp.data_api.operation
scoreboard players operation *sqrt temp.data_api.operation *= *sqrt temp.data_api.operation
scoreboard players operation *total temp.data_api.operation = *input temp.data_api.operation
scoreboard players operation *total temp.data_api.operation -= *sqrt temp.data_api.operation
execute unless score *total temp.data_api.operation matches 0.. run function data_api:command/calculate/math/square_root/remove

# Close
execute unless score *mode temp.data_api.operation matches ..-1 run function data_api:command/calculate/math/square_root/loop
