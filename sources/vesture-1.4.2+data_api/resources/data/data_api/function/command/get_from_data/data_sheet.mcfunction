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
data modify storage data_api:temp MACRO.function set from storage data_api:temp DATA
function data_api:command/macro/function with storage data_api:temp MACRO

# Modify Data
data modify storage data_api:temp DATA set from storage library:temp ITEM
data remove storage library:temp ITEM

# Close
data modify storage data_api:temp DATA.validate_check set value false
data remove storage data_api:temp MACRO
