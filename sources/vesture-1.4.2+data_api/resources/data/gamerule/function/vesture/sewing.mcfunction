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
    function: "gamerule:vesture/sewing", \
    gamerule: "vesture/sewing", \
    name: "*craftSewing", \
    objective: "vesture", \
    set: "$(set)"}

# Close
data remove storage gamerule:temp MACRO