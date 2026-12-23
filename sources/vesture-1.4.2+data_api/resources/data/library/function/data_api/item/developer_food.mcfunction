#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#  This Datapack was generated for private distribution only  #
# ----------------------------------------------------------- #
#                         DATAPACK INFO                       #
# ----------------------------------------------------------- #
#     Author: GenMode                                         #
#     Twitter: @DatapackGen                                   #
#     URL: https://github.com/GenMode/Minecraft/wiki          #
#                                                             #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#


# Init
data modify storage library:temp ITEM set value {id:"minecraft:golden_carrot", count:1}

# Display
data modify storage library:temp ITEM.components."minecraft:enchantment_glint_override" set value true
data modify storage library:temp ITEM.components."minecraft:item_name" set value "{\"translate\":\"Developer Food\"}"
data modify storage library:temp ITEM.components."minecraft:rarity" set value epic
function library:data_api/tooltip

# Components
data modify storage library:temp ITEM.components."minecraft:food" set value {nutrition:2147483627, saturation:2147483647}
data modify storage library:temp ITEM.components."minecraft:max_stack_size" set value 99

# Custom Data
data modify storage library:temp ITEM.components."minecraft:custom_data".id set value "data_api:developer_food"
data modify storage library:temp ITEM.components."minecraft:custom_data".compost set value 100
data modify storage library:temp ITEM.components."minecraft:custom_data".craftable_on set value ["minecraft:anvil","minecraft:enchanting_table","minecraft:fletching_table","minecraft:loom","minecraft:smithing_table"]
#data modify storage library:temp ITEM.components."minecraft:custom_data".tags set value [""]
function library:data_api/pack
