#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Modify Data
$data modify storage library:temp ITEM.components."minecraft:custom_data".material set value '$(material)'

# Function
$function vesture:item/replace_lore {material: '$(material)', model: '$(model)', offset: $(offset), remove: $(remove), text: '$(text)'}