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
data modify entity @n[type=minecraft:armor_stand, tag=temp.data_api.item] ArmorItems[3] set from entity @s SelectedItem
execute as @n[type=minecraft:armor_stand, tag=temp.data_api.item] unless data entity @s ArmorItems[3].components."minecraft:custom_data".id run function data_api:block/crafter/data
data modify storage data_api:temp STORE set from entity @n[type=minecraft:armor_stand, tag=temp.data_api.item] ArmorItems[3]

# Modify Data
data modify storage data_api:temp STORE.count set value 1
$data modify storage data_api:temp STORE.Slot set value $(number)b
data modify entity @n[type=minecraft:marker, tag=temp.data_api.target2] data.Items append from storage data_api:temp STORE
item modify entity @s weapon.mainhand data_api:set_count/remove_1

# Display
execute at @n[type=minecraft:marker, tag=temp.data_api.target2] run playsound minecraft:block.wood.place block @a ~ ~ ~ 1 1.1
$execute at @n[type=minecraft:marker, tag=temp.data_api.target2] run summon item_display ~ ~ ~ {brightness:{sky:10,block:10}, item_display:"fixed", Rotation:[0.0f, 90.0f], Tags:["craft.ITEM", "item.$(number)"], transformation:{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],translation:[0f,0f,-0.5$(number)f],scale:[0.7f,0.7f,0.7f]}}
$execute at @n[type=minecraft:marker, tag=temp.data_api.target2] align xyz run data modify entity @n[type=minecraft:item_display, tag=craft.ITEM,tag=item.$(number), dx=0,dy=0,dz=0] Rotation[0] set from entity @s Rotation[0]
schedule function data_api:block/crafter/update 2t
tag @n[type=minecraft:marker, tag=temp.data_api.target2] add craft.update

# Close
data remove storage data_api:temp STORE
kill @e[type=minecraft:armor_stand, tag=temp.data_api.item]
execute store result score @s adv.Trigger run data get entity @n[type=minecraft:marker, tag=temp.data_api.target2] data.Triggers[0]
tag @s remove temp.data_api.check
