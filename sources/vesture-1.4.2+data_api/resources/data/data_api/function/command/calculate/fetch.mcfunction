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
data remove storage data_api:temp DATA

# Operation
execute if data storage data_api:temp CALCULATE.operation{} run function data_api:command/get_from_data
function data_api:command/calculate/validate
data remove storage data_api:temp DATA

# Input 1
data modify storage data_api:temp DATA set from storage data_api:temp CALCULATE.input
execute if data storage data_api:temp CALCULATE{array:true} unless data storage data_api:temp CALCULATE.input run function data_api:command/get_number_from_data
execute unless data storage data_api:temp CALCULATE{array:true} run function data_api:command/get_number_from_data
data modify storage data_api:temp CALCULATE.input set from storage data_api:temp DATA
data remove storage data_api:temp DATA

# Input 2
data modify storage data_api:temp DATA set from storage data_api:temp CALCULATE.input2
function data_api:command/get_number_from_data
data modify storage data_api:temp CALCULATE.input2 set from storage data_api:temp DATA
data remove storage data_api:temp DATA
