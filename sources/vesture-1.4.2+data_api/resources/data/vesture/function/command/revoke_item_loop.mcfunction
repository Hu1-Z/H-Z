#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
summon minecraft:item ~ ~ ~ {Item: {id: "minecraft:stone"}, Tags: ["private.vesture.item"]}

# Modify Data
data modify entity @n[type=minecraft:item, tag=private.vesture.item] Item set from storage vesture:private revoke.return[0]
execute as @n[type=minecraft:item, tag=private.vesture.item] run function data_api:command/calculate {args: {\
    operation: "multiply", \
    input: {entity: "@s", nbt: "Item.count"}, \
    input2: {score: {name: "*multiply", objective: "private.vesture.return"}}, \
    output: {entity: "@s", nbt: "Item.count"}}}
tag @e[type=minecraft:item] remove private.vesture.item
data remove storage vesture:private revoke.return[0]

# Close
execute if data storage vesture:private revoke.return[] run function vesture:command/revoke_item_loop