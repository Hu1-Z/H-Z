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


# Tellraw
execute as @s[type=!minecraft:player] as @a[distance=..6] run function data_api:command/tell {text:"This item cannot be equipped", color:"red", sound:"minecraft:block.note_block.snare"}
execute as @s[type=minecraft:player, nbt={Inventory:[{Slot:103b,components:{"minecraft:custom_data":{prevent_equip:true}}}]}] run function data_api:command/tell {text:"This item cannot be equipped", color:"red", sound:"minecraft:block.note_block.snare"}
execute as @s[type=minecraft:player, nbt={Inventory:[{Slot:102b,components:{"minecraft:custom_data":{prevent_equip:true}}}]}] run function data_api:command/tell {text:"This item cannot be equipped", color:"red", sound:"minecraft:block.note_block.snare"}
execute as @s[type=minecraft:player, nbt={Inventory:[{Slot:101b,components:{"minecraft:custom_data":{prevent_equip:true}}}]}] run function data_api:command/tell {text:"This item cannot be equipped", color:"red", sound:"minecraft:block.note_block.snare"}
execute as @s[type=minecraft:player, nbt={Inventory:[{Slot:100b,components:{"minecraft:custom_data":{prevent_equip:true}}}]}] run function data_api:command/tell {text:"This item cannot be equipped", color:"red", sound:"minecraft:block.note_block.snare"}
execute if data entity @s body_armor_item.components."minecraft:custom_data"{prevent_equip:true} run function data_api:command/tell {text:"This item cannot be equipped", color:"red", sound:"minecraft:block.note_block.snare"}
execute if data entity @s SaddleItem.components."minecraft:custom_data"{prevent_equip:true} run function data_api:command/tell {text:"This item cannot be equipped", color:"red", sound:"minecraft:block.note_block.snare"}

# If Player
execute as @s[type=minecraft:player] if data entity @s Inventory[{Slot:103b}].components."minecraft:custom_data"{prevent_equip:true} run function data_api:command/drop_item {slot:"armor.head"}
execute as @s[type=minecraft:player] if data entity @s Inventory[{Slot:102b}].components."minecraft:custom_data"{prevent_equip:true} run function data_api:command/drop_item {slot:"armor.chest"}
execute as @s[type=minecraft:player] if data entity @s Inventory[{Slot:101b}].components."minecraft:custom_data"{prevent_equip:true} run function data_api:command/drop_item {slot:"armor.legs"}
execute as @s[type=minecraft:player] if data entity @s Inventory[{Slot:100b}].components."minecraft:custom_data"{prevent_equip:true} run function data_api:command/drop_item {slot:"armor.feet"}
# Unless Player
execute as @s[type=!minecraft:player,type=!minecraft:horse] if data entity @s ArmorItems[3].components."minecraft:custom_data"{prevent_equip:true} run function data_api:command/drop_item {slot:"armor.head"}
execute as @s[type=!minecraft:player,type=!minecraft:horse] if data entity @s ArmorItems[2].components."minecraft:custom_data"{prevent_equip:true} run function data_api:command/drop_item {slot:"armor.chest"}
execute as @s[type=!minecraft:player,type=!minecraft:horse] if data entity @s ArmorItems[1].components."minecraft:custom_data"{prevent_equip:true} run function data_api:command/drop_item {slot:"armor.legs"}
execute as @s[type=!minecraft:player,type=!minecraft:horse] if data entity @s ArmorItems[0].components."minecraft:custom_data"{prevent_equip:true} run function data_api:command/drop_item {slot:"armor.feet"}
# Other
execute if data entity @s body_armor_item.components."minecraft:custom_data"{prevent_equip:true} run function data_api:command/drop_item {slot:"armor.body"}
execute if data entity @s SaddleItem.components."minecraft:custom_data"{prevent_equip:true} run function data_api:command/drop_item {slot:"horse.saddle"}
