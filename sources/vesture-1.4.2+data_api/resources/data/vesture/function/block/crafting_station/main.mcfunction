#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
data remove storage vesture:private recipes
$data modify storage vesture:private recipes.type set value "$(type)"
$data modify storage vesture:private recipes.array append from storage vesture:store recipes[{type: "$(type)"}]
execute as @p[tag=private.vesture.user] run function vesture:block/crafting_station/reset with entity @s {}
data modify entity @s data.pending set from entity @p[tag=private.vesture.user] UUID
$data modify entity @s data.recipe set value "$(type)"

# Validate
execute if data storage vesture:private recipes{type: "vesture:jeweling"} unless score *craftJeweling vesture matches 1 run tag @s add private.vesture.disabled
execute if data storage vesture:private recipes{type: "vesture:sewing"} unless score *craftSewing vesture matches 1 run tag @s add private.vesture.disabled

# Display
execute as @s[tag=private.vesture.disabled] as @p[tag=private.vesture.user] run function vesture:command/tell {sound: "minecraft:block.note_block.snare", text: '{"color": "red", "translate": "block.data_api.crafting_station.recipe_disabled"}'}
execute as @s[tag=!private.vesture.disabled] run tellraw @p[tag=private.vesture.user] ""
execute as @s[tag=!private.vesture.disabled] run tellraw @p[tag=private.vesture.user] {"bold": true, "color": "gold", "translate": "gui.data_api.available_recipes"}
execute as @s[tag=!private.vesture.disabled] if data storage vesture:private recipes.array[] run function vesture:block/crafting_station/recipe_loop
execute as @s[tag=!private.vesture.disabled] run playsound minecraft:item.book.page_turn player @p[tag=private.vesture.user] ~ ~ ~ 1 2

# Feedback
execute as @s[tag=private.vesture.feedback] run scoreboard players set @p[tag=private.vesture.user] vesture.timer 1000
execute as @s[tag=private.vesture.feedback] unless score *sendCommandFeedback vesture matches 0..1 store result score *sendCommandFeedback vesture run gamerule sendCommandFeedback
execute as @s[tag=private.vesture.feedback] run gamerule sendCommandFeedback false
execute as @s[tag=!private.vesture.feedback] run data remove entity @s data.pending

# Close
tag @s remove private.vesture.disabled
tag @s remove private.vesture.feedback
tag @s remove private.vesture.recipe_check
data remove storage vesture:private recipes