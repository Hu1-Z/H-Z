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


# Modify Data (max)
scoreboard players reset *dummy temp.data_api.operation
scoreboard players reset *store temp.data_api.operation
scoreboard players set *tally temp.data_api.operation -1
data modify storage data_api:temp CALCULATE.temp2 set from storage data_api:temp CALCULATE.temp
function data_api:command/calculate/math/median/macro {range:">="}
execute store result storage data_api:temp CALCULATE.check int 1 run scoreboard players get *tally temp.data_api.operation
function data_api:command/calculate/math/median/remove with storage data_api:temp CALCULATE

# Modify Data (min)
scoreboard players reset *dummy temp.data_api.operation
scoreboard players reset *store temp.data_api.operation
scoreboard players set *tally temp.data_api.operation -1
data modify storage data_api:temp CALCULATE.temp2 set from storage data_api:temp CALCULATE.temp
function data_api:command/calculate/math/median/macro {range:"<="}
execute store result storage data_api:temp CALCULATE.check int 1 run scoreboard players get *tally temp.data_api.operation
function data_api:command/calculate/math/median/remove with storage data_api:temp CALCULATE

# Close
execute store result score *count temp.data_api.operation run data get storage data_api:temp CALCULATE.temp
execute if score *count temp.data_api.operation matches 3.. run function data_api:command/calculate/math/median/loop
