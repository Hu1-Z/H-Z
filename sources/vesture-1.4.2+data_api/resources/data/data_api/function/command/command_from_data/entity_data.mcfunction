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


# Modify Data
$execute as @n[tag=temp.data_api.operator] at @s run data modify entity @s {} merge from entity @n[type=minecraft:armor_stand, tag=temp.data_api.item] ArmorItems[3].components."minecraft:custom_data".$(tag).entity_data

# Close
advancement grant @p[tag=temp.data_api.player] only data_api:player_interacted_with_entity/custom_mob dyes
advancement grant @p[tag=temp.data_api.player] only data_api:player_interacted_with_entity/custom_mob name_tag
