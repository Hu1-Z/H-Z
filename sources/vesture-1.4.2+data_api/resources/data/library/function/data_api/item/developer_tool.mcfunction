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
data modify storage library:temp ITEM set value {id:"minecraft:netherite_pickaxe", count:1}

# Display
data modify storage library:temp ITEM.components."minecraft:enchantment_glint_override" set value true
data modify storage library:temp ITEM.components."minecraft:item_name" set value "{\"translate\":\"Developer Tool\"}"
data modify storage library:temp ITEM.components."minecraft:rarity" set value epic
function library:data_api/tooltip

# Components
data modify storage library:temp ITEM.components."minecraft:max_damage" set value 1000000

# Custom Data
data modify storage library:temp ITEM.components."minecraft:custom_data".id set value "data_api:developer_tool"
data modify storage library:temp ITEM.components."minecraft:custom_data".attack set value {run_command:"kill", on_target:true}
data modify storage library:temp ITEM.components."minecraft:custom_data".book set value true
data modify storage library:temp ITEM.components."minecraft:custom_data".use set value {playsound:{sound:"minecraft:entity.item_frame.rotate_item", target:"@s", pitch:"0.1"}, swap:[{id:"minecraft:netherite_pickaxe"},{id:"minecraft:netherite_shovel"},{id:"minecraft:netherite_hoe"},{id:"minecraft:netherite_axe"}]}
#data modify storage library:temp ITEM.components."minecraft:custom_data".tags set value [""]
function library:data_api/pack
