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
execute store result score *input temp.data_api.operation run data get storage data_api:temp CALCULATE.input
execute store result score *input2 temp.data_api.operation run data get storage data_api:temp CALCULATE.input2
execute store result score *output temp.data_api.operation run data get storage data_api:temp CALCULATE.input

# If Data
execute if data storage data_api:temp CALCULATE{operation:"add"} run function data_api:command/calculate/math/add
execute if data storage data_api:temp CALCULATE{operation:"subtract"} run function data_api:command/calculate/math/subtract
execute if data storage data_api:temp CALCULATE{operation:"multiply"} run function data_api:command/calculate/math/multiply
execute if data storage data_api:temp CALCULATE{operation:"divide"} run function data_api:command/calculate/math/divide
execute if data storage data_api:temp CALCULATE{operation:"square"} run function data_api:command/calculate/math/square
execute if data storage data_api:temp CALCULATE{operation:"square_root"} run function data_api:command/calculate/math/square_root/main
execute if data storage data_api:temp CALCULATE{operation:"range"} run function data_api:command/calculate/math/range/main
execute if data storage data_api:temp CALCULATE{operation:"mean"} run function data_api:command/calculate/math/mean/main
execute if data storage data_api:temp CALCULATE{operation:"median"} run function data_api:command/calculate/math/median/main
execute if data storage data_api:temp CALCULATE{operation:"mode"} run function data_api:command/calculate/math/mode/main
