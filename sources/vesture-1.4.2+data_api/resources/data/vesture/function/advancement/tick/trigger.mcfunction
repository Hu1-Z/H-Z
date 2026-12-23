#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
tag @s add private.vesture.user

# Function
function vesture:block/crafting_station/craft with entity @s {}
function vesture:block/crafting_station/reset with entity @s {}

# Modify Scores
scoreboard players reset @s vesture.trigger

# Close
tag @s remove private.vesture.user
advancement revoke @s only vesture:tick/trigger