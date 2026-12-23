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


# List (subtract)
execute if data storage data_api:temp CALCULATE{operation:2} run data modify storage data_api:temp CALCULATE.operation set value "subtract"
execute if data storage data_api:temp CALCULATE{operation:2b} run data modify storage data_api:temp CALCULATE.operation set value "subtract"
execute if data storage data_api:temp CALCULATE{operation:"-"} run data modify storage data_api:temp CALCULATE.operation set value "subtract"
execute if data storage data_api:temp CALCULATE{operation:"sub"} run data modify storage data_api:temp CALCULATE.operation set value "subtract"
execute if data storage data_api:temp CALCULATE{operation:"subtract"} run data modify storage data_api:temp CALCULATE.restricted_output set value true
# List (multiply)
execute if data storage data_api:temp CALCULATE{operation:3} run data modify storage data_api:temp CALCULATE.operation set value "multiply"
execute if data storage data_api:temp CALCULATE{operation:3b} run data modify storage data_api:temp CALCULATE.operation set value "multiply"
execute if data storage data_api:temp CALCULATE{operation:"*"} run data modify storage data_api:temp CALCULATE.operation set value "multiply"
execute if data storage data_api:temp CALCULATE{operation:"×"} run data modify storage data_api:temp CALCULATE.operation set value "multiply"
execute if data storage data_api:temp CALCULATE{operation:"x"} run data modify storage data_api:temp CALCULATE.operation set value "multiply"
execute if data storage data_api:temp CALCULATE{operation:"multi"} run data modify storage data_api:temp CALCULATE.operation set value "multiply"
execute if data storage data_api:temp CALCULATE{operation:"multiply"} run data modify storage data_api:temp CALCULATE.restricted_output set value true
# List (divide)
execute if data storage data_api:temp CALCULATE{operation:4} run data modify storage data_api:temp CALCULATE.operation set value "divide"
execute if data storage data_api:temp CALCULATE{operation:4b} run data modify storage data_api:temp CALCULATE.operation set value "divide"
execute if data storage data_api:temp CALCULATE{operation:"/"} run data modify storage data_api:temp CALCULATE.operation set value "divide"
execute if data storage data_api:temp CALCULATE{operation:"÷"} run data modify storage data_api:temp CALCULATE.operation set value "divide"
execute if data storage data_api:temp CALCULATE{operation:"div"} run data modify storage data_api:temp CALCULATE.operation set value "divide"
execute if data storage data_api:temp CALCULATE{operation:"divide"} run data modify storage data_api:temp CALCULATE.restricted_output set value true
# List (square)
execute if data storage data_api:temp CALCULATE{operation:5} run data modify storage data_api:temp CALCULATE.operation set value "square"
execute if data storage data_api:temp CALCULATE{operation:5b} run data modify storage data_api:temp CALCULATE.operation set value "square"
execute if data storage data_api:temp CALCULATE{operation:"^"} run data modify storage data_api:temp CALCULATE.operation set value "square"
execute if data storage data_api:temp CALCULATE{operation:"^2"} run data modify storage data_api:temp CALCULATE.operation set value "square"
execute if data storage data_api:temp CALCULATE{operation:"sq"} run data modify storage data_api:temp CALCULATE.operation set value "square"
execute if data storage data_api:temp CALCULATE{operation:"square"} run data modify storage data_api:temp CALCULATE.restricted_output set value true
# List (square root)
execute if data storage data_api:temp CALCULATE{operation:6} run data modify storage data_api:temp CALCULATE.operation set value "square_root"
execute if data storage data_api:temp CALCULATE{operation:6b} run data modify storage data_api:temp CALCULATE.operation set value "square_root"
execute if data storage data_api:temp CALCULATE{operation:"√"} run data modify storage data_api:temp CALCULATE.operation set value "square_root"
execute if data storage data_api:temp CALCULATE{operation:"sqrt"} run data modify storage data_api:temp CALCULATE.operation set value "square_root"
execute if data storage data_api:temp CALCULATE{operation:"square_root"} run data modify storage data_api:temp CALCULATE.restricted_output set value true
# List (range)
execute if data storage data_api:temp CALCULATE{operation:7} run data modify storage data_api:temp CALCULATE.operation set value "range"
execute if data storage data_api:temp CALCULATE{operation:7b} run data modify storage data_api:temp CALCULATE.operation set value "range"
execute if data storage data_api:temp CALCULATE{operation:"range"} run data modify storage data_api:temp CALCULATE.array set value true
execute if data storage data_api:temp CALCULATE{operation:"range"} run data modify storage data_api:temp CALCULATE.restricted_output set value true
# List (mean)
execute if data storage data_api:temp CALCULATE{operation:8} run data modify storage data_api:temp CALCULATE.operation set value "mean"
execute if data storage data_api:temp CALCULATE{operation:8b} run data modify storage data_api:temp CALCULATE.operation set value "mean"
execute if data storage data_api:temp CALCULATE{operation:"avg"} run data modify storage data_api:temp CALCULATE.operation set value "mean"
execute if data storage data_api:temp CALCULATE{operation:"average"} run data modify storage data_api:temp CALCULATE.operation set value "mean"
execute if data storage data_api:temp CALCULATE{operation:"mean"} run data modify storage data_api:temp CALCULATE.array set value true
execute if data storage data_api:temp CALCULATE{operation:"mean"} run data modify storage data_api:temp CALCULATE.restricted_output set value true
# List (median)
execute if data storage data_api:temp CALCULATE{operation:9} run data modify storage data_api:temp CALCULATE.operation set value "median"
execute if data storage data_api:temp CALCULATE{operation:9b} run data modify storage data_api:temp CALCULATE.operation set value "median"
execute if data storage data_api:temp CALCULATE{operation:"median"} run data modify storage data_api:temp CALCULATE.array set value true
execute if data storage data_api:temp CALCULATE{operation:"median"} run data modify storage data_api:temp CALCULATE.restricted_output set value true
# List (mode)
execute if data storage data_api:temp CALCULATE{operation:10} run data modify storage data_api:temp CALCULATE.operation set value "mode"
execute if data storage data_api:temp CALCULATE{operation:10b} run data modify storage data_api:temp CALCULATE.operation set value "mode"
execute if data storage data_api:temp CALCULATE{operation:"mode"} run data modify storage data_api:temp CALCULATE.array set value true
execute unless data storage data_api:temp CALCULATE{restricted_output:true} run data modify storage data_api:temp CALCULATE.restricted_output set value false

# Check Data
execute if data storage data_api:temp CALCULATE{operation:"subtract"} run tag @s add temp.data_api.whitelist
execute if data storage data_api:temp CALCULATE{operation:"multiply"} run tag @s add temp.data_api.whitelist
execute if data storage data_api:temp CALCULATE{operation:"divide"} run tag @s add temp.data_api.whitelist
execute if data storage data_api:temp CALCULATE{operation:"square"} run tag @s add temp.data_api.whitelist
execute if data storage data_api:temp CALCULATE{operation:"square_root"} run tag @s add temp.data_api.whitelist
execute if data storage data_api:temp CALCULATE{operation:"range"} run tag @s add temp.data_api.whitelist
execute if data storage data_api:temp CALCULATE{operation:"mean"} run tag @s add temp.data_api.whitelist
execute if data storage data_api:temp CALCULATE{operation:"median"} run tag @s add temp.data_api.whitelist
execute if data storage data_api:temp CALCULATE{operation:"mode"} run tag @s add temp.data_api.whitelist

# Close
execute as @s[tag=!temp.data_api.whitelist] run data modify storage data_api:temp CALCULATE.operation set value "add"
execute if data storage data_api:temp CALCULATE{operation:"add"} run data modify storage data_api:temp CALCULATE.restricted_output set value true
tag @s remove temp.data_api.whitelist
