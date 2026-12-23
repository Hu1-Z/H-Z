#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
data modify storage library:temp ITEM set from storage vesture:store items[{id: "flower_crown"}].item
data modify storage vesture:private flower_crown set value {id: "00", flower: "???"}

# Modify Data
execute if data entity @s data.Items[{Slot: 1b}].components."minecraft:custom_data"{material: "dandelion"} run data modify storage vesture:private flower_crown set value {id: "01", flower: "block.minecraft.dandelion"}
execute if data entity @s data.Items[{Slot: 1b}].components."minecraft:custom_data"{material: "poppy"} run data modify storage vesture:private flower_crown set value {id: "02", flower: "block.minecraft.poppy"}
execute if data entity @s data.Items[{Slot: 1b}].components."minecraft:custom_data"{material: "blue_orchid"} run data modify storage vesture:private flower_crown set value {id: "03", flower: "block.minecraft.blue_orchid"}
execute if data entity @s data.Items[{Slot: 1b}].components."minecraft:custom_data"{material: "allium"} run data modify storage vesture:private flower_crown set value {id: "04", flower: "block.minecraft.allium"}
execute if data entity @s data.Items[{Slot: 1b}].components."minecraft:custom_data"{material: "azure_bluet"} run data modify storage vesture:private flower_crown set value {id: "05", flower: "block.minecraft.azure_bluet"}
execute if data entity @s data.Items[{Slot: 1b}].components."minecraft:custom_data"{material: "red_tulip"} run data modify storage vesture:private flower_crown set value {id: "06", flower: "block.minecraft.red_tulip"}
execute if data entity @s data.Items[{Slot: 1b}].components."minecraft:custom_data"{material: "orange_tulip"} run data modify storage vesture:private flower_crown set value {id: "07", flower: "block.minecraft.orange_tulip"}
execute if data entity @s data.Items[{Slot: 1b}].components."minecraft:custom_data"{material: "white_tulip"} run data modify storage vesture:private flower_crown set value {id: "08", flower: "block.minecraft.white_tulip"}
execute if data entity @s data.Items[{Slot: 1b}].components."minecraft:custom_data"{material: "pink_tulip"} run data modify storage vesture:private flower_crown set value {id: "09", flower: "block.minecraft.pink_tulip"}
execute if data entity @s data.Items[{Slot: 1b}].components."minecraft:custom_data"{material: "oxeye_daisy"} run data modify storage vesture:private flower_crown set value {id: "10", flower: "block.minecraft.oxeye_daisy"}
execute if data entity @s data.Items[{Slot: 1b}].components."minecraft:custom_data"{material: "cornflower"} run data modify storage vesture:private flower_crown set value {id: "11", flower: "block.minecraft.cornflower"}
execute if data entity @s data.Items[{Slot: 1b}].components."minecraft:custom_data"{material: "lily_of_the_valley"} run data modify storage vesture:private flower_crown set value {id: "12", flower: "block.minecraft.lily_of_the_valley"}
execute if data entity @s data.Items[{Slot: 1b}].components."minecraft:custom_data"{material: "wither_rose"} run data modify storage vesture:private flower_crown set value {id: "13", flower: "block.minecraft.wither_rose"}
execute if data entity @s data.Items[{Slot: 1b}].components."minecraft:custom_data"{material: "torchflower"} run data modify storage vesture:private flower_crown set value {id: "14", flower: "block.minecraft.torchflower"}
execute if data entity @s data.Items[{Slot: 1b}].components."minecraft:custom_data"{material: "cherry_flower"} run data modify storage vesture:private flower_crown set value {id: "15", flower: "block.minecraft.pink_petals"}
execute if data entity @s data.Items[{Slot: 1b}].components."minecraft:custom_data"{material: "spore_blossom"} run data modify storage vesture:private flower_crown set value {id: "16", flower: "block.minecraft.spore_blossom"}
execute if data entity @s data.Items[{Slot: 1b}].components."minecraft:custom_data"{material: "sunflower"} run data modify storage vesture:private flower_crown set value {id: "17", flower: "block.minecraft.sunflower"}
execute if data entity @s data.Items[{Slot: 1b}].components."minecraft:custom_data"{material: "lilac"} run data modify storage vesture:private flower_crown set value {id: "18", flower: "block.minecraft.lilac"}
execute if data entity @s data.Items[{Slot: 1b}].components."minecraft:custom_data"{material: "rose_bush"} run data modify storage vesture:private flower_crown set value {id: "19", flower: "block.minecraft.rose_bush"}
execute if data entity @s data.Items[{Slot: 1b}].components."minecraft:custom_data"{material: "peony"} run data modify storage vesture:private flower_crown set value {id: "20", flower: "block.minecraft.peony"}
execute if data entity @s data.Items[{Slot: 1b}].components."minecraft:custom_data"{material: "azalea_flower"} run data modify storage vesture:private flower_crown set value {id: "21", flower: "block.minecraft.flowering_azalea"}
function vesture:item/flower_crown_macro with storage vesture:private flower_crown

# Close
execute if data entity @s data.Items[{Slot: 1b}].components."minecraft:custom_data"{material: "spore_blossom"} run data modify storage library:temp ITEM.components."minecraft:custom_data".spores set value true
execute if data entity @s data.Items[{Slot: 1b}].components."minecraft:custom_data"{material: "wither_rose"} run data modify storage library:temp ITEM.components."minecraft:custom_data".wither set value true
data remove storage vesture:private flower_crown