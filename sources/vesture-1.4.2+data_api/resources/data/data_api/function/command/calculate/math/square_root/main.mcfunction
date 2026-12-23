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
scoreboard players set *output temp.data_api.operation 0
scoreboard players set *mode temp.data_api.operation 4

# Function
function data_api:command/calculate/math/square_root/loop

# Close
execute if score *sqrt temp.data_api.operation > *input temp.data_api.operation run scoreboard players remove *output temp.data_api.operation 1
