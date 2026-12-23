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
$execute if data storage data_api:temp CALCULATE{restricted_output:false} run data modify storage $(storage) $(nbt) set from storage data_api:temp CALCULATE.result
$execute if data storage data_api:temp CALCULATE{restricted_output:true} store result storage $(storage) $(nbt) $(type) 1 run scoreboard players get *output temp.data_api.operation

# Close
execute if data storage data_api:temp CALCULATE.output{feedback:true} run data modify storage data_api:temp CALCULATE.output set value "feedback"
