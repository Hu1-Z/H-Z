#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
tag @s add init.vesture
tag @s remove vesture.jobless

# Modify Data
execute as @s[type=minecraft:villager, nbt={VillagerData: {profession: "minecraft:none"}}] run tag @s add vesture.jobless

# Function
execute as @s[type=#minecraft:villagers, tag=!vesture.jobless] run function vesture:entity/trades
execute as @s[type=#vesture:fancy_mobs] \
    if score *fancyMobs vesture matches 1 \
    if predicate data_api:random_chance/1_of_100 \
    run function vesture:entity/fancy_mobs/main
execute as @s[type=minecraft:item, tag=vesture.color] run function vesture:entity/color

# Settings
execute if score *mobDrops vesture matches 1 as @s[type=#vesture:mob_drops] run function vesture:entity/death_loot_tables