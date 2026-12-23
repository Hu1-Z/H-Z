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
$execute if block ~ ~ ~ $(id) run tag @s add temp.data_api.run
execute as @s[tag=temp.data_api.run] run setblock ~ ~ ~ minecraft:barrel[facing=up]{CustomName:'{"translate":"Item Recovery"}'}

# If Data
$execute as @s[tag=temp.data_api.run] run data modify block ~ ~ ~ Items[{Slot:0b}] set value {id:"$(id)",count:1}
execute as @s[tag=temp.data_api.run] if data entity @s data.Items[{Slot:0b}] run function data_api:block/crafter/package_macro {input:0, output:1}
execute as @s[tag=temp.data_api.run] if data entity @s data.Items[{Slot:1b}] run function data_api:block/crafter/package_macro {input:1, output:2}
execute as @s[tag=temp.data_api.run] if data entity @s data.Items[{Slot:2b}] run function data_api:block/crafter/package_macro {input:2, output:3}

# Unless Data
execute as @s[tag=!temp.data_api.run] if data entity @s data.Items[{Slot:0b}] run function data_api:block/crafter/package_item {input:0, output:1}
execute as @s[tag=!temp.data_api.run] if data entity @s data.Items[{Slot:1b}] run function data_api:block/crafter/package_item {input:1, output:2}
execute as @s[tag=!temp.data_api.run] if data entity @s data.Items[{Slot:2b}] run function data_api:block/crafter/package_item {input:2, output:3}

# Close
execute align xyz run kill @e[type=minecraft:item_display, tag=craft.ITEM]
tag @s remove temp.data_api.run
