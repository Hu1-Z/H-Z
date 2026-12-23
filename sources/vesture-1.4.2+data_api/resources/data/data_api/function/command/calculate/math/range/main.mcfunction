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
function data_api:command/calculate/math/range/loop {name:"*max", range:">="}
data modify storage data_api:temp CALCULATE.temp set from storage data_api:temp CALCULATE.input
function data_api:command/calculate/math/range/loop {name:"*min", range:"<="}

# Close
scoreboard players operation *output temp.data_api.operation = *max temp.data_api.operation
scoreboard players operation *output temp.data_api.operation -= *min temp.data_api.operation
