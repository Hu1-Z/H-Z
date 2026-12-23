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
$execute if data entity @n[type=minecraft:armor_stand, tag=temp.data_api.item] ArmorItems[3].components."minecraft:custom_data".$(tag){on_target:true} run function data_api:command/command_from_data/on_target with entity @s {}
$execute unless data entity @n[type=minecraft:armor_stand, tag=temp.data_api.item] ArmorItems[3].components."minecraft:custom_data".$(tag){on_target:true} run tag @s add temp.data_api.operator
tag @s add temp.data_api.player

# Modify Data
$execute as @n[type=minecraft:armor_stand, tag=temp.data_api.item] unless data entity @s ArmorItems[3].components."minecraft:custom_data".$(tag){max_uses:0} run tag @s add ping.data_api.uses
$execute as @n[type=minecraft:armor_stand, tag=ping.data_api.uses,tag=temp.data_api.item] if data entity @s ArmorItems[3].components."minecraft:custom_data".$(tag).predicate run function data_api:command/command_from_data/predicate with entity @s ArmorItems[3].components."minecraft:custom_data".$(tag)
$execute as @n[type=minecraft:armor_stand, tag=ping.data_api.uses,tag=temp.data_api.item] run function data_api:command/command_from_data/list {tag:"$(tag)"}
$item replace entity @s $(slot) from entity @n[type=minecraft:armor_stand, tag=temp.data_api.item, tag=!ping.data_api.break, tag=ping.data_api.update] armor.head
$execute if entity @n[type=minecraft:armor_stand, tag=temp.data_api.item, tag=ping.data_api.break] run function data_api:command/break_item {slot:"$(slot)"}

# Close
kill @e[type=minecraft:armor_stand, tag=temp.data_api.item]
tag @e remove temp.data_api.operator
tag @e remove temp.data_api.player
