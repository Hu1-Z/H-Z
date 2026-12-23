#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
$function vesture:item/flower_crown_data {model: '800$(id)00', flower: '$(flower)', flower2: '???'}

# Function
$execute if data entity @s data.Items[{id: "minecraft:dandelion", Slot: 2b}] run function vesture:item/flower_crown_data {model: '800$(id)01', flower: '$(flower)', flower2: 'block.minecraft.dandelion'}
$execute if data entity @s data.Items[{id: "minecraft:poppy", Slot: 2b}] run function vesture:item/flower_crown_data {model: '800$(id)02', flower: '$(flower)', flower2: 'block.minecraft.poppy'}
$execute if data entity @s data.Items[{id: "minecraft:blue_orchid", Slot: 2b}] run function vesture:item/flower_crown_data {model: '800$(id)03', flower: '$(flower)', flower2: 'block.minecraft.blue_orchid'}
$execute if data entity @s data.Items[{id: "minecraft:allium", Slot: 2b}] run function vesture:item/flower_crown_data {model: '800$(id)04', flower: '$(flower)', flower2: 'block.minecraft.allium'}
$execute if data entity @s data.Items[{id: "minecraft:azure_bluet", Slot: 2b}] run function vesture:item/flower_crown_data {model: '800$(id)05', flower: '$(flower)', flower2: 'block.minecraft.azure_bluet'}
$execute if data entity @s data.Items[{id: "minecraft:red_tulip", Slot: 2b}] run function vesture:item/flower_crown_data {model: '800$(id)06', flower: '$(flower)', flower2: 'block.minecraft.red_tulip'}
$execute if data entity @s data.Items[{id: "minecraft:orange_tulip", Slot: 2b}] run function vesture:item/flower_crown_data {model: '800$(id)07', flower: '$(flower)', flower2: 'block.minecraft.orange_tulip'}
$execute if data entity @s data.Items[{id: "minecraft:white_tulip", Slot: 2b}] run function vesture:item/flower_crown_data {model: '800$(id)08', flower: '$(flower)', flower2: 'block.minecraft.white_tulip'}
$execute if data entity @s data.Items[{id: "minecraft:pink_tulip", Slot: 2b}] run function vesture:item/flower_crown_data {model: '800$(id)09', flower: '$(flower)', flower2: 'block.minecraft.pink_tulip'}
$execute if data entity @s data.Items[{id: "minecraft:oxeye_daisy", Slot: 2b}] run function vesture:item/flower_crown_data {model: '800$(id)10', flower: '$(flower)', flower2: 'block.minecraft.oxeye_daisy'}
$execute if data entity @s data.Items[{id: "minecraft:cornflower", Slot: 2b}] run function vesture:item/flower_crown_data {model: '800$(id)11', flower: '$(flower)', flower2: 'block.minecraft.cornflower'}
$execute if data entity @s data.Items[{id: "minecraft:lily_of_the_valley", Slot: 2b}] run function vesture:item/flower_crown_data {model: '800$(id)12', flower: '$(flower)', flower2: 'block.minecraft.lily_of_the_valley'}
$execute if data entity @s data.Items[{id: "minecraft:wither_rose", Slot: 2b}] run function vesture:item/flower_crown_data {model: '800$(id)13', flower: '$(flower)', flower2: 'block.minecraft.wither_rose'}
$execute if data entity @s data.Items[{id: "minecraft:torchflower", Slot: 2b}] run function vesture:item/flower_crown_data {model: '800$(id)14', flower: '$(flower)', flower2: 'block.minecraft.torchflower'}
$execute if data entity @s data.Items[{Slot: 2b}].components."minecraft:custom_data"{tags: ["#minecraft:cherry_flowers"]} run function vesture:item/flower_crown_data {model: '800$(id)15', flower: '$(flower)', flower2: 'block.minecraft.pink_petals'}
$execute if data entity @s data.Items[{id: "minecraft:spore_blossom", Slot: 2b}] run function vesture:item/flower_crown_data {model: '800$(id)16', flower: '$(flower)', flower2: 'block.minecraft.spore_blossom'}
$execute if data entity @s data.Items[{id: "minecraft:sunflower", Slot: 2b}] run function vesture:item/flower_crown_data {model: '800$(id)17', flower: '$(flower)', flower2: 'block.minecraft.sunflower'}
$execute if data entity @s data.Items[{id: "minecraft:lilac", Slot: 2b}] run function vesture:item/flower_crown_data {model: '800$(id)18', flower: '$(flower)', flower2: 'block.minecraft.lilac'}
$execute if data entity @s data.Items[{id: "minecraft:rose_bush", Slot: 2b}] run function vesture:item/flower_crown_data {model: '800$(id)19', flower: '$(flower)', flower2: 'block.minecraft.rose_bush'}
$execute if data entity @s data.Items[{id: "minecraft:peony", Slot: 2b}] run function vesture:item/flower_crown_data {model: '800$(id)20', flower: '$(flower)', flower2: 'block.minecraft.peony'}
$execute if data entity @s data.Items[{Slot: 2b}].components."minecraft:custom_data"{tags: ["#minecraft:azalea_flowers"]} run function vesture:item/flower_crown_data {model: '800$(id)21', flower: '$(flower)', flower2: 'block.minecraft.flowering_azalea'}

# Close
execute if data entity @s data.Items[{id: "minecraft:spore_blossom", Slot: 2b}] run data modify storage library:temp ITEM.components."minecraft:custom_data".spores set value true
execute if data entity @s data.Items[{id: "minecraft:wither_rose", Slot: 2b}] run data modify storage library:temp ITEM.components."minecraft:custom_data".wither set value true