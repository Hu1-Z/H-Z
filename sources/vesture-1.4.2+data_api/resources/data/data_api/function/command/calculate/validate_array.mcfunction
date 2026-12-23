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
execute unless data storage data_api:temp CALCULATE.input[] run data modify storage data_api:temp CALCULATE.temp set from storage data_api:temp CALCULATE.input

# Modify Data
execute if data storage data_api:temp CALCULATE.temp run data remove storage data_api:temp CALCULATE.input
execute if data storage data_api:temp CALCULATE.temp run data modify storage data_api:temp CALCULATE.input append from storage data_api:temp CALCULATE.temp
data remove storage data_api:temp CALCULATE.temp

# Function
function data_api:command/calculate/validate_array_loop
data modify storage data_api:temp CALCULATE.input set from storage data_api:temp CALCULATE.temp

# Close
data remove storage data_api:temp CALCULATE.temp
