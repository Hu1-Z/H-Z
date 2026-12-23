#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Feedback
playsound minecraft:block.note_block.pling player @s[scores={vesture.timer=0}]
tellraw @s[scores={vesture.timer=0}] {"color": "red", "translate": "score.timer_fail"}
scoreboard players set @s[scores={vesture.timer=0}] tell.Priority 50

# Modify Data
execute as @s[scores={vesture.timer=0}] run function vesture:block/crafting_station/reset with entity @s {}
scoreboard players reset @s[scores={vesture.timer=0}] vesture.timer

# Close
scoreboard players remove @s[scores={vesture.timer=1..}] vesture.timer 1
advancement revoke @s only vesture:tick/timer