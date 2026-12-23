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
$data modify entity @n[type=minecraft:armor_stand, tag=temp.data_api.item] ArmorItems[3] set from storage data_api:temp CALCULATE.player.EnderItems[{Slot:$(Slot)b}]

# Modify Data
$item replace entity @s enderchest.$(Slot) from entity @n[type=minecraft:armor_stand, tag=temp.data_api.item] armor.head

# Close
kill @e[type=minecraft:armor_stand, tag=temp.data_api.item]
