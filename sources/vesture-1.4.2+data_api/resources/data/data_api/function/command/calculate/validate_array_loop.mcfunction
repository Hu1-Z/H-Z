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
data modify storage data_api:temp DATA set from storage data_api:temp CALCULATE.input[0]
function data_api:command/get_number_from_data

# Modify Data
data modify storage data_api:temp CALCULATE.temp append from storage data_api:temp DATA
data remove storage data_api:temp CALCULATE.input[0]
data remove storage data_api:temp DATA

# Close
execute if data storage data_api:temp CALCULATE.input[] run function data_api:command/calculate/validate_array_loop
