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
execute store result score *temp temp.data_api.operation run data get storage data_api:temp CALCULATE.temp2[0]
scoreboard players add *store temp.data_api.operation 1

# Modify Score
$execute if score *temp temp.data_api.operation $(range) *dummy temp.data_api.operation run scoreboard players set *bool temp.data_api.operation 1
execute unless score *dummy temp.data_api.operation matches -2147483648.. run scoreboard players set *bool temp.data_api.operation 1
execute if score *bool temp.data_api.operation matches 1 run scoreboard players operation *dummy temp.data_api.operation = *temp temp.data_api.operation
execute if score *bool temp.data_api.operation matches 1 run scoreboard players operation *tally temp.data_api.operation += *store temp.data_api.operation
execute if score *bool temp.data_api.operation matches 1 run scoreboard players reset *store temp.data_api.operation
execute if score *bool temp.data_api.operation matches 1 run scoreboard players set *bool temp.data_api.operation 0

# Close
data remove storage data_api:temp CALCULATE.temp2[0]
$execute if data storage data_api:temp CALCULATE.temp2[] run function data_api:command/calculate/math/median/macro {range:"$(range)"}
