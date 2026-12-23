#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Spores
execute as @s[advancements={vesture:tick/custom_data={spores=true}}] if predicate vesture:entity_properties/inventory/spores run particle minecraft:falling_spore_blossom ~ ~1.5 ~ 0.3 0.5 0.3 1 10
scoreboard players reset @s[advancements={vesture:tick/custom_data={spores=true}}] vesture.player_hurt

# Wither
tag @s[advancements={vesture:tick/custom_data={wither=true}}] remove track.vesture.wither

# Close
advancement revoke @s only vesture:tick/custom_data