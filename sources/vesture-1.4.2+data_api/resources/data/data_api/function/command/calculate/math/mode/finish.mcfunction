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
execute store result score *test temp.data_api.operation run data get storage data_api:temp CALCULATE.temp2[0].value
execute store result score *test2 temp.data_api.operation run data get storage data_api:temp CALCULATE.temp2[1].value

# Modify Data
execute if data storage data_api:temp CALCULATE.temp2[1] if score *test temp.data_api.operation < *test2 temp.data_api.operation run function data_api:command/calculate/math/mode/remove {check:0}
execute if data storage data_api:temp CALCULATE.temp2[1] if score *test temp.data_api.operation >= *test2 temp.data_api.operation run function data_api:command/calculate/math/mode/remove {check:1}

# Close
execute if data storage data_api:temp CALCULATE.temp2[1] run function data_api:command/calculate/math/mode/finish
