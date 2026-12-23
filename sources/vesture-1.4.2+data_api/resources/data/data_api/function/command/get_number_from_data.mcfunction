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
scoreboard objectives add temp.data_api.number dummy
execute if data storage data_api:temp DATA{} run data modify storage data_api:temp DATA.ping set value true

# Modify Data
execute if data storage data_api:temp DATA{} run function data_api:command/get_from_data
execute if data storage data_api:temp DATA{ping:true} run data modify storage data_api:temp DATA set value 0

# Modify Score
execute store result score *count temp.data_api.number run data get storage data_api:temp DATA
execute store result storage data_api:temp DATA int 1 run scoreboard players get *count temp.data_api.number

# Close
scoreboard objectives remove temp.data_api.number
