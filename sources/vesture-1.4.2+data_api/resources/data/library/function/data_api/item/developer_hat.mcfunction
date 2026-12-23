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
data modify storage library:temp ITEM set value {id:"minecraft:apple", count:1}

# Display
data modify storage library:temp ITEM.components."minecraft:enchantment_glint_override" set value true
data modify storage library:temp ITEM.components."minecraft:item_name" set value "{\"translate\":\"Developer Hat\"}"
data modify storage library:temp ITEM.components."minecraft:rarity" set value epic
function library:data_api/tooltip

# Components
#...

# Custom Data
data modify storage library:temp ITEM.components."minecraft:custom_data".id set value "data_api:developer_hat"
data modify storage library:temp ITEM.components."minecraft:custom_data".custom_armor_data set value {color:1337}
data modify storage library:temp ITEM.components."minecraft:custom_data".custom_hat_data set value {hat_on:{id:"minecraft:carrot"}, hat_off:{id:"minecraft:leather_helmet"}}
#data modify storage library:temp ITEM.components."minecraft:custom_data".tags set value [""]
function library:data_api/pack
