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
summon minecraft:armor_stand ~ -100 ~ {Tags:["temp.data_api.item"]}
$item replace entity @n[type=minecraft:armor_stand, tag=temp.data_api.item] armor.head from entity @s $(slot)

# Data
$execute as @n[type=minecraft:armor_stand, tag=temp.data_api.item] run data modify entity @s ArmorItems[3].id set from entity @s ArmorItems[3].components."minecraft:custom_data".custom_hat_data.$(mode).id
$execute as @n[type=minecraft:armor_stand, tag=temp.data_api.item] run data modify entity @s ArmorItems[3].components."minecraft:custom_model_data" set from entity @s ArmorItems[3].components."minecraft:custom_data".custom_hat_data.$(mode).custom_model_data
$data modify entity @n[type=minecraft:armor_stand, tag=temp.data_api.item] ArmorItems[3].components."minecraft:custom_data".custom_hat_data.wearing set value $(validity)
$item replace entity @s $(slot) from entity @n[type=minecraft:armor_stand, tag=temp.data_api.item] armor.head

# Close
kill @e[type=minecraft:armor_stand, tag=temp.data_api.item]
tag @s remove ping.data_api.custom_hat
