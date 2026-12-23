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
execute if data storage data_api:temp CALCULATE.output{} unless data storage data_api:temp CALCULATE.output.type run data modify storage data_api:temp CALCULATE.output.type set value "int"

# If Data
execute if data storage data_api:temp CALCULATE.output.block run function data_api:command/calculate/output/block with storage data_api:temp CALCULATE.output
execute if data storage data_api:temp CALCULATE.output.entity run function data_api:command/calculate/output/entity with storage data_api:temp CALCULATE.output
execute if data storage data_api:temp CALCULATE.output.score run function data_api:command/calculate/output/score with storage data_api:temp CALCULATE.output.score
execute if data storage data_api:temp CALCULATE.output.storage run function data_api:command/calculate/output/storage with storage data_api:temp CALCULATE.output

# Close
execute unless data storage data_api:temp CALCULATE.output run data modify storage data_api:temp CALCULATE.output set value "feedback"
execute if data storage data_api:temp CALCULATE{output:"feedback"} run function data_api:command/calculate/output/feedback
