#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
data modify storage data_api:temp DATA set from storage vesture:store items[{id: "miners_helmet"}].item

# If Entity
execute as @s[type=!minecraft:drowned] run function vesture:entity/fancy_mobs/modify_lore {model: 7110111, text: "block.minecraft.glowstone"}
execute as @s[type=minecraft:drowned] run function vesture:entity/fancy_mobs/modify_lore {model: 7110112, text: "block.minecraft.sea_lantern"}

# Close
data modify storage data_api:temp DATA.components."minecraft:custom_data".light set value {value: 15, waterproof: true}