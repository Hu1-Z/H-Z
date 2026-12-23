#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
# Tracking: from 3cpt(÷ 5t)

# Initialize
execute as @n[type=#vesture:initialize, tag=!init.vesture] run function vesture:entity/loadup

# Entity
tag @n[type=minecraft:villager, tag=vesture.jobless, nbt=!{VillagerData: {profession: "minecraft:none"}}] remove init.vesture

# Objective
execute if score *sendCommandFeedback vesture matches 0..1 unless entity @p[scores={vesture.timer=0..}] run function vesture:block/crafting_station/reset {UUID: []}