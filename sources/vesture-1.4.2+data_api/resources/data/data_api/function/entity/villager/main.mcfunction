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
scoreboard objectives add temp.data_api.store dummy
execute store result score @s temp.data_api.store run data get entity @s VillagerData.level

# If Score
execute if data entity @s Offers unless score @s temp.data_api.store = @s entt.Villager run function data_api:entity/villager/level_up

# Close
scoreboard objectives remove temp.data_api.store
tag @s remove ping.data_api.level
