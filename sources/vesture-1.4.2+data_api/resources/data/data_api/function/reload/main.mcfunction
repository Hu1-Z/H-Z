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
tellraw GenMode {"translate":"ERROR: update.data_api.mismatch","color":"red"}

# Functions
function data_api:reload/objectives
function data_api:reload/settings
function data_api:reload/storage

# Close
scoreboard players set *update data_api.Settings 10603
scoreboard players set *minecraft data_api.Settings 12101
