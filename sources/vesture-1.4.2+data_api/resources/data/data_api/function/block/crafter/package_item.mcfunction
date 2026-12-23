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
data modify storage data_api:temp MACRO set value {type:"minecraft:item", position:"~ ~ ~"}
$data modify storage data_api:temp MACRO.nbt.Item set from entity @s data.Items[{Slot:$(input)b}]
data remove storage data_api:temp MACRO.nbt.Item.Slot

# Modify Data
execute if data storage data_api:temp MACRO.nbt.Item.components."minecraft:custom_data"{has_temporary_data:true} run tag @s add temp.data_api.delete
execute as @s[tag=temp.data_api.delete] run data remove storage data_api:temp MACRO.nbt.Item.components."minecraft:custom_data".id
execute as @s[tag=temp.data_api.delete] run data remove storage data_api:temp MACRO.nbt.Item.components."minecraft:custom_data".drops_from_inventory
execute as @s[tag=temp.data_api.delete] run data remove storage data_api:temp MACRO.nbt.Item.components."minecraft:custom_data".tags
execute as @s[tag=temp.data_api.delete] run data remove storage data_api:temp MACRO.nbt.Item.components."minecraft:custom_data".pack
execute as @s[tag=temp.data_api.delete] run data remove storage data_api:temp MACRO.nbt.Item.components."minecraft:custom_data".has_temporary_data
execute as @s[tag=temp.data_api.delete] run scoreboard objectives add temp.data_api.store dummy
execute as @s[tag=temp.data_api.delete] store result score *bool temp.data_api.store run data get storage data_api:temp MACRO.nbt.Item.components."minecraft:custom_data"
execute as @s[tag=temp.data_api.delete] if score *bool temp.data_api.store matches 0 run data remove storage data_api:temp MACRO.nbt.Item.components."minecraft:custom_data"
execute as @s[tag=temp.data_api.delete] run scoreboard objectives remove temp.data_api.store

# Close
function data_api:command/macro/summon with storage data_api:temp MACRO
data remove storage data_api:temp STORE
tag @s remove temp.data_api.delete
