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
$item replace entity @s $(slot) with minecraft:air

# Modify Data
data modify storage data_api:temp MACRO merge value {type:"minecraft:item", position:"~ ~ ~" }
execute as @s[tag=ping.data_api.drop] run data modify storage data_api:temp MACRO.nbt.PickupDelay set value 40s
execute unless data storage data_api:temp MACRO.nbt.PickupDelay run data modify storage data_api:temp MACRO.nbt.PickupDelay set value 0s
data modify storage data_api:temp MACRO.nbt.Item set from entity @n[type=minecraft:armor_stand, tag=temp.data_api.item] ArmorItems[3]

# Function
function data_api:command/macro/summon with storage data_api:temp MACRO

# Close
kill @e[type=minecraft:armor_stand, tag=temp.data_api.item]
data remove storage data_api:temp MACRO
