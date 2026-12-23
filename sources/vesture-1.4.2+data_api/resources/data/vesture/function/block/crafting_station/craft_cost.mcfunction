#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
scoreboard players set @s private.vesture.check 5
$execute store success score *cost private.vesture.check run clear @s $(id) 0

# Modify Score
execute if score *cost private.vesture.check matches 1 run scoreboard players set @s private.vesture.check 6

# Feedback
execute as @s[scores={private.vesture.check=5}] run playsound minecraft:block.note_block.snare player @s
$execute as @s[scores={private.vesture.check=5}] run title @s actionbar {"color": "red", "translate": "block.data_api.crafting_station.cost_fail", "with": [{"color": "white", "translate": "$(name)"}]}
execute as @s[scores={private.vesture.check=5}] run scoreboard players set @s tell.Priority 50

# Close
$execute as @s[scores={private.vesture.check=6}] if score *cost private.vesture.check matches 1 run clear @s $(id) 1