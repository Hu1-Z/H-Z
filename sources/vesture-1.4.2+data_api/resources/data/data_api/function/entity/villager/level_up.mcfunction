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
scoreboard players operation @s entt.Villager = @s temp.data_api.store

# Function
function data_api:command/function_array/from_storage_channel_1 {storage:"data_api:store", nbt:"ENTITY.\"minecraft:villager\".level_up"}

# Close
scoreboard players reset @s[scores={entt.Villager=5..}] entt.Villager
