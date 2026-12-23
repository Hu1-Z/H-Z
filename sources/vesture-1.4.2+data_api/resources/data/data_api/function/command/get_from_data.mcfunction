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
execute unless data storage data_api:temp DATA.validate_check run data modify storage data_api:temp DATA.validate_check set value true

# List
execute if data storage data_api:temp DATA{validate_check:true} if data storage data_api:temp DATA.block run function data_api:command/get_from_data/block with storage data_api:temp DATA
execute if data storage data_api:temp DATA{validate_check:true} if data storage data_api:temp DATA.entity run function data_api:command/get_from_data/entity with storage data_api:temp DATA
execute if data storage data_api:temp DATA{validate_check:true} if data storage data_api:temp DATA.loot run function data_api:command/get_from_data/loot with storage data_api:temp DATA
execute if data storage data_api:temp DATA{validate_check:true} if data storage data_api:temp DATA.loot_table run function data_api:command/get_from_data/loot_table with storage data_api:temp DATA
execute if data storage data_api:temp DATA{validate_check:true} if data storage data_api:temp DATA.min run function data_api:command/get_from_data/range with storage data_api:temp DATA
execute if data storage data_api:temp DATA{validate_check:true} if data storage data_api:temp DATA.score run function data_api:command/get_from_data/score with storage data_api:temp DATA.score
execute if data storage data_api:temp DATA{validate_check:true} if data storage data_api:temp DATA.storage run function data_api:command/get_from_data/storage with storage data_api:temp DATA

# Close
data remove storage data_api:temp DATA.validate_check
