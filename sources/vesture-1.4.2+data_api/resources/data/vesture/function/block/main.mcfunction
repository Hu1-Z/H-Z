#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Function
execute if data entity @s data{\
        block: {id: "minecraft:smithing_table"}, \
        Items: [{Slot: 0b, components: {"minecraft:custom_data": {recipe_type: "vesture:jeweling"}}}]} \
    run function vesture:block/crafting_station/main {type: "vesture:jeweling"}
execute if data entity @s data{\
        block: {id: "minecraft:loom"}, \
        Items: [{Slot: 0b, components: {"minecraft:custom_data": {recipe_type: "vesture:sewing"}}}]} \
    run function vesture:block/crafting_station/main {type: "vesture:sewing"}