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
$data modify storage data_api:temp MACRO set from entity @s ArmorItems[3].components."minecraft:custom_data".$(tag).playsound

# Validate
execute unless data storage data_api:temp MACRO.sound run data modify storage data_api:temp MACRO set value {}
$execute unless data storage data_api:temp MACRO.sound run data modify storage data_api:temp MACRO.sound set from entity @s ArmorItems[3].components."minecraft:custom_data".$(tag).playsound
execute unless data storage data_api:temp MACRO.channel run data modify storage data_api:temp MACRO.channel set value "player"
execute unless data storage data_api:temp MACRO.position run data modify storage data_api:temp MACRO.position set value "~ ~ ~"
execute unless data storage data_api:temp MACRO.volume run data modify storage data_api:temp MACRO.volume set value 1
execute unless data storage data_api:temp MACRO.pitch run data modify storage data_api:temp MACRO.pitch set value 1

# Target
execute unless data storage data_api:temp MACRO.target if entity @e[tag=temp.data_api.operator, tag=!temp.data_api.player] run data modify storage data_api:temp MACRO.target set value "@a"
execute unless data storage data_api:temp MACRO.target run data modify storage data_api:temp MACRO.target set value "@s"

# Close
execute as @e[tag=temp.data_api.operator] at @s run function data_api:command/macro/playsound with storage data_api:temp MACRO
data remove storage data_api:temp MACRO
