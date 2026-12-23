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
$execute if data entity @s data.Items[{id: "minecraft:glowstone", Slot: $(slot)}] run function vesture:item/replace_lore_with_material {material: 'glowstone', model: '$(glowstone)', offset: 1, remove: 2, text: 'block.minecraft.glowstone'}
$execute if data entity @s data.Items[{id: "minecraft:ochre_froglight", Slot: $(slot)}] run function vesture:item/replace_lore_with_material {material: 'ochre_froglight', model: '$(ochre)', offset: 1, remove: 2, text: 'block.minecraft.ochre_froglight'}
$execute if data entity @s data.Items[{id: "minecraft:pearlescent_froglight", Slot: $(slot)}] run function vesture:item/replace_lore_with_material {material: 'pearlescent_froglignt', model: '$(pearlescent)', offset: 1, remove: 2, text: 'block.minecraft.pearlescent_froglight'}
$execute if data entity @s data.Items[{id: "minecraft:sea_lantern", Slot: $(slot)}] run function vesture:item/replace_lore_with_material {material: 'sea_lantern', model: '$(sea_lantern)', offset: 1, remove: 2, text: 'block.minecraft.sea_lantern'}
$execute if data entity @s data.Items[{id: "minecraft:verdant_froglight", Slot: $(slot)}] run function vesture:item/replace_lore_with_material {material: 'verdant_froglight', model: '$(verdant)', offset: 1, remove: 2, text: 'block.minecraft.verdant_froglight'}

# Close
data modify storage library:temp ITEM.components."minecraft:custom_data".light set value {value: 15, waterproof: true}