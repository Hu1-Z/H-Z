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
$tag $(entity) add temp.data_api.calculate

# If Entity
execute as @a[tag=temp.data_api.calculate] run function data_api:command/calculate/output/player/main with storage data_api:temp CALCULATE.output
$execute if data storage data_api:temp CALCULATE{restricted_output:false} as @e[type=!minecraft:player, tag=temp.data_api.calculate] run data modify entity @s $(nbt) set from storage data_api:temp CALCULATE.result
$execute if data storage data_api:temp CALCULATE{restricted_output:true} as @e[type=!minecraft:player, tag=temp.data_api.calculate] store result entity @s $(nbt) $(type) 1 run scoreboard players get *output temp.data_api.operation

# Close
execute if data storage data_api:temp CALCULATE.output{feedback:true} run data modify storage data_api:temp CALCULATE.output set value "feedback"
tag @e remove temp.data_api.calculate
