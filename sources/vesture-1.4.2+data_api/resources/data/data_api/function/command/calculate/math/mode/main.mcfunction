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
function data_api:command/calculate/validate_array
scoreboard objectives add temp.data_api.operation dummy
scoreboard objectives add temp.data_api.operation2 dummy

# Modify Score
data modify storage data_api:temp CALCULATE.temp set from storage data_api:temp CALCULATE.input
function data_api:command/calculate/math/mode/loop

# Modify Entity
data remove storage data_api:temp CALCULATE.temp
data remove storage data_api:temp CALCULATE.temp2
execute as @e[type=minecraft:marker, tag=temp.data_api.number] run function data_api:command/calculate/math/mode/array

# Modify Data
data modify storage data_api:temp CALCULATE.temp2 set from storage data_api:temp CALCULATE.temp
execute if data storage data_api:temp CALCULATE{restricted_output:true} if data storage data_api:temp CALCULATE.temp2[1] run function data_api:command/calculate/math/mode/finish

# Close
data modify storage data_api:temp CALCULATE.result append from storage data_api:temp CALCULATE.temp[].id
execute store result score *output temp.data_api.operation run data get storage data_api:temp CALCULATE.temp[0].id
scoreboard objectives remove temp.data_api.operation2
