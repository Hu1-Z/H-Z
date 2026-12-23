#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# If Advancement
execute as @s[advancements={vesture:inventory_changed/settings={jeweling_hammer=true}}] if score *craftJeweling vesture matches 0 run function vesture:command/revoke_item {id: "vesture:jeweling_hammer", return: [{id: "minecraft:iron_ingot"}, {id: "minecraft:stick"}]}
execute as @s[advancements={vesture:inventory_changed/settings={sewing_needle=true}}] if score *craftSewing vesture matches 0 run function vesture:command/revoke_item {id: "vesture:sewing_needle", return: [{id: "minecraft:iron_nugget", count: 2}]}

# Close
advancement revoke @s only vesture:inventory_changed/settings