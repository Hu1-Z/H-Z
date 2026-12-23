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
    function: "gamerule:vesture/fancy_mobs", \
    gamerule: "vesture/fancy_mobs", \
    name: "*fancyMobs", \
    objective: "vesture", \
    set: "$(set)"}

# Close
data remove storage gamerule:temp MACRO