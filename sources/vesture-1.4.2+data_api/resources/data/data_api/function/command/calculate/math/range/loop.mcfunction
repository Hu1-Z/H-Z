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
$execute if score *temp temp.data_api.operation $(range) $(name) temp.data_api.operation run scoreboard players operation $(name) temp.data_api.operation = *temp temp.data_api.operation
$execute unless score $(name) temp.data_api.operation matches -2147483648.. run scoreboard players operation $(name) temp.data_api.operation = *temp temp.data_api.operation

# Close
data remove storage data_api:temp CALCULATE.temp[0]
$execute if data storage data_api:temp CALCULATE.temp[] run function data_api:command/calculate/math/range/loop {name:"$(name)", range:"$(range)"}
