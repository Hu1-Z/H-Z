#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
$data modify storage library:temp ITEM set from storage vesture:store items[{id: "$(id)"}].item

# Modify Data
$execute if data entity @s data.Items[{id: "minecraft:copper_ingot", Slot: $(slot)}] run function vesture:item/replace_lore_with_material {material: 'copper_ingot', model: '$(copper)', offset: 1, remove: 2, text: 'item.minecraft.copper_ingot'}
$execute if data entity @s data.Items[{id: "minecraft:iron_ingot", Slot: $(slot)}] run function vesture:item/replace_lore_with_material {material: 'iron_ingot', model: '$(iron)', offset: 1, remove: 2, text: 'item.minecraft.iron_ingot'}
$execute if data entity @s data.Items[{id: "minecraft:gold_ingot", Slot: $(slot)}] run function vesture:item/replace_lore_with_material {material: 'gold_ingot', model: '$(gold)', offset: 1, remove: 2, text: 'item.minecraft.gold_ingot'}
$execute if data entity @s data.Items[{id: "minecraft:netherite_ingot", Slot: $(slot)}] run function vesture:item/replace_lore_with_material {material: 'netherite_ingot', model: '$(netherite)', offset: 1, remove: 2, text: 'item.minecraft.netherite_ingot'}
$execute if data entity @s data.Items[{id: "minecraft:glowstone", Slot: $(slot)}] run function vesture:item/replace_lore_with_material {material: 'glowstone', model: '$(glowstone)', offset: 1, remove: 2, text: 'block.minecraft.glowstone'}
$execute if data entity @s data.Items[{id: "minecraft:sea_lantern", Slot: $(slot)}] run function vesture:item/replace_lore_with_material {material: 'sea_lantern', model: '$(sea_lantern)', offset: 1, remove: 2, text: 'block.minecraft.sea_lantern'}

# Close
$execute if data entity @s data.Items[{id: "minecraft:netherite_ingot", Slot: $(slot)}] run data modify storage library:temp ITEM.components."minecraft:fire_resistant" set value {}
$execute if data entity @s data.Items[{id: "minecraft:glowstone", Slot: $(slot)}] run data modify storage library:temp ITEM.components."minecraft:custom_data".light set value {value: 15, waterproof: true}
$execute if data entity @s data.Items[{id: "minecraft:sea_lantern", Slot: $(slot)}] run data modify storage library:temp ITEM.components."minecraft:custom_data".light set value {value: 15, waterproof: true}