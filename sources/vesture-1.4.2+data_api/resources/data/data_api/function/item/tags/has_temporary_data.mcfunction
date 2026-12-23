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
scoreboard objectives add temp.data_api.count dummy

# Modify Data
data remove entity @s Item.components."minecraft:custom_data".id
data remove entity @s Item.components."minecraft:custom_data".drops_from_inventory
data remove entity @s Item.components."minecraft:custom_data".tags
data remove entity @s Item.components."minecraft:custom_data".pack
data remove entity @s Item.components."minecraft:custom_data".has_temporary_data

# Check
execute store result score @s temp.data_api.count run data get entity @s Item.components."minecraft:custom_data"
data remove entity @s[scores={temp.data_api.count=0}] Item.components."minecraft:custom_data"

# Close
data modify entity @s PickupDelay set value 0
scoreboard objectives remove temp.data_api.count
