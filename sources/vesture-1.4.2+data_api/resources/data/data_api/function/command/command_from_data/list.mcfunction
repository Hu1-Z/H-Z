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
$execute if data entity @s ArmorItems[3].components."minecraft:custom_data".$(tag).max_uses as @n[type=minecraft:armor_stand, tag=temp.data_api.item] run function data_api:command/command_from_data/max_uses {tag:"$(tag)"}
$execute if data entity @s ArmorItems[3].components."minecraft:custom_data".$(tag).apply_damage run function data_api:command/command_from_data/apply_damage {tag:"$(tag)"}

# If Data
$execute if data entity @s[tag=!ping.data_api.break] ArmorItems[3].components."minecraft:custom_data".$(tag).function run function data_api:command/command_from_data/function {tag:"$(tag)"}
$execute if data entity @s[tag=!ping.data_api.break] ArmorItems[3].components."minecraft:custom_data".$(tag).loot run function data_api:command/command_from_data/loot {tag:"$(tag)"}
$execute if data entity @s[tag=!ping.data_api.break] ArmorItems[3].components."minecraft:custom_data".$(tag).particle run function data_api:command/command_from_data/particle {tag:"$(tag)"}
$execute if data entity @s[tag=!ping.data_api.break] ArmorItems[3].components."minecraft:custom_data".$(tag).playsound run function data_api:command/command_from_data/playsound {tag:"$(tag)"}
$execute if data entity @s[tag=!ping.data_api.break] ArmorItems[3].components."minecraft:custom_data".$(tag).summon run function data_api:command/command_from_data/summon {tag:"$(tag)"}
$execute if data entity @s[tag=!ping.data_api.break] ArmorItems[3].components."minecraft:custom_data".$(tag).run_command run function data_api:command/command_from_data/run_command {tag:"$(tag)"}
$execute if data entity @s[tag=!ping.data_api.break] ArmorItems[3].components."minecraft:custom_data".$(tag).entity_data run function data_api:command/command_from_data/entity_data {tag:"$(tag)"}

# Modify Data
$execute unless data entity @s ArmorItems[3].components."minecraft:custom_data".$(tag).apply_damage if data entity @s ArmorItems[3].components."minecraft:custom_data".$(tag){delete:true} run function data_api:command/command_from_data/delete {tag:"$(tag)"}
$execute if data entity @s ArmorItems[3].components."minecraft:custom_data".$(tag).swap run function data_api:command/command_from_data/swap {tag:"$(tag)"}
$execute if data entity @s ArmorItems[3].components."minecraft:custom_data".$(tag).convert_item run function data_api:command/command_from_data/convert_item {tag:"$(tag)"}
$execute unless data entity @s ArmorItems[3].components."minecraft:custom_data".$(tag){delete:true} run tag @s remove ping.data_api.break
# Close
scoreboard players set @a[tag=temp.data_api.player] item.HandCooldown 5
scoreboard players set @a[tag=temp.data_api.player] item.TickCooldown 5
