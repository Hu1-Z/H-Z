#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Modify Data
$data modify storage library:temp ITEM.components."minecraft:custom_model_data" set value $(model)
$data modify storage library:temp ITEM.components."minecraft:lore" insert $(offset) value '{"color": "gray", "italic": false, "translate": "- %s", "with": [{"color": "yellow", "translate": "$(text)"}]}'

# Close
$data remove storage library:temp ITEM.components."minecraft:lore"[$(remove)]