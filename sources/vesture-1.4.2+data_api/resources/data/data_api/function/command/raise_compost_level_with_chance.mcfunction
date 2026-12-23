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
scoreboard objectives add temp.data_api.random dummy
execute store result score *random temp.data_api.random run random value 0..100

# If Score
particle minecraft:composter ~0.5 ~0.7 ~0.5 0.2 0.2 0.2 0 5
playsound minecraft:block.composter.fill block @a ~ ~ ~ 0.3 0.8
$execute if score *random temp.data_api.random matches 1..$(chance) run function data_api:command/raise_compost_level
execute if block ~ ~ ~ minecraft:composter[level=0] run function data_api:command/raise_compost_level

# Close
scoreboard objectives remove temp.data_api.random
