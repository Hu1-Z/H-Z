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
scoreboard objectives add temp.data_api.operation dummy
$data modify storage data_api:temp CALCULATE set value $(args)

# Functions
function data_api:command/calculate/fetch
function data_api:command/calculate/math
function data_api:command/calculate/output

# Close
scoreboard objectives remove temp.data_api.operation
data remove storage data_api:temp CALCULATE
