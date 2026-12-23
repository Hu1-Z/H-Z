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
execute store result score *temp temp.data_api.operation run data get storage data_api:temp CALCULATE.temp[0]

# Modify Score
scoreboard players operation *total temp.data_api.operation += *temp temp.data_api.operation

# Close
data remove storage data_api:temp CALCULATE.temp[0]
execute if data storage data_api:temp CALCULATE.temp[] run function data_api:command/calculate/math/mean/loop
