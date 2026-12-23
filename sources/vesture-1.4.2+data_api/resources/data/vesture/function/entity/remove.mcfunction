#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
data remove entity @s[type=#minecraft:villagers] Offers.Recipes[{sell: {components: {"minecraft:custom_data": {pack: "genmode:vesture"}}}}]

# Modify Data
data modify entity @s[type=minecraft:husk, tag=vesture.mob_drops] DeathLootTable set value "minecraft:entities/husk"
data modify entity @s[type=minecraft:piglin_brute, tag=vesture.mob_drops] DeathLootTable set value "minecraft:entities/piglin_brute"
data modify entity @s[type=minecraft:stray, tag=vesture.mob_drops] DeathLootTable set value "minecraft:entities/stray"
data modify entity @s[type=minecraft:witch, tag=vesture.mob_drops] DeathLootTable set value "minecraft:entities/witch"
data modify entity @s[type=minecraft:zombie_villager, tag=vesture.mob_drops] DeathLootTable set value "minecraft:entities/zombie_villager"

# Close
tag @s remove init.vesture
tag @s remove vesture.jobless
tag @s remove vesture.mob_drops