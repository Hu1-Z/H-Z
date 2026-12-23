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
data modify storage data_api:temp CALCULATE.temp2 set from storage data_api:temp CALCULATE.temp

# Modify Score
summon minecraft:marker ~ ~ ~ {Tags:["temp.data_api.init", "temp.data_api.number"]}
execute store result score @n[type=minecraft:marker, tag=temp.data_api.init, tag=temp.data_api.number] temp.data_api.operation run data get storage data_api:temp CALCULATE.temp[0]
scoreboard players reset *store temp.data_api.operation
scoreboard players set *tally temp.data_api.operation 0
execute as @n[type=minecraft:marker, tag=temp.data_api.init, tag=temp.data_api.number] run function data_api:command/calculate/math/mode/macro
tag @n[type=minecraft:marker, tag=temp.data_api.init, tag=temp.data_api.number] remove temp.data_api.init

# Close
execute if data storage data_api:temp CALCULATE.temp[] run function data_api:command/calculate/math/mode/loop
