#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
tellraw GenMode {"color": "red", "translate": "update.vesture.mismatch"}

# Function
function vesture:load/objectives
function vesture:load/settings
function vesture:load/storage

# Close
$scoreboard players set *update vesture $(update)