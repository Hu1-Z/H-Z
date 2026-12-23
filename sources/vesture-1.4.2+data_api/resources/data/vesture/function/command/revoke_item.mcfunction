#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
scoreboard objectives add private.vesture.return dummy
$data modify storage vesture:private revoke.return set value $(return)

# Calculate
$execute store result score *multiply private.vesture.return run clear @s *[minecraft:custom_data~{id: "$(id)"}] 0

# Function
execute if data storage vesture:private revoke.return[] run function vesture:command/revoke_item_loop
function vesture:command/tell {sound: "minecraft:block.note_block.snare", text: '{"color": "red", "text": "This item has been disabled"}'}
$clear @s *[minecraft:custom_data~{id: "$(id)"}]

# Close
scoreboard objectives remove private.vesture.return
data remove storage vesture:private revoke