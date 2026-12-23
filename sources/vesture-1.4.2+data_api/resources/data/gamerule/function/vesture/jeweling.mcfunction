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
    function: "gamerule:vesture/jeweling", \
    gamerule: "vesture/jeweling", \
    name: "*craftJeweling", \
    objective: "vesture", \
    set: "$(set)"}

# Close
data remove storage gamerule:temp MACRO