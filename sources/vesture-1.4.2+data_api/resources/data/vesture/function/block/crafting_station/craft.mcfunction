#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
scoreboard objectives add private.vesture.check dummy
scoreboard players set @s private.vesture.check 0

# Fail (Crafting Station)
$execute as @s[scores={private.vesture.check=0}] if entity @n[type=minecraft:marker, nbt={data: {pending: $(UUID)}}] run scoreboard players set @s private.vesture.check 1
# Fail (Distance)
$execute as @s[scores={private.vesture.check=1}] if entity @n[type=minecraft:marker, nbt={data: {pending: $(UUID)}}] run scoreboard players set @s private.vesture.check 2
execute as @s[scores={private.vesture.check=1}] run function vesture:command/tell {sound: "minecraft:block.note_block.snare", text: '{"color": "red", "translate": "block.data_api.crafting_station.distance_fail"}'}
# Fail (Recipe)
execute as @s[scores={private.vesture.check=2}] store result storage vesture:private recipes.score int 1 run scoreboard players get @s vesture.trigger
$execute as @s[scores={private.vesture.check=2}] as @n[type=minecraft:marker, nbt={data: {pending: $(UUID)}}, distance=..6] at @s run function vesture:block/crafting_station/craft_check with storage vesture:private recipes
$execute as @s[scores={private.vesture.check=3}] as @n[type=minecraft:marker, nbt={data: {pending: $(UUID)}}, distance=..6] if data entity @s data{recipe: "vesture:jeweling"} unless data entity @s data.Items[{Slot: 0b, components: {"minecraft:custom_data": {recipe_type: "vesture:jeweling"}}}] run scoreboard players set @p[tag=private.vesture.user] private.vesture.check 2
$execute as @s[scores={private.vesture.check=3}] as @n[type=minecraft:marker, nbt={data: {pending: $(UUID)}}, distance=..6] if data entity @s data{recipe: "vesture:sewing"} unless data entity @s data.Items[{Slot: 0b, components: {"minecraft:custom_data": {recipe_type: "vesture:sewing"}}}] run scoreboard players set @p[tag=private.vesture.user] private.vesture.check 2
execute as @s[scores={private.vesture.check=2}] run function vesture:command/tell {sound: "minecraft:block.note_block.snare", text: '{"color": "red", "translate": "block.data_api.crafting_station.recipe_fail"}'}

# Fail (Output)
$execute as @s[scores={private.vesture.check=3}] if data storage vesture:private recipes.macro.output as @n[type=minecraft:marker, nbt={data: {pending: $(UUID)}}, distance=..6] run function vesture:block/crafting_station/craft_output
# Fail (Cost)
execute as @s[scores={private.vesture.check=4}] unless data storage vesture:private recipes.macro.cost run scoreboard players set @s private.vesture.check 6
execute as @s[scores={private.vesture.check=4}] if data storage vesture:private recipes.macro{cost: false} run scoreboard players set @s private.vesture.check 6
execute as @s[scores={private.vesture.check=4}] if data storage vesture:private recipes.macro.cost run function vesture:block/crafting_station/craft_cost with storage vesture:private recipes.macro.cost
execute as @s[scores={private.vesture.check=3..4}] run function vesture:command/tell {sound: "minecraft:block.note_block.snare", text: '{"color": "red", "translate": "block.data_api.crafting_station.recipe_broken"}'}

# Success (Data)
$execute as @s[scores={private.vesture.check=6}] as @n[type=minecraft:marker, nbt={data: {pending: $(UUID)}}, distance=..6] if data entity @s data.Items[{Slot: 1b}].components."minecraft:damage" run data modify storage vesture:private recipes.output.components."minecraft:damage" set from entity @s data.Items[{Slot: 1b}].components."minecraft:damage"
$execute as @s[scores={private.vesture.check=6}] run data modify entity @n[type=minecraft:marker, nbt={data: {pending: $(UUID)}}, distance=..6] data.Items[{Slot: 1b}] set from storage vesture:private recipes.output
$execute as @s[scores={private.vesture.check=6}] run data remove entity @n[type=minecraft:marker, nbt={data: {pending: $(UUID)}}, distance=..6] data.Items[{Slot: 2b}]
$execute as @s[scores={private.vesture.check=6}] run tag @n[type=minecraft:marker, nbt={data: {pending: $(UUID)}}, distance=..6] add craft.update
execute as @s[scores={private.vesture.check=6}] run schedule function data_api:block/crafter/update 2t
# Success (Feedback)
execute as @s[scores={private.vesture.check=6}] run summon minecraft:item ~ ~ ~ {Item: {id: "minecraft:stone"}, Tags: ["private.vesture.item"]}
execute as @s[scores={private.vesture.check=6}] run data modify entity @n[type=minecraft:item, tag=private.vesture.item] Item set from storage vesture:private recipes.output
execute as @s[scores={private.vesture.check=6}] run execute as @n[type=minecraft:item, tag=private.vesture.item] if data entity @s Item.components."minecraft:item_name" run data modify entity @s CustomName set from entity @s Item.components."minecraft:item_name"
execute as @s[scores={private.vesture.check=6}] run title @s actionbar {"color": "gold", "translate": "block.data_api.crafting_station.recipe_success", "with": [{"color": "white", "selector": "@n[type=minecraft:item, tag=private.vesture.item]"}]}
execute as @s[scores={private.vesture.check=6}] run scoreboard players set @s tell.Priority 50
# Success (Sound)
$execute as @s[scores={private.vesture.check=6}] if data storage vesture:private recipes.macro{type: "vesture:jeweling"} at @n[type=minecraft:marker, nbt={data: {pending: $(UUID)}}, distance=..6] run playsound minecraft:block.smithing_table.use block @s ~ ~ ~ 1 1.5
execute as @s[scores={private.vesture.check=6}] if data storage vesture:private recipes.macro{type: "vesture:jeweling"} run scoreboard players set @s adv.Trigger 7110000
$execute as @s[scores={private.vesture.check=6}] if data storage vesture:private recipes.macro{type: "vesture:sewing"} at @n[type=minecraft:marker, nbt={data: {pending: $(UUID)}}, distance=..6] run playsound minecraft:item.armor.equip_leather block @s ~ ~ ~ 1 1.5
execute as @s[scores={private.vesture.check=6}] if data storage vesture:private recipes.macro{type: "vesture:sewing"} run scoreboard players set @s adv.Trigger 7110001

# Close
data remove storage vesture:private recipes
scoreboard objectives remove private.vesture.check
kill @e[tag=private.vesture.item]