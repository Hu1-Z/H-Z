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
execute if data storage data_api:temp DATA unless data storage data_api:temp DATA{} run function data_api:command/get_from_data/data_sheet

# Modify Data
execute unless data storage data_api:temp DATA{validate_check:false} run function data_api:command/get_from_data

# Close
data remove storage data_api:temp DATA.count
data remove storage data_api:temp DATA.Slot
