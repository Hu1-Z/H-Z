#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
tag @s remove vesture.mob_drops

# Check Data
$execute if data entity @s {DeathLootTable: "minecraft:entities/$(type)"} run tag @s add vesture.mob_drops
execute unless data entity @s DeathLootTable run tag @s add vesture.mob_drops

# Modify Data
$data modify entity @s[tag=vesture.mob_drops] DeathLootTable set value "vesture:entity/$(type)"