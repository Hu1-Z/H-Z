#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
data modify storage library:temp ITEM set from storage vesture:store items[{id: "flower_pin"}].item
function vesture:item/replace_lore_with_material {material: '???', model: '7111021', offset: 1, remove: 2, text: '???'}

# Function
execute if data entity @s data.Items[{id: "minecraft:dandelion", Slot: 2b}] run function vesture:item/replace_lore_with_material {material: 'dandelion', model: '7111000', offset: 1, remove: 2, text: 'block.minecraft.dandelion'}
execute if data entity @s data.Items[{id: "minecraft:poppy", Slot: 2b}] run function vesture:item/replace_lore_with_material {material: 'poppy', model: '7111001', offset: 1, remove: 2, text: 'block.minecraft.poppy'}
execute if data entity @s data.Items[{id: "minecraft:blue_orchid", Slot: 2b}] run function vesture:item/replace_lore_with_material {material: 'blue_orchid', model: '7111002', offset: 1, remove: 2, text: 'block.minecraft.blue_orchid'}
execute if data entity @s data.Items[{id: "minecraft:allium", Slot: 2b}] run function vesture:item/replace_lore_with_material {material: 'allium', model: '7111003', offset: 1, remove: 2, text: 'block.minecraft.allium'}
execute if data entity @s data.Items[{id: "minecraft:azure_bluet", Slot: 2b}] run function vesture:item/replace_lore_with_material {material: 'azure_bluet', model: '7111004', offset: 1, remove: 2, text: 'block.minecraft.azure_bluet'}
execute if data entity @s data.Items[{id: "minecraft:red_tulip", Slot: 2b}] run function vesture:item/replace_lore_with_material {material: 'red_tulip', model: '7111005', offset: 1, remove: 2, text: 'block.minecraft.red_tulip'}
execute if data entity @s data.Items[{id: "minecraft:orange_tulip", Slot: 2b}] run function vesture:item/replace_lore_with_material {material: 'orange_tulip', model: '7111006', offset: 1, remove: 2, text: 'block.minecraft.orange_tulip'}
execute if data entity @s data.Items[{id: "minecraft:white_tulip", Slot: 2b}] run function vesture:item/replace_lore_with_material {material: 'white_tulip', model: '7111007', offset: 1, remove: 2, text: 'block.minecraft.white_tulip'}
execute if data entity @s data.Items[{id: "minecraft:pink_tulip", Slot: 2b}] run function vesture:item/replace_lore_with_material {material: 'pink_tulip', model: '7111008', offset: 1, remove: 2, text: 'block.minecraft.pink_tulip'}
execute if data entity @s data.Items[{id: "minecraft:oxeye_daisy", Slot: 2b}] run function vesture:item/replace_lore_with_material {material: 'oxeye_daisy', model: '7111009', offset: 1, remove: 2, text: 'block.minecraft.oxeye_daisy'}
execute if data entity @s data.Items[{id: "minecraft:cornflower", Slot: 2b}] run function vesture:item/replace_lore_with_material {material: 'cornflower', model: '7111010', offset: 1, remove: 2, text: 'block.minecraft.cornflower'}
execute if data entity @s data.Items[{id: "minecraft:lily_of_the_valley", Slot: 2b}] run function vesture:item/replace_lore_with_material {material: 'lily_of_the_valley', model: '7111011', offset: 1, remove: 2, text: 'block.minecraft.lily_of_the_valley'}
execute if data entity @s data.Items[{id: "minecraft:wither_rose", Slot: 2b}] run function vesture:item/replace_lore_with_material {material: 'wither_rose', model: '7111012', offset: 1, remove: 2, text: 'block.minecraft.wither_rose'}
execute if data entity @s data.Items[{id: "minecraft:torchflower", Slot: 2b}] run function vesture:item/replace_lore_with_material {material: 'torch_flower', model: '7111013', offset: 1, remove: 2, text: 'block.minecraft.torchflower'}
execute if data entity @s data.Items[{Slot: 2b}].components."minecraft:custom_data"{tags: ["#minecraft:cherry_flowers"]} run function vesture:item/replace_lore_with_material {material: 'cherry_flower', model: '7111014', offset: 1, remove: 2, text: 'block.minecraft.pink_petals'}
execute if data entity @s data.Items[{id: "minecraft:spore_blossom", Slot: 2b}] run function vesture:item/replace_lore_with_material {material: 'spore_blossom', model: '7111015', offset: 1, remove: 2, text: 'block.minecraft.spore_blossom'}
execute if data entity @s data.Items[{id: "minecraft:sunflower", Slot: 2b}] run function vesture:item/replace_lore_with_material {material: 'sunflower', model: '7111016', offset: 1, remove: 2, text: 'block.minecraft.sunflower'}
execute if data entity @s data.Items[{id: "minecraft:lilac", Slot: 2b}] run function vesture:item/replace_lore_with_material {material: 'lilac', model: '7111017', offset: 1, remove: 2, text: 'block.minecraft.lilac'}
execute if data entity @s data.Items[{id: "minecraft:rose_bush", Slot: 2b}] run function vesture:item/replace_lore_with_material {material: 'rose_bush', model: '7111018', offset: 1, remove: 2, text: 'block.minecraft.rose_bush'}
execute if data entity @s data.Items[{id: "minecraft:peony", Slot: 2b}] run function vesture:item/replace_lore_with_material {material: 'peony', model: '7111019', offset: 1, remove: 2, text: 'block.minecraft.peony'}
execute if data entity @s data.Items[{Slot: 2b}].components."minecraft:custom_data"{tags: ["#minecraft:azalea_flowers"]} run function vesture:item/replace_lore_with_material {material: 'azalea_flower', model: '7111020', offset: 1, remove: 2, text: 'block.minecraft.flowering_azalea'}

# Close
execute if data entity @s data.Items[{id: "minecraft:spore_blossom", Slot: 2b}] run data modify storage library:temp ITEM.components."minecraft:custom_data".spores set value true
execute if data entity @s data.Items[{id: "minecraft:wither_rose", Slot: 2b}] run data modify storage library:temp ITEM.components."minecraft:custom_data".wither set value true