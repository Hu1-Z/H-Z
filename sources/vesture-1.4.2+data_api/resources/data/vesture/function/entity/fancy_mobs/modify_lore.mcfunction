#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Modify Data
$data modify storage data_api:temp DATA.components."minecraft:custom_model_data" set value $(model)
$data modify storage data_api:temp DATA.components."minecraft:lore" insert 1 value '{"color": "gray", "italic": false, "translate": "- %s", "with": [{"color": "yellow", "translate": "$(text)"}]}'

# Close
data remove storage data_api:temp DATA.components."minecraft:lore"[2]