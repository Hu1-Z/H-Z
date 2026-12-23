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
$loot insert ~ -64 ~ loot $(loot_table)
data modify storage data_api:temp DATA set from block ~ -64 ~ Items[{Slot:0b}]

# Close
setblock ~ -64 ~ minecraft:bedrock
