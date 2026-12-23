#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
$execute as @e[type=minecraft:marker] if data entity @s data{pending: $(UUID)} run data remove entity @s data.recipe
$execute as @e[type=minecraft:marker] if data entity @s data{pending: $(UUID)} run data remove entity @s data.pending

# Modify Data
execute unless entity @s[type=minecraft:player] as @e[type=minecraft:marker, nbt={data: {crafter: true}}] if data entity @s data.pending run function vesture:block/crafting_station/reset_crafter with entity @s data
scoreboard players reset @s vesture.timer

# Close
execute unless entity @a[scores={vesture.timer=0..}] if score *sendCommandFeedback vesture matches 1 run gamerule sendCommandFeedback true
execute unless entity @a[scores={vesture.timer=0..}] run scoreboard players reset *sendCommandFeedback vesture