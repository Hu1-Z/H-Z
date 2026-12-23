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
execute if score @s temp.data_api.operation = *temp temp.data_api.operation run scoreboard players set *bool temp.data_api.operation 1
execute if score *bool temp.data_api.operation matches 1 run scoreboard players add @s temp.data_api.operation2 1
execute if score *bool temp.data_api.operation matches 1 run scoreboard players operation *tally temp.data_api.operation += *store temp.data_api.operation
execute if score *bool temp.data_api.operation matches 1 run scoreboard players remove *tally temp.data_api.operation 1
execute if score *bool temp.data_api.operation matches 1 run scoreboard players reset *store temp.data_api.operation
execute if score *bool temp.data_api.operation matches 1 store result storage data_api:temp CALCULATE.check int 1 run scoreboard players get *tally temp.data_api.operation
execute if score *bool temp.data_api.operation matches 1 run function data_api:command/calculate/math/median/remove with storage data_api:temp CALCULATE
execute if score *bool temp.data_api.operation matches 1 run scoreboard players set *bool temp.data_api.operation 0

# Close
data remove storage data_api:temp CALCULATE.temp2[0]
execute if data storage data_api:temp CALCULATE.temp2[] run function data_api:command/calculate/math/mode/macro
