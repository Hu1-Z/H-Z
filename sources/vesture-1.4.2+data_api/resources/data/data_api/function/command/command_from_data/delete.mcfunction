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


# If Data
$execute if data entity @s ArmorItems[3].components."minecraft:custom_data".$(tag){max_uses:0} run item replace entity @s armor.head with minecraft:air
$execute unless data entity @s ArmorItems[3].components."minecraft:custom_data".$(tag).max_uses run item replace entity @s armor.head with minecraft:air

# Close
tag @s add ping.data_api.update
