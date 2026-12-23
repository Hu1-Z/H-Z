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
execute as @n[type=minecraft:armor_stand, tag=temp.data_api.item] run data modify entity @s ArmorItems[3].components."minecraft:custom_data".id set from entity @s ArmorItems[3].id
data modify entity @n[type=minecraft:armor_stand, tag=temp.data_api.item] ArmorItems[3].components."minecraft:custom_data" merge value {drops_from_inventory:true, has_temporary_data:true, pack:"mojang:minecraft"}

# Close
execute as @n[type=minecraft:armor_stand, tag=temp.data_api.item] run function data_api:command/function_array/from_storage {storage:"data_api:store", nbt:"DATA.item_tags"}
