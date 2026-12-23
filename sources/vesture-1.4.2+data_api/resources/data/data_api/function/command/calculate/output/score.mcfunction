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


# Store Data
$execute if data storage data_api:temp CALCULATE{restricted_output:false} store result score $(name) $(objective) run data get storage data_api:temp CALCULATE.result
$execute if data storage data_api:temp CALCULATE{restricted_output:true} run scoreboard players operation $(name) $(objective) = *output temp.data_api.operation

# Close
execute if data storage data_api:temp CALCULATE.output{feedback:true} run data modify storage data_api:temp CALCULATE.output set value "feedback"
execute if data storage data_api:temp CALCULATE.output.score{feedback:true} run data modify storage data_api:temp CALCULATE.output set value "feedback"
