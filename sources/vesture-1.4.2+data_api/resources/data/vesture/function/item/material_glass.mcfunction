#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
$data modify storage library:temp ITEM set from storage vesture:store items[{id: "$(id)"}].item
execute unless data entity @s data.Items[{Slot: 1b}].components."minecraft:dyed_color" run summon minecraft:item_display ~ -100 ~ {item: {id: "minecraft:leather_horse_armor"}, Tags: ["private.vesture.dye_item"]}

# Modify Data
execute if data entity @s data.Items[{id: "minecraft:black_stained_glass", Slot: 2b}] run item modify entity @n[type=minecraft:item_display, tag=private.vesture.dye_item] contents data_api:function/set_color/black
execute if data entity @s data.Items[{id: "minecraft:brown_stained_glass", Slot: 2b}] run item modify entity @n[type=minecraft:item_display, tag=private.vesture.dye_item] contents data_api:function/set_color/brown
execute if data entity @s data.Items[{id: "minecraft:blue_stained_glass", Slot: 2b}] run item modify entity @n[type=minecraft:item_display, tag=private.vesture.dye_item] contents data_api:function/set_color/blue
execute if data entity @s data.Items[{id: "minecraft:cyan_stained_glass", Slot: 2b}] run item modify entity @n[type=minecraft:item_display, tag=private.vesture.dye_item] contents data_api:function/set_color/cyan
execute if data entity @s data.Items[{id: "minecraft:gray_stained_glass", Slot: 2b}] run item modify entity @n[type=minecraft:item_display, tag=private.vesture.dye_item] contents data_api:function/set_color/gray
execute if data entity @s data.Items[{id: "minecraft:green_stained_glass", Slot: 2b}] run item modify entity @n[type=minecraft:item_display, tag=private.vesture.dye_item] contents data_api:function/set_color/green
execute if data entity @s data.Items[{id: "minecraft:light_blue_stained_glass", Slot: 2b}] run item modify entity @n[type=minecraft:item_display, tag=private.vesture.dye_item] contents data_api:function/set_color/light_blue
execute if data entity @s data.Items[{id: "minecraft:light_gray_stained_glass", Slot: 2b}] run item modify entity @n[type=minecraft:item_display, tag=private.vesture.dye_item] contents data_api:function/set_color/light_gray
execute if data entity @s data.Items[{id: "minecraft:lime_stained_glass", Slot: 2b}] run item modify entity @n[type=minecraft:item_display, tag=private.vesture.dye_item] contents data_api:function/set_color/lime
execute if data entity @s data.Items[{id: "minecraft:magenta_stained_glass", Slot: 2b}] run item modify entity @n[type=minecraft:item_display, tag=private.vesture.dye_item] contents data_api:function/set_color/magenta
execute if data entity @s data.Items[{id: "minecraft:orange_stained_glass", Slot: 2b}] run item modify entity @n[type=minecraft:item_display, tag=private.vesture.dye_item] contents data_api:function/set_color/orange
execute if data entity @s data.Items[{id: "minecraft:pink_stained_glass", Slot: 2b}] run item modify entity @n[type=minecraft:item_display, tag=private.vesture.dye_item] contents data_api:function/set_color/pink
execute if data entity @s data.Items[{id: "minecraft:purple_stained_glass", Slot: 2b}] run item modify entity @n[type=minecraft:item_display, tag=private.vesture.dye_item] contents data_api:function/set_color/purple
execute if data entity @s data.Items[{id: "minecraft:red_stained_glass", Slot: 2b}] run item modify entity @n[type=minecraft:item_display, tag=private.vesture.dye_item] contents data_api:function/set_color/red
execute if data entity @s data.Items[{id: "minecraft:white_stained_glass", Slot: 2b}] run item modify entity @n[type=minecraft:item_display, tag=private.vesture.dye_item] contents data_api:function/set_color/white
execute if data entity @s data.Items[{id: "minecraft:yellow_stained_glass", Slot: 2b}] run item modify entity @n[type=minecraft:item_display, tag=private.vesture.dye_item] contents data_api:function/set_color/yellow

# Close
data modify storage library:temp ITEM.components."minecraft:dyed_color" set from entity @n[type=minecraft:item_display, tag=private.vesture.dye_item] item.components."minecraft:dyed_color"
kill @e[type=minecraft:item_display, tag=private.vesture.dye_item]