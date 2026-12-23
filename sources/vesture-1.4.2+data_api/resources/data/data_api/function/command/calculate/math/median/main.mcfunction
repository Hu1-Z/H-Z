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
scoreboard players set *multiply temp.data_api.operation 2

# Modify Data
data modify storage data_api:temp CALCULATE.temp set from storage data_api:temp CALCULATE.input
execute store result score *count temp.data_api.operation run data get storage data_api:temp CALCULATE.temp
execute if score *count temp.data_api.operation matches 3.. run function data_api:command/calculate/math/median/loop

# Close
execute store result score *output temp.data_api.operation run data get storage data_api:temp CALCULATE.temp[0]
execute if score *count temp.data_api.operation matches 2 store result score *input temp.data_api.operation run data get storage data_api:temp CALCULATE.temp[1]
execute if score *count temp.data_api.operation matches 2 run scoreboard players operation *output temp.data_api.operation += *input temp.data_api.operation
execute if score *count temp.data_api.operation matches 2 run scoreboard players operation *output temp.data_api.operation /= *multiply temp.data_api.operation
