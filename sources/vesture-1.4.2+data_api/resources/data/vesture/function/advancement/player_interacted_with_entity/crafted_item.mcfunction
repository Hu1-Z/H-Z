#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
tag @p[advancements={vesture:player_interacted_with_entity/crafted_item=true}] add private.vesture.user

# Function
execute as @e[type=minecraft:marker, nbt={data:{crafter: true}}, tag=craft.ping] at @s run function vesture:block/main

# Close
advancement revoke @a only vesture:player_interacted_with_entity/crafted_item
tag @a remove private.vesture.user