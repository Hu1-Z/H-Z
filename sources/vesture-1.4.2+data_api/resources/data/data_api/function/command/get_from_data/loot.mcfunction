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
setblock ~ -64 ~ minecraft:barrel

# Data
$loot insert ~ -64 ~ loot $(loot)
data modify storage data_api:temp DATA set from block ~ -64 ~ Items[{Slot:0b}]

# Close
data remove storage data_api:temp DATA.validate_check
setblock ~ -64 ~ minecraft:bedrock
