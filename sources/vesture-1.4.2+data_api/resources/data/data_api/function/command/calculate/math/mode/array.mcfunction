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
execute store result storage data_api:temp CALCULATE.temp2.id int 1 run scoreboard players get @s temp.data_api.operation
execute store result storage data_api:temp CALCULATE.temp2.value int 1 run scoreboard players get @s temp.data_api.operation2

# Modify Data
data modify storage data_api:temp CALCULATE.temp append from storage data_api:temp CALCULATE.temp2

# Close
data remove storage data_api:temp CALCULATE.temp2
kill @s
