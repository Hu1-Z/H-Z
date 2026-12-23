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
data remove storage data_api:temp CALCULATE.temp
data modify storage data_api:temp CALCULATE.player set from entity @s {}

# Modify Data
$execute if data storage data_api:temp CALCULATE{restricted_output:false} run data modify storage data_api:temp CALCULATE.player.$(nbt) set from storage data_api:temp CALCULATE.result
$execute if data storage data_api:temp CALCULATE{restricted_output:true} store result storage data_api:temp CALCULATE.player.$(nbt) $(type) 1 run scoreboard players get *output temp.data_api.operation
$data modify storage data_api:temp CALCULATE.temp.$(nbt) set value true

# If Data
execute if data storage data_api:temp CALCULATE.temp.EnderItems run function data_api:command/calculate/output/player/ender_items with storage data_api:temp CALCULATE.temp.EnderItems[0]
execute if data storage data_api:temp CALCULATE.temp.XpLevel run function data_api:command/calculate/output/player/xp_level with storage data_api:temp CALCULATE.player
execute if data storage data_api:temp CALCULATE.temp.SelectedItem run function data_api:command/calculate/output/player/selected_item

# If Data (cont...)
execute if data storage data_api:temp CALCULATE.temp.Inventory unless data storage data_api:temp CALCULATE.temp.Inventory[{Slot:-106b}] unless data storage data_api:temp CALCULATE.temp.Inventory[{Slot:103b}] unless data storage data_api:temp CALCULATE.temp.Inventory[{Slot:102b}] unless data storage data_api:temp CALCULATE.temp.Inventory[{Slot:101b}] unless data storage data_api:temp CALCULATE.temp.Inventory[{Slot:100b}] run function data_api:command/calculate/output/player/inventory with storage data_api:temp CALCULATE.temp.Inventory[0]
execute if data storage data_api:temp CALCULATE.temp.Inventory[{Slot:-106b}] run function data_api:command/calculate/output/player/inventory_misc {id:"-106", slot:"weapon.offhand"}
execute if data storage data_api:temp CALCULATE.temp.Inventory[{Slot:103b}] run function data_api:command/calculate/output/player/inventory_misc {id:"103", slot:"armor.head"}
execute if data storage data_api:temp CALCULATE.temp.Inventory[{Slot:102b}] run function data_api:command/calculate/output/player/inventory_misc {id:"102", slot:"armor.chest"}
execute if data storage data_api:temp CALCULATE.temp.Inventory[{Slot:101b}] run function data_api:command/calculate/output/player/inventory_misc {id:"101", slot:"armor.legs"}
execute if data storage data_api:temp CALCULATE.temp.Inventory[{Slot:100b}] run function data_api:command/calculate/output/player/inventory_misc {id:"100", slot:"armor.feet"}
