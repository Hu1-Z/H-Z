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
function data_api:command/calculate/validate_array
scoreboard objectives add temp.data_api.operation dummy

# Modify Score
data modify storage data_api:temp CALCULATE.temp set from storage data_api:temp CALCULATE.input
execute store result score *count temp.data_api.operation run data get storage data_api:temp CALCULATE.temp
function data_api:command/calculate/math/mean/loop

# Close
scoreboard players operation *output temp.data_api.operation = *total temp.data_api.operation
scoreboard players operation *output temp.data_api.operation /= *count temp.data_api.operation
