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
data modify storage data_api:temp MACRO set value {type:"minecraft:item",position:"~ ~ ~"}
$data modify storage data_api:temp MACRO.nbt.Item set from entity @n[type=minecraft:marker, tag=temp.data_api.target2] data.Items[{Slot:$(number)b}]

# Display
function data_api:command/macro/summon with storage data_api:temp MACRO
$data remove entity @n[type=minecraft:marker, tag=temp.data_api.target2] data.Items[{Slot:$(number)b}]
schedule function data_api:block/crafter/update 2t
tag @n[type=minecraft:marker, tag=temp.data_api.target2] add craft.update

# Close
data remove storage data_api:temp MACRO
execute store result score @s adv.Trigger run data get entity @n[type=minecraft:marker, tag=temp.data_api.target2] data.Triggers[1]
tag @s remove temp.data_api.check
