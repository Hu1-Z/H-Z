#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
scoreboard objectives add private.vesture.subtract dummy

# Prepare Data
$execute store result score *count private.vesture.subtract run data get $(type) $(target) $(nbt)

# Output Data
$execute store result $(type) $(target) $(nbt) int 1 run scoreboard players remove *count private.vesture.subtract $(value)

# Close
scoreboard objectives remove private.vesture.subtract