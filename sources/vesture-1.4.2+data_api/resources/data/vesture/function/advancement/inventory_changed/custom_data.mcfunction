#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# If Advancement
execute as @s[advancements={vesture:inventory_changed/custom_data={wither=true}}] run function vesture:command/command_with_tag {command: "effect give @s minecraft:wither 15", tag: "track.vesture.wither", toggle: "add"}

# Close
advancement revoke @s only vesture:inventory_changed/custom_data