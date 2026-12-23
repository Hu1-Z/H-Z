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
scoreboard objectives add data_api.Settings dummy

# Function
execute unless score *update data_api.Settings matches 10603 run function data_api:reload/main

# Close
execute if score *load data_api.Settings matches 1 if score *loadText data_api.Toggle matches 1 run function data_api:reload/feedback
execute unless score *load data_api.Settings matches 1 run function data_api:reload/loop
