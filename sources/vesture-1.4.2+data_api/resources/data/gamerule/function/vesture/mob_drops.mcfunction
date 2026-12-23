#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Function
$function gamerule:_ {\
    default: "true", \
    function: "gamerule:vesture/mob_drops", \
    gamerule: "vesture/mob_drops", \
    name: "*mobDrops", \
    objective: "vesture", \
    set: "$(set)"}

# Modify Data
execute if score *mobDrops vesture matches 0 as @e[type=#vesture:mob_drops] run function vesture:entity/remove
execute if score *mobDrops vesture matches 1 run tag @e[type=#vesture:mob_drops] remove init.vesture

# Close
data remove storage gamerule:temp MACRO