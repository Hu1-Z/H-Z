#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Modify Data
$data modify storage library:temp ITEM.components."minecraft:custom_model_data" set value $(model)
$data modify storage library:temp ITEM.components."minecraft:lore" insert 1 value '{"color": "gray", "italic": false, "translate": "- %s", "with": [{"color": "yellow", "translate": "$(flower2)"}]}'
$data modify storage library:temp ITEM.components."minecraft:lore" insert 1 value '{"color": "gray", "italic": false, "translate": "- %s", "with": [{"color": "yellow", "translate": "$(flower)"}]}'

# Close
data remove storage library:temp ITEM.components."minecraft:lore"[3]
data remove storage library:temp ITEM.components."minecraft:lore"[3]